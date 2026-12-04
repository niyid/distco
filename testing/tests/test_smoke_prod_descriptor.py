"""Runs against the context deployed with the PRODUCTION web.xml (verbatim) + Spring stand-ins, i.e. the bean is found
through the reflective Spring lookup rather than pre-set by the test harness."""
import sys, requests
BASE = "http://localhost:8080/distcow-prod/api/v1"
ok = True
def check(n, c, d=""):
    global ok; ok &= bool(c); print(("PASS " if c else "FAIL ") + n + ("" if c else "   <-- " + str(d)[:200]))
r = requests.get(BASE + "/ping"); check("prod web.xml: servlet mapped, ping 200", r.status_code == 200 and r.json()["ok"], r.text)
check("prod web.xml: /api/* passes through the OpenEntityManagerInView filter", r.headers.get("X-Stub-OEMIV") == "1", r.headers)
check("prod web.xml: unauthenticated -> 401", requests.get(BASE + "/agent/summary").status_code == 401)
l = requests.post(BASE + "/auth/login", json={"username": "agent", "password": "secret"})
check("AgentService resolved via reflective Spring lookup (login works)", l.status_code == 200 and l.json()["user"]["role"] == "AGENT", l.text)
h = {"Authorization": "Bearer " + l.json()["token"]}
check("agent data flows through lookup", requests.get(BASE + "/agent/summary", headers=h).json() == {"address": 1, "polygon": 1, "customer": 1})
a = requests.post(BASE + "/auth/login", json={"username": "admin", "password": "secret"}).json()["token"]
check("admin district list", requests.get(BASE + "/admin/districts", headers={"Authorization": "Bearer " + a}).json()[0]["name"] == "Central District")
check("multipart upload under prod descriptor (@MultipartConfig on the servlet class)", requests.post(BASE + "/agent/address/11", data={"floors": "1", "wings": "1", "stairs": "1"}, files=[("photos", ("a.jpg", b"\xff\xd8\xff" + b"0" * 100, "image/jpeg"))], headers=h).status_code == 200)
check("outside /api not served", requests.get("http://localhost:8080/distcow-prod/index.html").status_code == 404)
print("OK" if ok else "FAILED"); sys.exit(0 if ok else 1)
