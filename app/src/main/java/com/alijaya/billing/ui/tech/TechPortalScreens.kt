package com.alijaya.billing.ui.tech

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.alijaya.billing.data.local.CustomerEntity
import com.alijaya.billing.data.local.OdpEntity
import com.alijaya.billing.data.local.TicketEntity
import com.alijaya.billing.data.model.CustomerStatuses
import com.alijaya.billing.data.model.TicketStatuses
import com.alijaya.billing.ui.AppUiState
import com.alijaya.billing.ui.collector.FiberGisMapCanvas
import com.alijaya.billing.ui.components.CustomerStatusBadge
import com.alijaya.billing.ui.components.EmptyStateCard
import com.alijaya.billing.ui.components.NocCard
import com.alijaya.billing.ui.components.SearchFilterBar
import com.alijaya.billing.ui.components.SectionHeader
import com.alijaya.billing.ui.components.StatTile
import com.alijaya.billing.ui.components.StatusBadge
import com.alijaya.billing.ui.components.TicketStatusBadge
import com.alijaya.billing.ui.components.nocFieldColors
import com.alijaya.billing.ui.customer.InfoLine
import com.alijaya.billing.ui.theme.AccentCyan
import com.alijaya.billing.ui.theme.BgDark
import com.alijaya.billing.ui.theme.BorderSlate
import com.alijaya.billing.ui.theme.CardDark
import com.alijaya.billing.ui.theme.CardDarkAlt
import com.alijaya.billing.ui.theme.DangerRed
import com.alijaya.billing.ui.theme.PrimaryBlue
import com.alijaya.billing.ui.theme.SuccessGreen
import com.alijaya.billing.ui.theme.SurfaceDark
import com.alijaya.billing.ui.theme.TealNetwork
import com.alijaya.billing.ui.theme.TextHint
import com.alijaya.billing.ui.theme.TextMuted
import com.alijaya.billing.ui.theme.TextWhite
import com.alijaya.billing.ui.theme.WarningAmber

@Composable
fun TechTasksTab(
    uiState: AppUiState,
    onTakeTicket: (Int) -> Unit,
    onResolveTicket: (Int, String) -> Unit,
    onCreateCustomer: (CustomerEntity) -> Unit
) {
    val tech = uiState.activeTechnician
    var filter by remember { mutableStateOf("all") }
    var resolveTarget by remember { mutableStateOf<TicketEntity?>(null) }
    var showNewInstallDialog by remember { mutableStateOf(false) }

    val filtered = uiState.tickets.filter { ticket ->
        when (filter) {
            "assigned" -> ticket.assignedTechId == tech?.id && ticket.status != TicketStatuses.RESOLVED
            "open" -> ticket.status == TicketStatuses.OPEN
            "resolved" -> ticket.status == TicketStatuses.RESOLVED || ticket.status == TicketStatuses.CLOSED
            else -> true
        }
    }

    Scaffold(
        containerColor = BgDark,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showNewInstallDialog = true },
                containerColor = TealNetwork,
                contentColor = TextWhite,
                modifier = Modifier.testTag("tech_new_install_fab")
            ) {
                Icon(Icons.Default.PersonAdd, contentDescription = "Register New Field Installation")
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatTile(
                    title = "Open Pool",
                    value = uiState.tickets.count { it.status == TicketStatuses.OPEN }.toString(),
                    accentColor = WarningAmber,
                    icon = Icons.Default.Build,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    title = "In Progress",
                    value = uiState.tickets.count { it.status == TicketStatuses.IN_PROGRESS }.toString(),
                    accentColor = AccentCyan,
                    icon = Icons.Default.Schedule,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    title = "Resolved",
                    value = uiState.tickets.count { it.status == TicketStatuses.RESOLVED }.toString(),
                    accentColor = SuccessGreen,
                    icon = Icons.Default.CheckCircle,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("all" to "All", "open" to "Open Pool", "assigned" to "Mine", "resolved" to "Resolved").forEach { (k, label) ->
                    FilterChip(
                        selected = filter == k,
                        onClick = { filter = k },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryBlue,
                            selectedLabelColor = TextWhite,
                            containerColor = SurfaceDark,
                            labelColor = TextMuted
                        )
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            if (filtered.isEmpty()) {
                EmptyStateCard(Icons.Default.Build, "No SPK Tasks", "No tickets match the selected filter.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filtered, key = { it.id }) { t ->
                        NocCard {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("${t.ticketNo} • ${t.priority.uppercase()}", style = MaterialTheme.typography.labelLarge, color = AccentCyan, fontWeight = FontWeight.Bold)
                                TicketStatusBadge(t.status)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(t.subject, style = MaterialTheme.typography.titleSmall, color = TextWhite, fontWeight = FontWeight.Bold)
                            Text("${t.customerName} (${t.customerPhone})", style = MaterialTheme.typography.labelMedium, color = SuccessGreen)
                            Text(t.customerAddress, style = MaterialTheme.typography.bodySmall, color = TextHint)
                            Spacer(Modifier.height(4.dp))
                            Text(t.message, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            if (t.assignedTechName.isNotBlank()) {
                                Text("Tech: ${t.assignedTechName}", style = MaterialTheme.typography.labelSmall, color = AccentCyan)
                            }
                            if (t.technicianNotes.isNotBlank()) {
                                Text("Resolution: ${t.technicianNotes}", style = MaterialTheme.typography.labelSmall, color = SuccessGreen)
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                if (t.status == TicketStatuses.OPEN) {
                                    Button(
                                        onClick = { onTakeTicket(t.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Claim Task") }
                                }
                                if (t.status != TicketStatuses.RESOLVED && t.status != TicketStatuses.CLOSED) {
                                    Button(
                                        onClick = { resolveTarget = t },
                                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Mark Resolved", color = Color.Black, fontWeight = FontWeight.Bold) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    resolveTarget?.let { ticket ->
        var notes by remember { mutableStateOf(ticket.technicianNotes.ifBlank { "Optical signal checked, connection normal." }) }
        AlertDialog(
            onDismissRequest = { resolveTarget = null },
            containerColor = CardDark,
            title = { Text("Resolve ${ticket.ticketNo}", color = TextWhite, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Technician Resolution Notes") },
                    minLines = 3,
                    colors = nocFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResolveTicket(ticket.id, notes)
                        resolveTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                ) { Text("Complete Task", color = Color.Black, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { resolveTarget = null }) { Text("Cancel", color = TextHint) }
            }
        )
    }

    if (showNewInstallDialog) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var address by remember { mutableStateOf("") }
        var area by remember { mutableStateOf("Batam Center") }
        val firstPkgId = uiState.packages.firstOrNull()?.id ?: 1
        AlertDialog(
            onDismissRequest = { showNewInstallDialog = false },
            containerColor = CardDark,
            title = { Text("New Field Installation", color = TextWhite, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Customer Full Name") }, singleLine = true, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, singleLine = true, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Installation Address") }, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = area, onValueChange = { area = it }, label = { Text("Service Zone / Area") }, singleLine = true, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateCustomer(
                            CustomerEntity(
                                noPelanggan = "",
                                name = name,
                                phone = phone,
                                address = address,
                                packageId = firstPkgId,
                                areaName = area
                            )
                        )
                        showNewInstallDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                ) { Text("Register Customer", color = Color.Black, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showNewInstallDialog = false }) { Text("Cancel", color = TextHint) }
            }
        )
    }
}

@Composable
fun TechMikrotikTab(
    uiState: AppUiState,
    onToggleStatus: (Int, String) -> Unit,
    onRebootOnt: (Int) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val customers = uiState.customers.filter {
        query.isBlank() || it.name.contains(query, ignoreCase = true) || it.pppoeUsername.contains(query, ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SectionHeader("MikroTik Routers (${uiState.routers.size})") }
        items(uiState.routers, key = { it.id }) { router ->
            NocCard(containerColor = CardDarkAlt) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(router.name, color = TextWhite, fontWeight = FontWeight.Bold)
                        Text("${router.host}:${router.port} • CPU ${router.cpuLoadPercent}%", style = MaterialTheme.typography.labelSmall, color = AccentCyan)
                    }
                    StatusBadge(
                        label = router.connectionStatus.uppercase(),
                        color = if (router.connectionStatus == "online") SuccessGreen else WarningAmber
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "PPPoE Active: ${router.activePppoeCount}  |  Hotspot Active: ${router.activeHotspotCount}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            SectionHeader("Subscriber PPPoE & ONT Control")
            SearchFilterBar(query, { query = it }, "Filter PPPoE username or customer...")
        }

        items(customers, key = { it.id }) { cust ->
            NocCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(cust.name, color = TextWhite, fontWeight = FontWeight.Bold)
                        Text("PPPoE: ${cust.pppoeUsername} • IP ${cust.ontIp}", style = MaterialTheme.typography.labelSmall, color = AccentCyan)
                        Text("RX: ${cust.ontRxPower} • Uptime: ${cust.ontUptime}", style = MaterialTheme.typography.bodySmall, color = TextHint)
                    }
                    CustomerStatusBadge(cust.status)
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    val isSuspended = cust.status == CustomerStatuses.SUSPENDED
                    Button(
                        onClick = {
                            onToggleStatus(cust.id, if (isSuspended) CustomerStatuses.ACTIVE else CustomerStatuses.SUSPENDED)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = if (isSuspended) SuccessGreen else DangerRed),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            if (isSuspended) "Unsuspend" else "Suspend",
                            color = if (isSuspended) Color.Black else TextWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(onClick = { onRebootOnt(cust.id) }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reboot ONT")
                    }
                }
            }
        }
    }
}

@Composable
fun TechFiberTab(
    uiState: AppUiState,
    onSaveOdp: (OdpEntity) -> Unit
) {
    var mode by remember { mutableStateOf("olt") }
    var showAddOdp by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("olt" to "OLT PON", "odp" to "ODP & Map", "ont" to "TR-069 ONT").forEach { (k, label) ->
                FilterChip(
                    selected = mode == k,
                    onClick = { mode = k },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryBlue,
                        selectedLabelColor = TextWhite,
                        containerColor = SurfaceDark,
                        labelColor = TextMuted
                    )
                )
            }
        }
        Spacer(Modifier.height(10.dp))

        when (mode) {
            "olt" -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(uiState.olts, key = { it.id }) { olt ->
                        NocCard {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Dns, contentDescription = null, tint = AccentCyan)
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(olt.name, color = TextWhite, fontWeight = FontWeight.Bold)
                                        Text("${olt.brand} ${olt.model} • ${olt.host}", style = MaterialTheme.typography.labelSmall, color = TextHint)
                                    }
                                }
                                StatusBadge("${olt.onlineOnus}/${olt.totalOnus} ONUs", SuccessGreen)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text("SNMP Community: ${olt.snmpCommunity} • PON Ports: ${olt.totalPorts}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                    }
                }
            }
            "odp" -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        SectionHeader("GIS Fiber Map", "Add ODP") { showAddOdp = true }
                        FiberGisMapCanvas(uiState = uiState, modifier = Modifier.fillMaxWidth().height(210.dp))
                    }
                    items(uiState.odps, key = { it.id }) { odp ->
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
            }
            else -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(uiState.customers, key = { it.id }) { c ->
                        NocCard {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Router, contentDescription = null, tint = AccentCyan)
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text("${c.name} (${c.ontModel})", color = TextWhite, fontWeight = FontWeight.Bold)
                                        Text("SSID: ${c.wifiSsid} • RX ${c.ontRxPower}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                    }
                                }
                                StatusBadge(if (c.ontOnline) "Online" else "LOS/Off", if (c.ontOnline) SuccessGreen else DangerRed)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddOdp) {
        var name by remember { mutableStateOf("") }
        var area by remember { mutableStateOf("Batam Center") }
        var address by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddOdp = false },
            containerColor = CardDark,
            title = { Text("Add Distribution ODP", color = TextWhite, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("ODP Code (e.g. ODP-BC-03)") }, singleLine = true, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = area, onValueChange = { area = it }, label = { Text("Area Name") }, singleLine = true, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Pole Location") }, singleLine = true, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveOdp(OdpEntity(name = name, areaName = area, latitude = 1.135, longitude = 104.055, address = address))
                    showAddOdp = false
                }) { Text("Save ODP") }
            },
            dismissButton = {
                TextButton(onClick = { showAddOdp = false }) { Text("Cancel", color = TextHint) }
            }
        )
    }
}

@Composable
fun TechProfileTab(
    uiState: AppUiState,
    onCheckIn: () -> Unit,
    onOpenSettings: () -> Unit,
    onLogout: () -> Unit
) {
    val tech = uiState.activeTechnician
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (tech != null) {
            item {
                NocCard {
                    Text(tech.name, style = MaterialTheme.typography.titleLarge, color = TextWhite, fontWeight = FontWeight.Bold)
                    Text("Field Technician • ${tech.areaName}", style = MaterialTheme.typography.labelLarge, color = TealNetwork)
                    HorizontalDivider(color = BorderSlate, modifier = Modifier.padding(vertical = 10.dp))
                    InfoLine("Username", tech.username)
                    InfoLine("Phone", tech.phone)
                    InfoLine("Last Attendance", tech.lastAttendance)
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = onCheckIn,
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                        modifier = Modifier.fillMaxWidth().testTag("tech_checkin_button")
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Check-In Field Attendance", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item {
            OutlinedButton(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth()) {
                Text("Server & Bluetooth Printer Setup")
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onLogout,
                colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Sign Out", color = TextWhite, fontWeight = FontWeight.Bold) }
        }
    }
}
