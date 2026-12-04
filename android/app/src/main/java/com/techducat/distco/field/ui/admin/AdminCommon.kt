package com.techducat.distco.field.ui.admin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.techducat.distco.field.data.Api
import com.techducat.distco.field.data.Session
import com.techducat.distco.field.data.mapObjects
import com.techducat.distco.field.ui.Dropdown
import com.techducat.distco.field.ui.Loader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val CAPTURE_TYPES = listOf("STREET" to "Street", "ADDRESS" to "Address", "POLYGON" to "Polygon", "CUSTOMER" to "Customer")

fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

/** District selector bound to the persisted admin district. Renders [content] with the selected district id. */
@Composable
fun DistrictBar(content: @Composable (districtId: String) -> Unit) {
    Loader("districts", { Api.getArray("/admin/districts").mapObjects { it.getString("id") to it.getString("name") } }) { list, _ ->
        val chosen = Session.adminDistrictId?.takeIf { id -> list.any { it.first == id } } ?: list.firstOrNull()?.first
        LaunchedEffect(chosen) { if (chosen != Session.adminDistrictId) Session.setAdminDistrict(chosen) }
        Dropdown("District", list, chosen, { Session.setAdminDistrict(it) })
        if (chosen != null) content(chosen) else Text("No districts are configured on the server.")
    }
}

@Composable
fun CheckList(items: List<Pair<Long, String>>, selected: Set<Long>, onChange: (Set<Long>) -> Unit) {
    items.forEach { (id, name) ->
        Row(Modifier.fillMaxWidth().clickable { onChange(if (id in selected) selected - id else selected + id) }, verticalAlignment = Alignment.CenterVertically) {
            Checkbox(id in selected, { onChange(if (it) selected + id else selected - id) })
            Text(name)
        }
    }
    if (items.isEmpty()) Text("None available.")
}
