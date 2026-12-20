package com.dhurgaweighbridge.app

import android.os.Bundle
import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PavtiScreen() }
    }
}

data class PavtiRecord(val vehicle: String, val date: String, val loading: String, val mt: String, val net: String, val paid: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PavtiScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val today = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date()) }
    var vehicle by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(today) }
    var loading by remember { mutableStateOf("49310") }
    var mt by remember { mutableStateOf("14440") }
    var paid by remember { mutableStateOf("100") }
    var showHistory by remember { mutableStateOf(false) }
    var records by remember { mutableStateOf(loadRecords(context)) }
    val net = (loading.toLongOrNull() ?: 0L) - (mt.toLongOrNull() ?: 0L)

    MaterialTheme {
        Scaffold(topBar = {
            CenterAlignedTopAppBar(title = { Text("Dhurga Way Bridge", fontWeight = FontWeight.Bold) })
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Dusarbid • कांटा पावती", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    TextButton(onClick = { showHistory = !showHistory }) {
                        Text(if (showHistory) "नई पावती" else "पुरानी पावती (${records.size})")
                    }
                }
                if (showHistory) {
                    Text("पुरानी पावतियाँ", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    if (records.isEmpty()) {
                        Text("अभी कोई पावती सेव नहीं है।")
                    } else {
                        records.forEachIndexed { index, r ->
                            Card(Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("गाड़ी: ${r.vehicle}  •  ${r.date}", fontWeight = FontWeight.Bold)
                                    Text("Loading: ${r.loading} kg   M.T.: ${r.mt} kg")
                                    Text("Net Weight: ${r.net} kg   •   ₹${r.paid} Paid")
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        TextButton(onClick = {
                                            vehicle = r.vehicle; date = r.date; loading = r.loading; mt = r.mt; paid = r.paid
                                            showHistory = false
                                        }) { Text("खोलें") }
                                        TextButton(onClick = {
                                            printReceipt(context, r.vehicle, r.date, r.loading, r.mt, r.net, r.paid)
                                        }) { Text("प्रिंट") }
                                        TextButton(onClick = {
                                            records = records.filterIndexed { i, _ -> i != index }
                                            saveRecords(context, records)
                                        }) { Text("हटाएँ") }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    OutlinedTextField(vehicle, { vehicle = it.uppercase() }, label = { Text("Vehicle No.") }, placeholder = { Text("उदा. CG07CU4536") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    val previous = records.firstOrNull { it.vehicle.equals(vehicle.trim(), ignoreCase = true) && vehicle.isNotBlank() }
                    if (previous != null) {
                        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("इस गाड़ी की पिछली पावती मिली", fontWeight = FontWeight.Bold)
                                Text("तारीख: ${previous.date}")
                                Text("Loading: ${previous.loading} kg  •  M.T.: ${previous.mt} kg")
                                Text("Net Weight: ${previous.net} kg  •  ₹${previous.paid} Paid")
                                TextButton(onClick = {
                                    date = today
                                    loading = previous.loading
                                    mt = previous.mt
                                    paid = previous.paid
                                }) { Text("पिछला वजन भरें") }
                            }
                        }
                    }
                    OutlinedTextField(date, { date = it }, label = { Text("Date (dd/mm/yyyy)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(loading, { loading = it.filter(Char::isDigit) }, label = { Text("Loading Weight (kg)") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    OutlinedTextField(mt, { mt = it.filter(Char::isDigit) }, label = { Text("M.T. Weight / Tare (kg)") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    OutlinedTextField(net.toString(), {}, label = { Text("Net Weight (kg) — automatic") }, modifier = Modifier.fillMaxWidth(), readOnly = true)
                    OutlinedTextField(paid, { paid = it.filter(Char::isDigit) }, label = { Text("Paid (₹)") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text("PAVTI PREVIEW", fontWeight = FontWeight.Bold)
                            Text("Dhurga Way Bridge", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                            Text("Dusarbid")
                            HorizontalDivider()
                            Text("Vehicle: ${vehicle.ifBlank { "—" }}")
                            Text("Date: $date")
                            Text("Loading Weight: ${loading.ifBlank { "0" }} kg")
                            Text("M.T. Weight: ${mt.ifBlank { "0" }} kg")
                            Text("Net Weight: $net kg", fontWeight = FontWeight.Bold)
                            Text("₹$paid Paid")
                            Text("Suraj Kumar", fontWeight = FontWeight.Bold)
                        }
                    }
                    Button(
                        onClick = {
                            val record = PavtiRecord(vehicle.trim(), date.trim(), loading, mt, net.toString(), paid.ifBlank { "0" })
                            records = listOf(record) + records
                            saveRecords(context, records)
                            printReceipt(context, record.vehicle, record.date, record.loading, record.mt, record.net, record.paid)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = vehicle.isNotBlank() && date.isNotBlank() && loading.isNotBlank() && mt.isNotBlank() && net >= 0
                    ) { Text("पावती सेव करें और प्रिंट / PDF निकालें") }
                    OutlinedButton(onClick = { vehicle = ""; date = today; loading = ""; mt = ""; paid = "100" }, modifier = Modifier.fillMaxWidth()) {
                        Text("नई पावती")
                    }
                    Text("Net Weight = Loading Weight − M.T. Weight", style = MaterialTheme.typography.bodySmall)
                    Text("पावती फोन में सेव रहेगी। पुरानी पावती देखने के लिए ऊपर “पुरानी पावती” दबाएँ।", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

fun loadRecords(context: Context): List<PavtiRecord> {
    val raw = context.getSharedPreferences("pavti_store", Context.MODE_PRIVATE).getString("records", "[]") ?: "[]"
    return try {
        val arr = org.json.JSONArray(raw)
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            PavtiRecord(o.optString("vehicle"), o.optString("date"), o.optString("loading"), o.optString("mt"), o.optString("net"), o.optString("paid"))
        }
    } catch (_: Exception) { emptyList() }
}

fun saveRecords(context: Context, records: List<PavtiRecord>) {
    val arr = org.json.JSONArray()
    records.forEach { r ->
        arr.put(org.json.JSONObject().put("vehicle", r.vehicle).put("date", r.date)
            .put("loading", r.loading).put("mt", r.mt).put("net", r.net).put("paid", r.paid))
    }
    context.getSharedPreferences("pavti_store", Context.MODE_PRIVATE).edit().putString("records", arr.toString()).apply()
}

fun printReceipt(context: Context, vehicle: String, date: String, loading: String, mt: String, net: String, paid: String) {
    fun esc(s: String) = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
    val html = """
        <html><head><meta name="viewport" content="width=device-width, initial-scale=1"><style>
        body{font-family:Arial,sans-serif;padding:28px;color:#111}.sheet{border:2px solid #123d85;padding:24px;min-height:90vh}
        h1{text-align:center;color:#123d85;font-size:30px;margin:8px 0}.place{text-align:right;color:#123d85;font-weight:bold;font-size:18px}
        h2{text-align:center;border:2px solid #123d85;padding:10px;color:#123d85}.meta{margin:28px 0;line-height:2;font-weight:bold}
        table{width:100%;border-collapse:collapse;margin-top:25px;font-size:18px}td{border:1.5px solid #123d85;padding:17px;font-weight:bold}
        td:first-child{text-align:center;width:35%}.paid{text-align:right;margin:32px 10px;font-size:20px;font-weight:bold}
        .sign{text-align:right;margin-top:150px;font-weight:bold;color:#123d85}
        </style></head><body><div class="sheet"><h1>Dhurga Way Bridge</h1><div class="place">Dusarbid</div>
        <h2>Kata Pavti / Weighment Slip</h2><div class="meta">Vehicle No.: ${esc(vehicle)}<br>Date: ${esc(date)}</div>
        <table><tr><td>${esc(loading)} kg</td><td>Loading Weight</td></tr><tr><td>${esc(mt)} kg</td><td>M.T. Weight</td></tr><tr><td>${esc(net)} kg</td><td>Net Weight</td></tr></table>
        <div class="paid">₹${esc(paid)} Paid</div><div class="sign">____________________<br>Suraj Kumar</div></div></body></html>
    """.trimIndent()
    val web = WebView(context)
    web.webViewClient = object : WebViewClient() {
        override fun onPageFinished(view: WebView?, url: String?) {
            val manager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
            manager.print("Dhurga Way Bridge Pavti", web.createPrintDocumentAdapter("Kata Pavti"), PrintAttributes.Builder().build())
        }
    }
    web.loadDataWithBaseURL(null, html, "text/HTML", "UTF-8", null)
}
