package com.alijaya.billing.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.alijaya.billing.data.local.AgentEntity
import com.alijaya.billing.data.local.AppSettingsState
import com.alijaya.billing.data.local.CollectorEntity
import com.alijaya.billing.data.local.InventoryItemEntity
import com.alijaya.billing.data.local.OdpEntity
import com.alijaya.billing.data.local.OltEntity
import com.alijaya.billing.data.local.RouterEntity
import com.alijaya.billing.data.local.TechnicianEntity
import com.alijaya.billing.domain.BillingEngine
import com.alijaya.billing.ui.AppUiState
import com.alijaya.billing.ui.collector.FiberGisMapCanvas
import com.alijaya.billing.ui.components.NocCard
import com.alijaya.billing.ui.components.SectionHeader
import com.alijaya.billing.ui.components.StatusBadge
import com.alijaya.billing.ui.components.nocFieldColors
import com.alijaya.billing.ui.theme.AccentCyan
import com.alijaya.billing.ui.theme.CardDark
import com.alijaya.billing.ui.theme.CardDarkAlt
import com.alijaya.billing.ui.theme.DangerRed
import com.alijaya.billing.ui.theme.PrimaryBlue
import com.alijaya.billing.ui.theme.SuccessGreen
import com.alijaya.billing.ui.theme.TextHint
import com.alijaya.billing.ui.theme.TextMuted
import com.alijaya.billing.ui.theme.TextWhite
import com.alijaya.billing.ui.theme.WarningAmber

@Composable
fun AdminNetworkContent(
    uiState: AppUiState,
    onSaveRouter: (RouterEntity) -> Unit,
    onSaveOlt: (OltEntity) -> Unit,
    onSaveOdp: (OdpEntity) -> Unit
) {
    var showAddRouter by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader("GIS Fiber Topology")
            FiberGisMapCanvas(uiState = uiState, modifier = Modifier.fillMaxWidth().height(210.dp))
        }
        item {
            SectionHeader("MikroTik Routers (${uiState.routers.size})", "+ Add Router") { showAddRouter = true }
        }
        items(uiState.routers, key = { it.id }) { r ->
            NocCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(r.name, color = TextWhite, fontWeight = FontWeight.Bold)
                        Text("${r.host}:${r.port} • PPPoE ${r.activePppoeCount} • Hotspot ${r.activeHotspotCount}", style = MaterialTheme.typography.bodySmall, color = AccentCyan)
                    }
                    StatusBadge(r.connectionStatus.uppercase(), if (r.connectionStatus == "online") SuccessGreen else WarningAmber)
                }
            }
        }
        item { SectionHeader("OLT Devices (${uiState.olts.size})") }
        items(uiState.olts, key = { "olt-${it.id}" }) { o ->
            NocCard(containerColor = CardDarkAlt) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(o.name, color = TextWhite, fontWeight = FontWeight.Bold)
                        Text("${o.brand} ${o.model} (${o.host})", style = MaterialTheme.typography.bodySmall, color = TextHint)
                    }
                    StatusBadge("${o.onlineOnus}/${o.totalOnus} ONUs", SuccessGreen)
                }
            }
        }
        item { SectionHeader("ODP Boxes (${uiState.odps.size})") }
        items(uiState.odps, key = { "odp-${it.id}" }) { odp ->
            NocCard(containerColor = CardDarkAlt) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(odp.name, color = TextWhite, fontWeight = FontWeight.Bold)
                        Text("${odp.areaName} • ${odp.address}", style = MaterialTheme.typography.bodySmall, color = TextHint)
                    }
                    Text("${odp.portUsed}/${odp.portCount} ports", color = AccentCyan, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showAddRouter) {
        var name by remember { mutableStateOf("") }
        var host by remember { mutableStateOf("") }
        var user by remember { mutableStateOf("api-billing") }
        AlertDialog(
            onDismissRequest = { showAddRouter = false },
            containerColor = CardDark,
            title = { Text("Add MikroTik Router", color = TextWhite, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Router Name") }, singleLine = true, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = host, onValueChange = { host = it }, label = { Text("IP / Hostname") }, singleLine = true, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = user, onValueChange = { user = it }, label = { Text("API Username") }, singleLine = true, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveRouter(RouterEntity(name = name, host = host, username = user))
                    showAddRouter = false
                }) { Text("Save Router") }
            },
            dismissButton = { TextButton(onClick = { showAddRouter = false }) { Text("Cancel", color = TextHint) } }
        )
    }
}

@Composable
fun AdminTeamContent(
    uiState: AppUiState,
    onSaveAgent: (AgentEntity) -> Unit,
    onTopUpAgent: (Int, Long) -> Unit,
    onSaveCollector: (CollectorEntity) -> Unit,
    onSaveTech: (TechnicianEntity) -> Unit
) {
    var showAddStaff by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Button(
                onClick = { showAddStaff = true },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Add Partner / Field Staff")
            }
        }
        item { SectionHeader("Partner Agents (${uiState.agents.size})") }
        items(uiState.agents, key = { "a-${it.id}" }) { a ->
            NocCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(a.name, color = TextWhite, fontWeight = FontWeight.Bold)
                        Text("@${a.username} • ${a.phone} • ${a.commissionPercent}% fee", style = MaterialTheme.typography.bodySmall, color = TextHint)
                        Text("Balance: ${BillingEngine.formatRupiah(a.balance)}", color = SuccessGreen, fontWeight = FontWeight.Bold)
                    }
                    Button(onClick = { onTopUpAgent(a.id, 100000L) }, colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)) {
                        Text("+100k", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item { SectionHeader("Field Collectors (${uiState.collectors.size})") }
        items(uiState.collectors, key = { "c-${it.id}" }) { c ->
            NocCard(containerColor = CardDarkAlt) {
                Text(c.name, color = TextWhite, fontWeight = FontWeight.Bold)
                Text("@${c.username} • ${c.phone} • Zone: ${c.areaName}", style = MaterialTheme.typography.bodySmall, color = AccentCyan)
            }
        }
        item { SectionHeader("Technicians (${uiState.technicians.size})") }
        items(uiState.technicians, key = { "t-${it.id}" }) { t ->
            NocCard(containerColor = CardDarkAlt) {
                Text(t.name, color = TextWhite, fontWeight = FontWeight.Bold)
                Text("@${t.username} • ${t.areaName}", style = MaterialTheme.typography.bodySmall, color = AccentCyan)
                Text("Attendance: ${t.lastAttendance}", style = MaterialTheme.typography.labelSmall, color = TextHint)
            }
        }
    }

    if (showAddStaff) {
        var roleKind by remember { mutableStateOf("agent") }
        var name by remember { mutableStateOf("") }
        var username by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddStaff = false },
            containerColor = CardDark,
            title = { Text("Register Team Member", color = TextWhite, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("agent" to "Agent", "collector" to "Collector", "tech" to "Tech").forEach { (k, label) ->
                            OutlinedButton(onClick = { roleKind = k }, modifier = Modifier.weight(1f)) {
                                Text(label, color = if (roleKind == k) AccentCyan else TextHint)
                            }
                        }
                    }
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, singleLine = true, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, singleLine = true, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    when (roleKind) {
                        "agent" -> onSaveAgent(AgentEntity(name = name, username = username, phone = phone))
                        "collector" -> onSaveCollector(CollectorEntity(name = name, username = username, phone = phone))
                        else -> onSaveTech(TechnicianEntity(name = name, username = username, phone = phone))
                    }
                    showAddStaff = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddStaff = false }) { Text("Cancel", color = TextHint) } }
        )
    }
}

@Composable
fun AdminInventoryContent(
    uiState: AppUiState,
    onAdjust: (InventoryItemEntity, Int) -> Unit,
    onAddItem: (InventoryItemEntity) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Button(onClick = { showAdd = true }, colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue), modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Add Warehouse Item")
            }
        }
        items(uiState.inventory, key = { it.id }) { item ->
            val lowStock = item.quantity <= item.minimumQty
            NocCard(borderColor = if (lowStock) WarningAmber else AccentCyan.copy(alpha = 0.25f)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.name, color = TextWhite, fontWeight = FontWeight.Bold)
                        Text("${item.category} • SKU: ${item.sku} • ${item.location}", style = MaterialTheme.typography.bodySmall, color = TextHint)
                        Text(
                            "Stock: ${item.quantity} ${item.unit} (Min: ${item.minimumQty})",
                            color = if (lowStock) WarningAmber else SuccessGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedButton(onClick = { onAdjust(item, -1) }) { Text("-1", color = DangerRed) }
                        OutlinedButton(onClick = { onAdjust(item, 1) }) { Text("+1", color = SuccessGreen) }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var name by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("ONT / Modem") }
        var sku by remember { mutableStateOf("") }
        var qty by remember { mutableStateOf("5") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            containerColor = CardDark,
            title = { Text("Add Inventory Item", color = TextWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Item Name") }, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = sku, onValueChange = { sku = it }, label = { Text("SKU") }, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = qty, onValueChange = { qty = it.filter { c -> c.isDigit() } }, label = { Text("Initial Qty") }, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    onAddItem(InventoryItemEntity(category = category, name = name, sku = sku.ifBlank { "SKU-${System.currentTimeMillis() % 1000}" }, quantity = qty.toIntOrNull() ?: 1))
                    showAdd = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel", color = TextHint) } }
        )
    }
}

@Composable
fun AdminSettingsContent(
    uiState: AppUiState,
    onSaveSettings: (AppSettingsState) -> Unit,
    onTestServer: (String) -> Unit
) {
    var state by remember(uiState.settings) { mutableStateOf(uiState.settings) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            NocCard {
                Text("ISP Brand & Billing Policies", color = TextWhite, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = state.ispName, onValueChange = { state = state.copy(ispName = it) }, label = { Text("ISP Name") }, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = state.ispTagline, onValueChange = { state = state.copy(ispTagline = it) }, label = { Text("Tagline") }, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = state.ispPhone, onValueChange = { state = state.copy(ispPhone = it) }, label = { Text("Support Hotline") }, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = state.qrisMerchantName, onValueChange = { state = state.copy(qrisMerchantName = it) }, label = { Text("QRIS Merchant Name") }, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = state.autoIsolateEnabled, onCheckedChange = { state = state.copy(autoIsolateEnabled = it) })
                    Text("Enable Daily Auto-Suspend on Due Date", color = TextMuted)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = state.collectorAutoApprove, onCheckedChange = { state = state.copy(collectorAutoApprove = it) })
                    Text("Auto-Approve Field Collector Settlements", color = TextMuted)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = state.whatsappGatewayEnabled, onCheckedChange = { state = state.copy(whatsappGatewayEnabled = it) })
                    Text("Enable Automated WhatsApp Notifications", color = TextMuted)
                }
            }
        }
        item {
            NocCard(containerColor = CardDarkAlt) {
                Text("Backend Server & Thermal Printer", color = TextWhite, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = state.serverUrl, onValueChange = { state = state.copy(serverUrl = it) }, label = { Text("Server Base URL") }, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = state.bluetoothPrinterName, onValueChange = { state = state.copy(bluetoothPrinterName = it) }, label = { Text("Bluetooth Printer Device") }, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { onTestServer(state.serverUrl) }, modifier = Modifier.weight(1f)) {
                        Text("Ping Server")
                    }
                    Button(onClick = { onSaveSettings(state) }, colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue), modifier = Modifier.weight(1f)) {
                        Text("Save Settings")
                    }
                }
            }
        }
    }
}

@Composable
fun AdminAuditLogsContent(uiState: AppUiState) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(uiState.auditLogs, key = { it.id }) { log ->
            NocCard(containerColor = CardDarkAlt) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(log.action, style = MaterialTheme.typography.labelLarge, color = AccentCyan, fontWeight = FontWeight.Bold)
                    Text(log.createdAt, style = MaterialTheme.typography.labelSmall, color = TextHint)
                }
                Text(log.targetSummary, style = MaterialTheme.typography.bodySmall, color = TextWhite)
                Text("Actor: ${log.actorName} (${log.actorRole})", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            }
        }
    }
}
