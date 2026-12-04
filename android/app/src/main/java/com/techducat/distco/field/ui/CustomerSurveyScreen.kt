package com.techducat.distco.field.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.techducat.distco.field.data.Api
import com.techducat.distco.field.data.ApiException
import com.techducat.distco.field.data.long
import com.techducat.distco.field.data.dbl
import com.techducat.distco.field.data.mapObjects
import com.techducat.distco.field.util.Photos
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File

private val CUSTOMER_TYPES = listOf("MD" to "MD", "NMD" to "NMD")
private val SUPPLY_TYPES = listOf("LT_SINGLE_PHASE" to "LT single phase", "LT_THREE_PHASE" to "LT three phase", "KV_SUPPLY_11" to "11 kV", "KV_SUPPLY_33" to "33 kV")
private val METER_TYPES = listOf("PREPAID" to "Prepaid", "CREDIT" to "Credit", "DIRECT" to "Direct")
private val METER_STATUS = listOf("WORKING" to "Working", "FAULTY" to "Faulty")
private val USAGE = listOf("RESIDENTIAL" to "Residential", "SHOP" to "Shop", "EATERY" to "Eatery", "BANK" to "Bank", "HOTEL" to "Hotel", "SCHOOL" to "School", "OFFICE" to "Office", "RELIGIOUS_EST" to "Religious establishment")
private val TIMES = listOf("SIX_AM_TO_TEN_AM" to "6 am – 10 am", "TEN_AM_TO_FIVE_PM" to "10 am – 5 pm", "FIVE_PM_TO_TEN_PM" to "5 pm – 10 pm", "TEN_PM_TO_SIX_AM" to "10 pm – 6 am")
private val BILL_RECV = listOf("Email", "SMS", "Hand delivery", "Post")
private val BILL_PAY = listOf("Bank", "Online", "Vendor", "Cash office")
private val APPLIANCES = listOf(
    "applianceCountBulbs" to "Bulbs", "applianceCountFans" to "Fans", "applianceCountTelevisions" to "Televisions",
    "applianceCountRefrigerators" to "Refrigerators", "applianceCountAirConditioners" to "Air conditioners",
    "applianceCountWaterHeaters" to "Water heaters", "applianceCountElectricCookers" to "Electric cookers",
    "applianceCountMixers" to "Mixers", "applianceCountPressingIrons" to "Pressing irons",
    "applianceCountMicrowaveOvens" to "Microwave ovens", "applianceCountOthers" to "Other appliances",
)

@Composable
fun CustomerSurveyScreen(onBack: () -> Unit) {
    AppScaffold("Customer survey", onBack = onBack) { pad ->
        Box(Modifier.padding(pad)) {
            Loader(Unit, { Api.getObject("/agent/next?type=CUSTOMER") }) { data, reload ->
                val item = data.optJSONObject("item")
                if (item == null) {
                    ScreenColumn(PaddingValues(0.dp)) {
                        Text("You have nothing pending for today in this category.")
                        Button(onClick = reload) { Text("Check again") }
                    }
                } else key(item.getLong("id")) { CustomerForm(item, data.optJSONObject("stats"), reload) }
            }
        }
    }
}

@Composable
private fun CustomerForm(item: JSONObject, stats: JSONObject?, onSaved: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val itemId = item.getLong("id")

    // plain text/choice fields live in one saveable map so rotation/camera round-trips keep them
    val text = rememberSaveable(saver = androidx.compose.runtime.saveable.mapSaver(
        save = { it.toMap() }, restore = { m -> mutableStateMapOf<String, String>().also { s -> m.forEach { (k, v) -> s[k] = v as String } } })
    ) { mutableStateMapOf<String, String>() }
    fun t(k: String) = text[k] ?: ""

    var joints by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var visible by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var accessible by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var sealedOk by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var billRecv by rememberSaveable { mutableStateOf(setOf<String>().toList()) }
    var billPay by rememberSaveable { mutableStateOf(setOf<String>().toList()) }
    var photo1 by rememberSaveable { mutableStateOf<String?>(null) }
    var photo2 by rememberSaveable { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }
    var picker by remember { mutableStateOf<String?>(null) }   // "occupier" | "bill" | "owner"
    var skipDialog by remember { mutableStateOf(false) }
    var invalidDialog by remember { mutableStateOf(false) }

    fun f(label: String, key: String, kb: KeyboardType = KeyboardType.Text) =
        @Composable { Field(label, t(key), { text[key] = it }, keyboard = kb) }

    ScreenColumn(PaddingValues(0.dp)) {
        Text(item.optString("label"), style = MaterialTheme.typography.titleLarge)
        Text(item.optString("streetName"), style = MaterialTheme.typography.bodyMedium)
        stats?.let { Stats(it.long("recordCount"), it.dbl("averageCompletion")) }

        SectionTitle("Customer")
        f("Name of customer", "customerName")()
        f("Customer identification", "customerNameId")()
        f("Name on bill", "nameOnBill")()
        f("Bill person identification", "nameOnBillId")()
        f("Account number", "accountNumber")()
        f("Phone number", "phoneNumber", KeyboardType.Phone)()
        f("Email", "emailAddress", KeyboardType.Email)()

        SectionTitle("People at the premises")
        PersonRow("Occupier", t("occupierName"), t("occupierId")) { picker = "occupier" }
        PersonRow("Person on bill", t("personOnBillName"), t("personOnBillId")) { picker = "bill" }
        PersonRow("Premise owner", t("premiseOwnerName"), t("premiseOwnerId")) { picker = "owner" }

        SectionTitle("Meter & supply")
        f("Meter number", "meterNumber")()
        f("Meter reading", "meterReading", KeyboardType.Decimal)()
        Dropdown("Customer type", CUSTOMER_TYPES, text["customerType"], { text["customerType"] = it ?: "" }, allowClear = true)
        Dropdown("Supply type", SUPPLY_TYPES, text["supplyType"], { text["supplyType"] = it ?: "" }, allowClear = true)
        Dropdown("Metering type", METER_TYPES, text["meteringType"], { text["meteringType"] = it ?: "" }, allowClear = true)
        Dropdown("Meter status", METER_STATUS, text["meterStatus"], { text["meterStatus"] = it ?: "" }, allowClear = true)
        f("Average daily hours of supply", "averageDailyHourSupply", KeyboardType.Decimal)()
        YesNo("Service line visible?", visible) { visible = it }
        YesNo("Service line has joints?", joints) { joints = it }
        YesNo("Meter accessible?", accessible) { accessible = it }
        if (accessible == false) f("Why is it inaccessible?", "inaccessibleReason")()
        YesNo("Meter properly sealed?", sealedOk) { sealedOk = it }

        SectionTitle("Usage")
        Dropdown("Supply usage", USAGE, text["supplyUsage"], { text["supplyUsage"] = it ?: "" }, allowClear = true)
        Dropdown("Most required time", TIMES, text["mostRequiredTime"], { text["mostRequiredTime"] = it ?: "" }, allowClear = true)
        f("Other electricity use", "electUseOther")()
        Text("Appliances (count)", style = MaterialTheme.typography.titleSmall)
        APPLIANCES.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (k, l) -> Field(l, t(k), { text[k] = it.filter(Char::isDigit) }, Modifier.weight(1f), KeyboardType.Number) }
                if (row.size == 1) Box(Modifier.weight(1f)) {}
            }
        }

        SectionTitle("Billing")
        ChecklistRow("Receive bill by", BILL_RECV, billRecv) { billRecv = it }
        ChecklistRow("Pay bill by", BILL_PAY, billPay) { billPay = it }

        SectionTitle("Notes & photos")
        f("Existing issues", "existingIssues")()
        f("Suggestions", "suggestions")()
        f("Remarks", "remarks")()
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PhotoSlot("Premises", photo1, { photo1 = it }, Modifier.weight(1f))
            PhotoSlot("Meter", photo2, { photo2 = it }, Modifier.weight(1f))
        }

        Banner(err)
        Button(enabled = !busy, modifier = Modifier.fillMaxWidth(), onClick = {
            val required = listOf(
                "customerName" to "Name of customer", "customerNameId" to "Customer identification", "nameOnBill" to "Name on bill",
                "nameOnBillId" to "Bill person identification", "occupierId" to "Occupier", "personOnBillId" to "Person on bill", "premiseOwnerId" to "Premise owner",
            )
            err = required.firstOrNull { t(it.first).isBlank() }?.let { "'${it.second}' is required." }
            if (err != null) return@Button
            busy = true
            scope.launch {
                try {
                    val files = withContext(Dispatchers.IO) { listOfNotNull(photo1, photo2).map { Photos.prepareForUpload(ctx, File(it)) } }
                    val fields = mutableMapOf<String, String?>()
                    text.forEach { (k, v) -> if (v.isNotBlank()) fields[k] = v.trim() }
                    joints?.let { fields["serviceLineHasJoints"] = it.toString() }
                    visible?.let { fields["serviceLineVisible"] = it.toString() }
                    accessible?.let { fields["meterAccessible"] = it.toString() }
                    sealedOk?.let { fields["meterProperlySealed"] = it.toString() }
                    fields["capturedAt"] = System.currentTimeMillis().toString()
                    Api.postMultipart("/agent/customer/$itemId", fields, multi = mapOf("billRecv" to billRecv, "billPay" to billPay), photos = files)
                    Photos.clear(ctx)
                    onSaved()
                } catch (e: ApiException) {
                    err = e.message
                } finally { busy = false }
            }
        }) { Text(if (busy) "Saving…" else "Save & next") }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(enabled = !busy, onClick = { skipDialog = true }) { Text("Skip") }
            OutlinedButton(enabled = !busy, onClick = { invalidDialog = true }) { Text("Address invalid") }
        }
    }

    picker?.let { which ->
        PersonPicker(
            onDismiss = { picker = null },
            onPick = { id, name ->
                when (which) {
                    "occupier" -> { text["occupierId"] = id; text["occupierName"] = name }
                    "bill" -> { text["personOnBillId"] = id; text["personOnBillName"] = name }
                    else -> { text["premiseOwnerId"] = id; text["premiseOwnerName"] = name }
                }
                picker = null
            },
        )
    }
    if (skipDialog) ReasonDialog("Skip this address", onDismiss = { skipDialog = false }, onConfirm = { reason ->
        skipDialog = false; busy = true
        scope.launch {
            try {
                Api.postForm("/agent/items/$itemId/skip", mapOf("reason" to reason, "capturedAt" to System.currentTimeMillis().toString()))
                onSaved()
            } catch (e: ApiException) { err = e.message } finally { busy = false }
        }
    })
    if (invalidDialog) AlertDialog(
        onDismissRequest = { invalidDialog = false },
        title = { Text("Mark address as invalid?") },
        text = { Text("Use this when the address does not exist.") },
        confirmButton = {
            TextButton(onClick = {
                invalidDialog = false; busy = true
                scope.launch {
                    try { Api.postForm("/agent/items/$itemId/invalid", emptyMap()); onSaved() }
                    catch (e: ApiException) { err = e.message } finally { busy = false }
                }
            }) { Text("Mark invalid") }
        },
        dismissButton = { TextButton(onClick = { invalidDialog = false }) { Text("Cancel") } },
    )
}

@Composable
private fun PersonRow(label: String, name: String, id: String, onPick: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        androidx.compose.foundation.layout.Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text(if (name.isBlank()) "Not selected" else "$name ($id)")
        }
        OutlinedButton(onClick = onPick) { Text(if (name.isBlank()) "Select" else "Change") }
    }
}

@Composable
private fun ChecklistRow(label: String, options: List<String>, selected: List<String>, onChange: (List<String>) -> Unit) {
    androidx.compose.foundation.layout.Column {
        Text(label, style = MaterialTheme.typography.titleSmall)
        options.forEach { o ->
            Row(Modifier.fillMaxWidth().clickable { onChange(if (o in selected) selected - o else selected + o) }, verticalAlignment = Alignment.CenterVertically) {
                Checkbox(o in selected, { onChange(if (it) selected + o else selected - o) })
                Text(o)
            }
        }
    }
}

/** Search existing persons by name/ID, or type a new one (name + ID). */
@Composable
private fun PersonPicker(onDismiss: () -> Unit, onPick: (id: String, name: String) -> Unit) {
    var q by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var msg by remember { mutableStateOf<String?>(null) }
    var newName by remember { mutableStateOf("") }
    var newId by remember { mutableStateOf("") }

    LaunchedEffect(q) {
        if (q.trim().length < 2) { results = emptyList(); return@LaunchedEffect }
        delay(350)   // debounce typing
        try {
            results = Api.getArray("/agent/lookup/persons?q=" + java.net.URLEncoder.encode(q.trim(), "UTF-8")).mapObjects { it.optString("id") to it.optString("name") }
            msg = null
        } catch (e: ApiException) { msg = e.message }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select person") },
        text = {
            androidx.compose.foundation.layout.Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Field("Search name or ID", q, { q = it })
                Banner(msg)
                results.take(6).forEach { (id, name) ->
                    TextButton(onClick = { onPick(id, name) }) { Text("$name ($id)") }
                }
                Text("Not found? Add new:", style = MaterialTheme.typography.labelMedium)
                Field("Full name", newName, { newName = it })
                Field("ID number", newId, { newId = it })
            }
        },
        confirmButton = { TextButton(enabled = newName.isNotBlank() && newId.isNotBlank(), onClick = { onPick(newId.trim(), newName.trim()) }) { Text("Use new") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
