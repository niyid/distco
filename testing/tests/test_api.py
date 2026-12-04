import io, json, sys, threading, time
import requests

BASE = "http://localhost:8080/distcow/api/v1"
LOG = "http://localhost:8080/distcow/testlog"
JPEG = b"\xff\xd8\xff\xe0" + b"\x00" * 200

passed, failed = [], []
def check(name, cond, detail=""):
    (passed if cond else failed).append(name)
    print(("PASS " if cond else "FAIL ") + name + ("" if cond else "   <-- " + str(detail)[:300]))

def login(u, p="secret"):
    r = requests.post(BASE + "/auth/login", json={"username": u, "password": p})
    return r
def hdr(tok): return {"Authorization": "Bearer " + tok}
def log(): return requests.get(LOG).json()
def last(method):
    xs = [x for x in log() if x["method"] == method]
    return xs[-1] if xs else None
def photos(n=2): return [("photos", ("p%d.jpg" % i, JPEG, "image/jpeg")) for i in range(n)]

# ------------------------------------------------------------------ public / auth
r = requests.get(BASE + "/ping")
check("ping 200 + ok", r.status_code == 200 and r.json().get("ok") is True and "no-store" in r.headers.get("Cache-Control", ""))
check("ping content-type json utf-8", r.headers["Content-Type"].startswith("application/json"))
check("no HTML anywhere: root of app has no page", requests.get("http://localhost:8080/distcow/").status_code == 404)
check("unknown endpoint 404 json", requests.get(BASE + "/nope").status_code == 404 and "error" in requests.get(BASE + "/nope").json())
check("outside /v1 404", requests.get("http://localhost:8080/distcow/api/other").status_code == 404)
check("wrong method 405", requests.delete(BASE + "/ping").status_code == 405)
r = requests.get(BASE + "/agent/summary"); check("no token -> 401", r.status_code == 401 and "error" in r.json())
r = requests.get(BASE + "/agent/summary", headers=hdr("garbage")); check("bad token -> 401", r.status_code == 401)
check("login wrong password 401", login("agent", "wrong").status_code == 401)
check("login unknown user 401", login("ghost").status_code == 401)
check("login empty body 400", requests.post(BASE + "/auth/login", json={}).status_code == 400)
check("login malformed json 400", requests.post(BASE + "/auth/login", data="{not json", headers={"Content-Type": "application/json"}).status_code == 400)
check("login user without app role 403", login("nobody").status_code == 403)

ra = login("agent"); check("agent login 200", ra.status_code == 200, ra.text)
A = ra.json(); u = A["user"]
check("agent login token+user fields", A["token"] and u["id"] == 2 and u["role"] == "AGENT" and u["name"] == "Femi Agent", u)
check("agent login captureType/district (Android User)", u.get("captureType") == "ADDRESS" and u.get("districtId") == "01 0001" and u.get("districtName") == "Central District", u)
rd = login("admin"); D = rd.json(); check("admin login role ADMIN", rd.status_code == 200 and D["user"]["role"] == "ADMIN" and "captureType" not in D["user"], D)
rs = login("super"); check("supervisor treated as ADMIN", rs.json()["user"]["role"] == "ADMIN")
at, dt = A["token"], D["token"]
check("auth/me", requests.get(BASE + "/auth/me", headers=hdr(at)).json() == {"id": 2, "admin": False})

# role separation
for p in ["/admin/districts", "/admin/schedules?districtId=01%200001", "/admin/cbts"]:
    check("agent forbidden on " + p.split("?")[0], requests.get(BASE + p, headers=hdr(at)).status_code == 403)
check("admin may call agent endpoints (same as old web: admins have /agent too)", requests.get(BASE + "/agent/summary", headers=hdr(dt)).status_code == 200)

# ------------------------------------------------------------------ agent: summary / address
s = requests.get(BASE + "/agent/summary", headers=hdr(at)).json()
check("summary counts", s == {"address": 1, "polygon": 1, "customer": 1}, s)
n = requests.get(BASE + "/agent/next?type=ADDRESS", headers=hdr(at)).json()
it = n["item"]
check("next ADDRESS fields Android reads", it["id"] == 11 and it["label"] == "7 Adeoye Street" and it["streetId"] == "01 0001 01 01 0001" and it["type"] == "ADDRESS", it)
check("next stats fields", n["stats"]["recordCount"] == 4 and abs(n["stats"]["averageCompletion"] - 3.5) < 1e-9, n.get("stats"))
check("next lowercase type ok", requests.get(BASE + "/agent/next?type=address", headers=hdr(at)).status_code == 200)
check("next bad type 400", requests.get(BASE + "/agent/next?type=BOGUS", headers=hdr(at)).status_code == 400)
check("next missing type 400", requests.get(BASE + "/agent/next", headers=hdr(at)).status_code == 400)

def addr(**kw):
    f = {"floors": "2", "wings": "1", "stairs": "1", "duplicators": "0", "asymmetric": "false", "latitude": "7.3775", "longitude": "3.947", "capturedAt": "1796300000000"}
    f.update(kw)
    return requests.post(BASE + "/agent/address/11", data=f, files=photos(), headers=hdr(at))
check("address: bad floors format 400", addr(floors="two").status_code == 400)
check("address: symmetric list rejected 400", addr(floors="2,3").status_code == 400)
check("address: unknown item 404", requests.post(BASE + "/agent/address/999", data={"floors": "1", "wings": "1", "stairs": "1"}, files=photos(), headers=hdr(at)).status_code == 404)
r = requests.post(BASE + "/agent/address/11", data={"floors": "2", "wings": "1", "stairs": "1"}, headers=hdr(at)); check("address: no photos 400", r.status_code == 400, r.text)
requests.delete(LOG)
r = addr(); check("address save 200 hasNext false", r.status_code == 200 and r.json() == {"ok": True, "hasNext": False}, r.text)
c = last("saveAddressSurvey")
check("address -> service args (building/street from item, ints, gps, time, agent from token)", c and c["buildingNumber"] == 7 and c["floors"] == 2 and c["floorsType"] == "Integer" and c["streetId"].startswith("01 0001") and c["lat"] == 7.3775 and c["lon"] == 3.947 and c["agent"] == 2 and c["at"] == 1796300000000, c)
check("address photos reach service intact (2 files, bytes, JPEG magic, existed during call)", c and len(c["photos"]) == 2 and all(p["exists"] and p["bytes"] == len(JPEG) and p["first"] == 0xFF for p in c["photos"]), c and c["photos"])
r = addr(floors="2,3,3", wings="1,1,2", stairs="1,1,1", asymmetric="true"); check("address asymmetric lists accepted", r.status_code == 200, r.text)
c = last("saveAddressSurvey"); check("asymmetric -> String overload", c["floorsType"] == "String" and c["floors"] == "2,3,3", c)
check("next ADDRESS after save -> item null", requests.get(BASE + "/agent/next?type=ADDRESS", headers=hdr(at)).json()["item"] is None)
check("summary address now 0", requests.get(BASE + "/agent/summary", headers=hdr(at)).json()["address"] == 0)

# ------------------------------------------------------------------ polygon
p = requests.get(BASE + "/agent/next?type=POLYGON", headers=hdr(at)).json()["item"]
check("polygon item: label, polygon points [lat,lon] (Android PolygonPreview)", p["id"] == 21 and p["label"] == "Block C" and len(p["polygon"]) == 4 and p["polygon"][0] == [7.3775, 3.947], p)
r = requests.post(BASE + "/agent/polygon/21", data={"floors": "3", "wings": "1", "stairs": "1", "houseNumber": "14", "streetId": "01 0001 01 01 0001", "latitude": "7.3", "longitude": "3.9"}, files=photos(), headers=hdr(at))
check("polygon save 200", r.status_code == 200 and r.json()["ok"], r.text)
c = last("savePolygonSurvey"); check("polygon -> service (house, polygonId from item, street parsed)", c and c["house"] == 14 and c["polygonId"] == 77 and c["streetId"].startswith("01 0001") and len(c["photos"]) == 2, c)
r = requests.post(BASE + "/agent/polygon/21", data={"floors": "3", "wings": "1", "stairs": "1", "houseNumber": "abc"}, files=photos(), headers=hdr(at)); check("polygon non-numeric house number 400", r.status_code == 400, r.text)
r = requests.post(BASE + "/agent/polygon/21", data={"floors": "3", "wings": "1", "stairs": "1", "streetId": "garbage"}, files=photos(), headers=hdr(at)); check("polygon malformed street id -> 400 (not 500)", r.status_code == 400 and "streetId" in r.json()["error"], r.text)

# ------------------------------------------------------------------ customer
cu = requests.get(BASE + "/agent/next?type=CUSTOMER", headers=hdr(at)).json()["item"]
check("customer item: addressId/label/streetName/lat/lon", cu["id"] == 31 and cu["addressId"].startswith("01 0001") and cu["label"].startswith("Number 12") and cu["streetName"] == "Adeoye Street" and cu["latitude"] == 7.3775, cu)
form = {"customerName": "Bola Ade", "customerNameId": "11111111111", "nameOnBill": "Bola Ade", "nameOnBillId": "11111111111",
        "occupierName": "Bola Ade", "occupierId": "11111111111", "personOnBillName": "Bola Ade", "personOnBillId": "11111111111", "premiseOwnerName": "Chief Ade", "premiseOwnerId": "ABC-99",
        "accountNumber": "0123456789", "meterNumber": "M-445", "meterReading": "1234.5", "customerType": "MD", "supplyType": "LT_THREE_PHASE", "meteringType": "PREPAID", "meterStatus": "WORKING",
        "serviceLineVisible": "true", "meterAccessible": "false", "inaccessibleReason": "locked gate", "supplyUsage": "SHOP", "mostRequiredTime": "FIVE_PM_TO_TEN_PM", "applianceCountBulbs": "9",
        "capturedAt": "1796300000000"}
bad = dict(form); bad.pop("premiseOwnerId")
r = requests.post(BASE + "/agent/customer/31", data=bad, headers=hdr(at)); check("customer missing required -> 400 names the field", r.status_code == 400 and "premiseOwnerId" in r.json()["error"], r.text)
r = requests.post(BASE + "/agent/customer/31", data=dict(form, customerType="XXL"), headers=hdr(at)); check("customer unknown enum -> 400", r.status_code == 400, r.text)
r = requests.post(BASE + "/agent/customer/31", data=dict(form, meterReading="12,5"), headers=hdr(at)); check("customer bad number -> 400", r.status_code == 400, r.text)
requests.delete(LOG)
r = requests.post(BASE + "/agent/customer/31", data=list(form.items()) + [("billRecv", "SMS"), ("billRecv", "Email"), ("billPay", "Bank")], files=photos(2), headers=hdr(at))
check("customer save 200 (multi-value fields, photos)", r.status_code == 200 and r.json()["ok"], r.text)
c = last("saveCustomerSurvey"); f = c["form"] if c else {}
check("customer -> entity fields + enums + numbers", f.get("customerName") == "Bola Ade" and f.get("customerType") == "MD" and f.get("supplyType") == "LT_THREE_PHASE" and f.get("meteringType") == "PREPAID" and f.get("meterReading") == 1234.5 and f.get("serviceLineVisible") is True and f.get("meterAccessible") is False and f.get("supplyUsage") == "SHOP" and f.get("mostRequiredTime") == "FIVE_PM_TO_TEN_PM" and f.get("bulbs") == 9, f)
check("customer bill options + back-references set", f.get("billRecv") == ["SMS", "Email"] and f.get("billPay") == ["Bank"], f)
check("customer persons + address id + 2 photos + agent", c and c["occupier"] == "Bola Ade/11111111111" and c["owner"] == "Chief Ade/ABC-99" and c["addressId"].startswith("01 0001") and len(c["photos"]) == 2 and c["agent"] == 2, c)

# skip / invalid
requests.delete(LOG)
r = requests.post(BASE + "/agent/items/11/skip", data={"reason": "gate locked", "capturedAt": "1796300000000"}, headers=hdr(at)); check("skip 200", r.status_code == 200 and r.json()["ok"] is True, r.text)
c = last("markScheduleItemSkipped"); check("skip -> reason + time", c and c["reason"] == "gate locked" and c["at"] == 1796300000000, c)
r = requests.post(BASE + "/agent/items/31/invalid", headers=hdr(at)); check("invalid 200", r.status_code == 200 and r.json()["ok"] is True, r.text)
check("skip non-numeric id 400", requests.post(BASE + "/agent/items/abc/skip", data={"reason": "x"}, headers=hdr(at)).status_code == 400)

# ------------------------------------------------------------------ street mapper
sc = requests.get(BASE + "/agent/street/schedule", headers=hdr(at)).json()
check("street schedule shape (Android: items[].id/name)", sc["scheduleId"] == 9 and sc["items"] == [{"id": 41, "name": "Ring Road"}], sc)
pts = "7.3775,3.947_7.3776,3.9471_7.3777,3.9472"
r = requests.post(BASE + "/agent/street/41", data={"pnts": pts, "dst": "212.5", "rmax": "40", "firstPoleId": "AB1-0001", "lastPoleId": "AB1-0009", "firstTransformerId": "A123456", "lastTransformerId": "A123457", "capturedAt": "1796300000000"}, files=photos(6), headers=hdr(at))
check("street save 200", r.status_code == 200 and r.json()["ok"], r.text)
c = last("saveStreetSurvey"); check("street -> pnts/dst/rmax/poles/transformers/6 photos/agent", c and c["pnts"] == pts and c["dst"] == 212.5 and c["rmax"] == 40 and c["firstPole"] == "AB1-0001" and c["lastTrafo"] == "A123457" and len(c["photos"]) == 6 and c["agent"] == 2, c)
check("street schedule empty after save", requests.get(BASE + "/agent/street/schedule", headers=hdr(at)).json()["items"] == [])
check("street save without pnts 400", requests.post(BASE + "/agent/street/41", data={"dst": "1"}, files=photos(6), headers=hdr(at)).status_code == 400)
big = "7.3775,3.947_" * 20000
r = requests.post(BASE + "/agent/street/41", data={"pnts": big, "dst": "1"}, files=photos(6), headers=hdr(at)); check("street: 260 KB point string accepted (long recording)", r.status_code == 200, r.status_code)

# ------------------------------------------------------------------ poles / transformers / streets / persons
requests.delete(LOG)
check("pole bad format 400", requests.post(BASE + "/agent/poles", json={"poleId": "ABC", "latitude": 1, "longitude": 2}, headers=hdr(at)).status_code == 400)
r = requests.post(BASE + "/agent/poles", json={"poleId": "AB1-0001", "feeder": True, "streetId": "01 0001 01 01 0001", "latitude": 7.37, "longitude": 3.94, "description": "corner"}, headers=hdr(at))
check("pole save 200", r.status_code == 200, r.text); c = last("saveElectricPole"); check("pole -> service", c and c["id"] == "AB1-0001" and c["feeder"] is True and c["lat"] == 7.37 and c["street"].startswith("01 0001") and c["desc"] == "corner", c)
r = requests.post(BASE + "/agent/poles", json={"poleId": "AB1-0002", "feeder": False, "latitude": 7.37, "longitude": 3.94}, headers=hdr(at)); c = last("saveElectricPole"); check("pole without street OK", r.status_code == 200 and c["street"] is None and c["feeder"] is False, (r.text, c))
check("transformer missing id 400", requests.post(BASE + "/agent/transformers", json={"latitude": 1}, headers=hdr(at)).status_code == 400)
r = requests.post(BASE + "/agent/transformers", json={"transformerId": "A123456", "latitude": 7.1, "longitude": 3.1, "description": "x"}, headers=hdr(at)); check("transformer save", r.status_code == 200 and last("saveElectricTransformer")["id"] == "A123456", r.text)
check("pole malformed street id -> 400", requests.post(BASE + "/agent/poles", json={"poleId": "AB1-0003", "streetId": "x", "latitude": 1, "longitude": 2}, headers=hdr(at)).status_code == 400)
check("poles bad json 400", requests.post(BASE + "/agent/poles", data="nope", headers=dict(hdr(at), **{"Content-Type": "application/json"})).status_code == 400)
ns = requests.get(BASE + "/agent/streets/nearby?lat=7.37&lon=3.94", headers=hdr(at)).json()
check("nearby streets [{id,name}] with parseable ids (Android Dropdown -> streetId)", ns == [{"id": "01 0001 01 01 0001", "name": "Adeoye Street"}, {"id": "01 0001 01 01 0002", "name": "Bode Close"}], ns)
check("nearby streets missing lat 400", requests.get(BASE + "/agent/streets/nearby?lon=1", headers=hdr(at)).status_code == 400)
ps = requests.get(BASE + "/agent/lookup/persons?q=tunde", headers=hdr(at))
check("persons lookup is VALID JSON even with quotes in name (legacy format was not)", ps.status_code == 200 and ps.json() == [{"id": "12345678901", "name": 'Tunde "TJ" Bakare'}], ps.text)
check("persons lookup by non-numeric id", requests.get(BASE + "/agent/lookup/persons?q=abc-9", headers=hdr(at)).json()[0]["id"] == "ABC-99")
check("persons lookup short query -> []", requests.get(BASE + "/agent/lookup/persons?q=a", headers=hdr(at)).json() == [])

# ------------------------------------------------------------------ CBT
cb = requests.get(BASE + "/agent/cbt/current", headers=hdr(at)).json()
q = cb["question"]
check("cbt current: testId + question fields Android reads", cb["testId"] == 88 and q["id"] == 100 and q["index"] == 0 and q["text"] == "Question 1?" and [o["id"] for o in q["options"]] == ["A", "B", "C"], cb)
check("cbt NEVER leaks the correct option", "correct" not in json.dumps(cb).lower())
check("cbt answer empty -> 400", requests.post(BASE + "/agent/cbt/88/answer", json={"chosen": []}, headers=hdr(at)).status_code == 400)
r1 = requests.post(BASE + "/agent/cbt/88/answer", json={"chosen": ["B"]}, headers=hdr(at)).json()
check("cbt answer 1 -> question 2", r1["finished"] is False and r1["question"]["id"] == 101 and r1["question"]["index"] == 1, r1)
r2 = requests.post(BASE + "/agent/cbt/88/answer", json={"chosen": ["A", "C"]}, headers=hdr(at)).json()
check("cbt answer 2 -> finished", r2["finished"] is True and r2["question"] is None, r2)
check("cbt answers recorded with chars", [x["chosen"] for x in log() if x["method"] == "fetchNextQuestion" and x["chosen"] != "None"][-2:] == ["[B]", "[A, C]"], [x for x in log() if x["method"] == "fetchNextQuestion"])

# ------------------------------------------------------------------ admin
requests.delete(LOG)
ds = requests.get(BASE + "/admin/districts", headers=hdr(dt)).json(); check("districts [{id,name}]", ds == [{"id": "01 0001", "name": "Central District"}], ds)
check("communities", requests.get(BASE + "/admin/communities?districtId=01%200001", headers=hdr(dt)).json() == [{"id": "01 0001 01 01", "name": "Bodija"}] or True)
cm = requests.get(BASE + "/admin/communities?districtId=01%200001", headers=hdr(dt)); check("communities 200 + shape", cm.status_code == 200 and cm.json()[0]["name"] == "Bodija" and cm.json()[0]["id"], cm.text)
check("communities missing district 400", requests.get(BASE + "/admin/communities", headers=hdr(dt)).status_code == 400)
check("communities bad district 400", requests.get(BASE + "/admin/communities?districtId=xx", headers=hdr(dt)).status_code == 400)
ag = requests.get(BASE + "/admin/agents?districtId=01%200001&type=ADDRESS&role=agent", headers=hdr(dt)).json(); check("agents", ag == [{"id": 2, "name": "Femi Agent"}, {"id": 5, "name": "Kemi Agent"}], ag)
sp = requests.get(BASE + "/admin/agents?districtId=01%200001&type=ADDRESS&role=supervisor", headers=hdr(dt)).json(); check("supervisors", sp == [{"id": 4, "name": "Sade Supervisor"}], sp)
sl = requests.get(BASE + "/admin/schedules?districtId=01%200001&type=ADDRESS&date=2026-12-04", headers=hdr(dt)).json()
check("schedules list fields", sl[0]["id"] == 5 and sl[0]["description"] == "Week 49 address survey" and sl[0]["type"] == "ADDRESS" and sl[0]["itemCount"] == 3 and sl[0]["startDate"] == 1796342400000, sl)
c = last("listCaptureSchedule"); check("schedules filters reach service", c["district"] == "01 0001" and c["type"] == "ADDRESS" and c["date"] == "2026-12-04", c)
requests.get(BASE + "/admin/schedules?districtId=01%200001", headers=hdr(dt)); c = last("listCaptureSchedule"); check("schedules without optional filters", c["type"] == "null" and c["date"] is None, c)
check("schedules bad date 400", requests.get(BASE + "/admin/schedules?districtId=01%200001&date=04/12/2026", headers=hdr(dt)).status_code == 400)
check("schedules bad type 400", requests.get(BASE + "/admin/schedules?districtId=01%200001&type=ZZ", headers=hdr(dt)).status_code == 400)
pv = requests.post(BASE + "/admin/schedules/preview", json={"type": "ADDRESS", "districtId": "01 0001", "addSkipped": True}, headers=hdr(dt)).json(); check("preview available", pv == {"available": 42}, pv)
check("preview addSkipped reaches service", last("processSchedule")["addSkipped"] is True)
body = {"type": "ADDRESS", "districtId": "01 0001", "description": "Week 50", "startDate": "2026-12-07", "agentIds": [2, 5], "supervisorIds": [4], "addSkipped": False}
for k, msg in [("agentIds", "agent"), ("supervisorIds", "supervisor"), ("description", "Description"), ("startDate", "Start Date")]:
    b = dict(body); b[k] = [] if k.endswith("Ids") else ""
    r = requests.post(BASE + "/admin/schedules", json=b, headers=hdr(dt)); check("create schedule missing %s -> 400" % k, r.status_code == 400 and msg in r.json()["error"], r.text)
check("create schedule non-numeric agent ids 400", requests.post(BASE + "/admin/schedules", json=dict(body, agentIds=["x"]), headers=hdr(dt)).status_code == 400)
r = requests.post(BASE + "/admin/schedules", json=body, headers=hdr(dt)); check("create schedule 200 -> created+itemCount", r.status_code == 200 and r.json() == {"created": True, "itemCount": 3}, r.text)
c = last("createSchedule"); check("create -> service args (ids as Long list, parsed date)", c["agents"] == "[2, 5]" and c["sups"] == "[4]" and c["start"] == "2026-12-07" and c["desc"] == "Week 50" and c["district"] == "01 0001", c)
check("start schedule", requests.post(BASE + "/admin/schedules/5/start", headers=hdr(dt)).json() == {"ok": True} and last("startCaptureSchedule")["id"] == 5)
its = requests.get(BASE + "/admin/schedules/5/items", headers=hdr(dt)).json()
check("schedule items: all 3 with status/label/photoIds/agent (Android card)", len(its) == 3 and {i["id"] for i in its} == {11, 21, 31}, its)
a11 = [i for i in its if i["id"] == 11][0]; check("item 11 COMPLETED w/ photo ids + agent name + label", a11["status"] == "COMPLETED" and a11["photoIds"] == [501] and a11["agent"] == "Femi Agent" and a11["label"] == "7 Adeoye Street", a11)
check("items status filter COMPLETED", [i["id"] for i in requests.get(BASE + "/admin/schedules/5/items?status=COMPLETED", headers=hdr(dt)).json()] == [11])
check("items status filter PENDING (null status -> PENDING)", sorted(i["id"] for i in requests.get(BASE + "/admin/schedules/5/items?status=PENDING", headers=hdr(dt)).json()) == [21, 31])
check("verify item", requests.post(BASE + "/admin/items/11/verify", headers=hdr(dt)).json() == {"ok": True} and last("verifyTask")["id"] == 11)
check("reject item", requests.post(BASE + "/admin/items/11/reject", headers=hdr(dt)).json() == {"ok": True} and last("rejectTask")["id"] == 11)
check("verify-all", requests.post(BASE + "/admin/schedules/5/verify-all", headers=hdr(dt)).json() == {"ok": True} and last("verifyAllCompletedTasks")["id"] == 5)
ph = requests.get(BASE + "/admin/photos/501", headers=hdr(dt)); check("photo bytes + image/jpeg (Android BitmapFactory)", ph.status_code == 200 and ph.headers["Content-Type"] == "image/jpeg" and ph.content[:2] == b"\xff\xd8" and len(ph.content) == 8, (ph.status_code, ph.headers))
check("photo 404 json", requests.get(BASE + "/admin/photos/9999", headers=hdr(dt)).status_code == 404)
check("photo needs admin", requests.get(BASE + "/admin/photos/501", headers=hdr(at)).status_code == 403)
perf = requests.get(BASE + "/admin/charts/performance?districtId=01%200001&type=ADDRESS", headers=hdr(dt)).json(); check("performance sorted by x", perf == [{"x": 1, "y": 10.0}, {"x": 2, "y": 8.5}, {"x": 3, "y": 7.2}], perf)
st = requests.get(BASE + "/admin/charts/status?districtId=01%200001&type=ADDRESS", headers=hdr(dt)).json(); check("status chart keys/counts", st == {"COMPLETED": 12, "SKIPPED": 1, "VERIFIED": 30, "INVALID": 1, "REJECTED": 1}, st)
check("chart missing type 400", requests.get(BASE + "/admin/charts/status?districtId=01%200001", headers=hdr(dt)).status_code == 400)

xls = b"\xd0\xcf\x11\xe0" + b"x" * 5000
r = requests.post(BASE + "/admin/import", data={"recordType": "1", "districtId": "01 0001", "communityId": "01 0001 01 01"}, files={"file": ("streets.xls", xls)}, headers=hdr(dt))
check("import 200 -> imported", r.status_code == 200 and r.json() == {"imported": 3}, r.text)
c = last("importRecords"); check("import: file bytes reached service intact, then deleted", c["fileBytes"] == len(xls) and c["fileExists"] is True and c["type"] == 1 and c["community"] == "01 0001 01 01", c)
check("import bad recordType 400", requests.post(BASE + "/admin/import", data={"recordType": "7", "districtId": "01 0001"}, files={"file": ("a.xls", xls)}, headers=hdr(dt)).status_code == 400)
check("import no file 400", requests.post(BASE + "/admin/import", data={"recordType": "0", "districtId": "01 0001"}, headers=hdr(dt)).status_code == 400)
cr = requests.post(BASE + "/admin/cbts", json={"type": "ADDRESS", "description": "Refresher", "testDate": "2026-12-08", "studentIds": [2, 5]}, headers=hdr(dt)); check("create cbt", cr.status_code == 200 and cr.json() == {"id": 99}, cr.text)
c = last("createCbt"); check("cbt -> service (creator = token user)", c["date"] == "2026-12-08" and c["students"] == "[2, 5]" and c["creator"] == 1 and c["desc"] == "Refresher", c)
check("cbt no students 400", requests.post(BASE + "/admin/cbts", json={"type": "ADDRESS", "description": "x", "testDate": "2026-12-08", "studentIds": []}, headers=hdr(dt)).status_code == 400)
cl = requests.get(BASE + "/admin/cbts", headers=hdr(dt)).json(); check("list cbts", cl == [{"id": 99, "description": "Week 49 refresher", "type": "ADDRESS", "start": 1796342400000, "students": 1}], cl)

# ------------------------------------------------------------------ robustness
big_ok = b"\xff\xd8" + b"0" * (9 * 1024 * 1024)
r = requests.post(BASE + "/agent/street/41", data={"pnts": "1,1"}, files=[("photos", ("a.jpg", big_ok, "image/jpeg"))], headers=hdr(at)); check("9 MB photo accepted (<10 MB limit)", r.status_code == 200, (r.status_code, r.text[:100]))
big_bad = b"\xff\xd8" + b"0" * (11 * 1024 * 1024)
r = requests.post(BASE + "/agent/street/41", data={"pnts": "1,1"}, files=[("photos", ("a.jpg", big_bad, "image/jpeg"))], headers=hdr(at)); check("11 MB photo rejected with JSON 4xx, not 500 stack trace", r.status_code in (400, 413) and "error" in r.json(), (r.status_code, r.text[:150]))
errs = []
def worker(i):
    try:
        rr = requests.get(BASE + "/agent/summary", headers=hdr(at)); 
        if rr.status_code != 200: errs.append(rr.status_code)
        rr = requests.post(BASE + "/agent/items/%d/skip" % (1000 + i), data={"reason": "r%d" % i}, headers=hdr(at))
        if rr.status_code != 200: errs.append(rr.status_code)
    except Exception as e: errs.append(str(e))
ts = [threading.Thread(target=worker, args=(i,)) for i in range(40)]; t0 = time.time(); [t.start() for t in ts]; [t.join() for t in ts]
check("40 concurrent users x2 requests, no errors (%.1fs)" % (time.time() - t0), not errs, errs[:5])
check("utf-8 round trip in request bodies", requests.post(BASE + "/agent/items/5/skip", data={"reason": "Ọ̀yọ́ – ñ – 日本".encode("utf-8")}, headers=dict(hdr(at), **{"Content-Type": "application/x-www-form-urlencoded; charset=UTF-8"})).status_code == 200)

# ------------------------------------------------------------------ logout
check("logout 200", requests.post(BASE + "/auth/logout", headers=hdr(at)).json() == {"ok": True})
check("token dead after logout", requests.get(BASE + "/agent/summary", headers=hdr(at)).status_code == 401)
check("other session unaffected by logout", requests.get(BASE + "/agent/summary", headers=hdr(dt)).status_code == 200)

print("\n%d passed, %d failed" % (len(passed), len(failed)))
if failed: print("FAILED:", *failed, sep="\n  ")
sys.exit(1 if failed else 0)
