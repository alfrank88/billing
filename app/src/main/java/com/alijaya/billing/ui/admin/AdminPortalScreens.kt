package com.alijaya.billing.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Approval
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.alijaya.billing.data.local.CustomerEntity
import com.alijaya.billing.data.local.InvoiceEntity
import com.alijaya.billing.data.model.ApprovalStatuses
import com.alijaya.billing.data.model.CustomerStatuses
import com.alijaya.billing.data.model.InvoiceStatuses
import com.alijaya.billing.data.model.TicketStatuses
import com.alijaya.billing.domain.BillingEngine
import com.alijaya.billing.ui.AppUiState
import com.alijaya.billing.ui.components.CustomerStatusBadge
import com.alijaya.billing.ui.components.EmptyStateCard
import com.alijaya.billing.ui.components.InvoiceStatusBadge
import com.alijaya.billing.ui.components.NocCard
import com.alijaya.billing.ui.components.SearchFilterBar
import com.alijaya.billing.ui.components.SectionHeader
import com.alijaya.billing.ui.components.StatTile
import com.alijaya.billing.ui.components.nocFieldColors
import com.alijaya.billing.ui.theme.AccentCyan
import com.alijaya.billing.ui.theme.BgDark
import com.alijaya.billing.ui.theme.BorderSlate
import com.alijaya.billing.ui.theme.CardDark
import com.alijaya.billing.ui.theme.CardDarkAlt
import com.alijaya.billing.ui.theme.DangerRed
import com.alijaya.billing.ui.theme.PrimaryBlue
import com.alijaya.billing.ui.theme.PurpleTeam
import com.alijaya.billing.ui.theme.SuccessGreen
import com.alijaya.billing.ui.theme.SurfaceDark
import com.alijaya.billing.ui.theme.TealNetwork
import com.alijaya.billing.ui.theme.TextHint
import com.alijaya.billing.ui.theme.TextMuted
import com.alijaya.billing.ui.theme.TextWhite
import com.alijaya.billing.ui.theme.WarningAmber

enum class AdminModule(val title: String) {
    PACKAGES("Internet Plans"),
    VOUCHERS("Hotspot Vouchers"),
    APPROVALS("Collector Approvals"),
    TICKETS("Support Tickets"),
    FINANCE("Cash-In & Expenses"),
    NETWORK("Routers, OLT & GIS Map"),
    TEAM("Agents, Collectors & Techs"),
    INVENTORY("Warehouse Inventory"),
    SETTINGS("ISP & Gateway Settings"),
    AUDIT("Audit Trail Logs")
}

@Composable
fun AdminHomeTab(
    uiState: AppUiState,
    onOpenCustomers: () -> Unit,
    onOpenBilling: () -> Unit,
    onOpenModule: (AdminModule) -> Unit
) {
    val paidTotal = uiState.invoices.filter { it.status == InvoiceStatuses.PAID }.sumOf { it.amount }
    val pendingTotal = uiState.invoices.filter { it.status == InvoiceStatuses.PENDING }.sumOf { it.amount }
    val activeCust = uiState.customers.count { it.status == CustomerStatuses.ACTIVE }
    val suspendedCust = uiState.customers.count { it.status == CustomerStatuses.SUSPENDED }
    val deferredCust = uiState.customers.count { it.status == CustomerStatuses.DEFERRED }
    val onlineOnts = uiState.customers.count { it.ontOnline }
    val pendingApprovals = uiState.collectorPayments.count { it.status == ApprovalStatuses.PENDING }
    val openTickets = uiState.tickets.count { it.status == TicketStatuses.OPEN || it.status == TicketStatuses.IN_PROGRESS }
    val lowStockCount = uiState.inventory.count { it.quantity <= it.minimumQty }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Executive NOC Summary")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatTile(
                    title = "Collected Revenue",
                    value = BillingEngine.formatRupiahShort(paidTotal),
                    accentColor = SuccessGreen,
                    icon = Icons.Default.AttachMoney,
                    subtitle = "${uiState.invoices.count { it.status == InvoiceStatuses.PAID }} paid invoices",
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    title = "Pending Receivables",
                    value = BillingEngine.formatRupiahShort(pendingTotal),
                    accentColor = WarningAmber,
                    icon = Icons.Default.ReceiptLong,
                    subtitle = "${uiState.invoices.count { it.status == InvoiceStatuses.PENDING }} unpaid",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatTile(
                    title = "Subscribers",
                    value = "${uiState.customers.size}",
                    accentColor = AccentCyan,
                    icon = Icons.Default.People,
                    subtitle = "$activeCust Active • $suspendedCust Isol • $deferredCust Def",
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    title = "ONT Online",
                    value = "$onlineOnts / ${uiState.customers.size}",
                    accentColor = TealNetwork,
                    icon = Icons.Default.Wifi,
                    subtitle = "${uiState.routers.size} MikroTik Routers",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (pendingApprovals > 0 || lowStockCount > 0 || openTickets > 0) {
            item {
                NocCard(containerColor = CardDarkAlt, borderColor = WarningAmber.copy(alpha = 0.55f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = WarningAmber)
                        Spacer(Modifier.width(8.dp))
                        Text("Action Center Alerts", color = TextWhite, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    if (pendingApprovals > 0) {
                        AlertShortcutRow("$pendingApprovals Collector cash remittance(s) awaiting approval") {
                            onOpenModule(AdminModule.APPROVALS)
                        }
                    }
                    if (openTickets > 0) {
                        AlertShortcutRow("$openTickets Active support ticket(s) open") {
                            onOpenModule(AdminModule.TICKETS)
                        }
                    }
                    if (lowStockCount > 0) {
                        AlertShortcutRow("$lowStockCount Warehouse item(s) below minimum stock") {
                            onOpenModule(AdminModule.INVENTORY)
                        }
                    }
                }
            }
        }

        item {
            SectionHeader("Quick Operations")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = onOpenCustomers,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    modifier = Modifier.weight(1f)
                ) { Text("Customers") }
                Button(
                    onClick = onOpenBilling,
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                    modifier = Modifier.weight(1f)
                ) { Text("Billing Run", color = Color.Black, fontWeight = FontWeight.Bold) }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { onOpenModule(AdminModule.VOUCHERS) }, modifier = Modifier.weight(1f)) {
                    Text("Vouchers")
                }
                OutlinedButton(onClick = { onOpenModule(AdminModule.NETWORK) }, modifier = Modifier.weight(1f)) {
                    Text("Network Map")
                }
                OutlinedButton(onClick = { onOpenModule(AdminModule.FINANCE) }, modifier = Modifier.weight(1f)) {
                    Text("Finance")
                }
            }
        }
    }
}

@Composable
private fun AlertShortcutRow(text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("• $text", style = MaterialTheme.typography.bodySmall, color = TextMuted, modifier = Modifier.weight(1f))
        Text("Open >", style = MaterialTheme.typography.labelSmall, color = AccentCyan, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun AdminCustomersTab(
    uiState: AppUiState,
    onSaveCustomer: (CustomerEntity) -> Unit,
    onDeleteCustomer: (CustomerEntity) -> Unit,
    onUpdateStatus: (Int, String) -> Unit,
    onResetPromo: (Int) -> Unit,
    onTopUpCustomer: (Int, Long) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("all") }
    var editCustomer by remember { mutableStateOf<CustomerEntity?>(null) }
    var showCreate by remember { mutableStateOf(false) }

    val filtered = uiState.customers.filter { c ->
        val matchesQuery = query.isBlank() ||
            c.name.contains(query, ignoreCase = true) ||
            c.noPelanggan.contains(query, ignoreCase = true) ||
            c.phone.contains(query) ||
            c.pppoeUsername.contains(query, ignoreCase = true)
        val matchesFilter = filter == "all" || c.status == filter
        matchesQuery && matchesFilter
    }

    Scaffold(
        containerColor = BgDark,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreate = true },
                containerColor = PrimaryBlue,
                contentColor = TextWhite,
                modifier = Modifier.testTag("admin_add_customer_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Customer")
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp)) {
            SearchFilterBar(query, { query = it }, "Search name, ID, phone, PPPoE...")
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    "all" to "All",
                    CustomerStatuses.ACTIVE to "Active",
                    CustomerStatuses.SUSPENDED to "Suspended",
                    CustomerStatuses.DEFERRED to "Deferred"
                ).forEach { (k, label) ->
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
                EmptyStateCard(Icons.Default.People, "No Customers Found", "Tap + to add a new subscriber.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filtered, key = { it.id }) { cust ->
                        val pkg = uiState.packageFor(cust.packageId)
                        NocCard {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(cust.name, style = MaterialTheme.typography.titleSmall, color = TextWhite, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${cust.noPelanggan} • ${pkg?.name ?: "Plan"} • ${cust.areaName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AccentCyan
                                    )
                                    Text(
                                        "PPPoE: ${cust.pppoeUsername} • Wallet: ${BillingEngine.formatRupiah(cust.balance)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextHint
                                    )
                                }
                                CustomerStatusBadge(cust.status)
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                val isSuspended = cust.status == CustomerStatuses.SUSPENDED
                                OutlinedButton(
                                    onClick = {
                                        onUpdateStatus(cust.id, if (isSuspended) CustomerStatuses.ACTIVE else CustomerStatuses.SUSPENDED)
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(if (isSuspended) "Activate" else "Suspend", color = if (isSuspended) SuccessGreen else DangerRed)
                                }
                                OutlinedButton(
                                    onClick = { onUpdateStatus(cust.id, CustomerStatuses.DEFERRED) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Defer", color = WarningAmber)
                                }
                                IconButton(onClick = { editCustomer = cust }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit Customer", tint = AccentCyan)
                                }
                                IconButton(onClick = { onDeleteCustomer(cust) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete Customer", tint = DangerRed)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                TextButton(onClick = { onTopUpCustomer(cust.id, 50000L) }) {
                                    Text("+50k Wallet", color = SuccessGreen)
                                }
                                TextButton(onClick = { onResetPromo(cust.id) }) {
                                    Text("Reset Promo (${cust.promoCyclesUsed})", color = TextMuted)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreate || editCustomer != null) {
        CustomerEditDialog(
            initial = editCustomer,
            uiState = uiState,
            onSave = {
                onSaveCustomer(it)
                showCreate = false
                editCustomer = null
            },
            onDismiss = {
                showCreate = false
                editCustomer = null
            }
        )
    }
}

@Composable
private fun CustomerEditDialog(
    initial: CustomerEntity?,
    uiState: AppUiState,
    onSave: (CustomerEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    var address by remember { mutableStateOf(initial?.address ?: "") }
    var area by remember { mutableStateOf(initial?.areaName ?: "Batam Center") }
    var pppoe by remember { mutableStateOf(initial?.pppoeUsername ?: "") }
    var selectedPkgId by remember { mutableIntStateOf(initial?.packageId ?: (uiState.packages.firstOrNull()?.id ?: 1)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,
        title = { Text(if (initial == null) "New Subscriber" else "Edit Subscriber", color = TextWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, singleLine = true, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address") }, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = area, onValueChange = { area = it }, label = { Text("Area / Zone") }, singleLine = true, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = pppoe, onValueChange = { pppoe = it }, label = { Text("PPPoE Username") }, singleLine = true, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                Text("Select Internet Plan:", style = MaterialTheme.typography.labelMedium, color = AccentCyan)
                uiState.packages.filter { !it.isHotspot }.forEach { pkg ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedPkgId = pkg.id }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(pkg.name, color = if (selectedPkgId == pkg.id) AccentCyan else TextMuted, fontWeight = if (selectedPkgId == pkg.id) FontWeight.Bold else FontWeight.Normal)
                        Text(BillingEngine.formatRupiah(pkg.price), color = TextWhite)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val base = initial ?: CustomerEntity(
                        noPelanggan = "",
                        name = name,
                        phone = phone,
                        packageId = selectedPkgId
                    )
                    onSave(base.copy(name = name, phone = phone, address = address, areaName = area, pppoeUsername = pppoe, packageId = selectedPkgId))
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextHint) } }
    )
}

@Composable
fun AdminBillingTab(
    uiState: AppUiState,
    onGenerateBulk: (Int, Int) -> Unit,
    onPayCash: (Int) -> Unit,
    onPayQris: (InvoiceEntity) -> Unit,
    onUnpay: (Int) -> Unit,
    onViewReceipt: (String) -> Unit
) {
    val (curMonth, curYear) = remember { BillingEngine.currentMonthYear() }
    var targetMonth by remember { mutableIntStateOf(curMonth) }
    var targetYear by remember { mutableIntStateOf(curYear) }
    var filter by remember { mutableStateOf("pending") }
    var query by remember { mutableStateOf("") }

    val filtered = uiState.invoices.filter { inv ->
        val cust = uiState.customerFor(inv.customerId)
        val matchesStatus = filter == "all" || inv.status == filter
        val matchesQuery = query.isBlank() ||
            inv.invoiceNo.contains(query, ignoreCase = true) ||
            (cust?.name?.contains(query, ignoreCase = true) == true)
        matchesStatus && matchesQuery
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        NocCard(containerColor = CardDarkAlt, borderColor = PrimaryBlue.copy(alpha = 0.5f)) {
            Text("Monthly Bulk Billing Engine", style = MaterialTheme.typography.titleSmall, color = TextWhite, fontWeight = FontWeight.Bold)
            Text(
                "Applies Intro Promo cycles, First-Invoice Proration, VAT/USO taxes, and restores deferred accounts.",
                style = MaterialTheme.typography.labelSmall,
                color = TextHint
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    if (targetMonth == 1) { targetMonth = 12; targetYear-- } else targetMonth--
                }) { Text("<") }
                Text(
                    BillingEngine.monthLabel(targetMonth, targetYear),
                    style = MaterialTheme.typography.titleMedium,
                    color = AccentCyan,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(onClick = {
                    if (targetMonth == 12) { targetMonth = 1; targetYear++ } else targetMonth++
                }) { Text(">") }
                Button(
                    onClick = { onGenerateBulk(targetMonth, targetYear) },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    modifier = Modifier.testTag("generate_bulk_invoices_button")
                ) { Text("Generate") }
            }
        }

        Spacer(Modifier.height(10.dp))
        SearchFilterBar(query, { query = it }, "Filter invoice number or customer...")
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("pending" to "Unpaid", "paid" to "Paid History", "all" to "All").forEach { (k, label) ->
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
            EmptyStateCard(Icons.Default.ReceiptLong, "No Invoices", "No invoices match this view.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered, key = { it.id }) { inv ->
                    val cust = uiState.customerFor(inv.customerId)
                    NocCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(cust?.name ?: "Customer #${inv.customerId}", color = TextWhite, fontWeight = FontWeight.Bold)
                                Text("${inv.invoiceNo} • ${BillingEngine.monthLabel(inv.periodMonth, inv.periodYear)}", style = MaterialTheme.typography.labelSmall, color = AccentCyan)
                                if (inv.notes.isNotBlank()) {
                                    Text(inv.notes, style = MaterialTheme.typography.labelSmall, color = TextHint)
                                }
                            }
                            InvoiceStatusBadge(inv.status)
                        }
                        HorizontalDivider(color = BorderSlate, modifier = Modifier.padding(vertical = 8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(BillingEngine.formatRupiah(inv.amount), style = MaterialTheme.typography.titleMedium, color = TextWhite, fontWeight = FontWeight.Bold)
                            if (inv.status == InvoiceStatuses.PENDING) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(onClick = { onPayQris(inv) }) { Text("QRIS") }
                                    Button(
                                        onClick = { onPayCash(inv.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                                    ) { Text("Pay Cash", color = Color.Black, fontWeight = FontWeight.Bold) }
                                }
                            } else {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(onClick = {
                                        onViewReceipt("=== CASHIER RECEIPT ===\nInvoice : ${inv.invoiceNo}\nCustomer: ${cust?.name ?: "-"}\nAmount  : ${BillingEngine.formatRupiah(inv.amount)}\nPaid At : ${inv.paidAt ?: "-"}\nBy      : ${inv.paidByName ?: "Cashier"}")
                                    }) { Text("Receipt") }
                                    TextButton(onClick = { onUnpay(inv.id) }) { Text("Revert", color = DangerRed) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminMenuHubTab(
    uiState: AppUiState,
    onOpenModule: (AdminModule) -> Unit,
    onLogout: () -> Unit
) {
    val menuItems = listOf(
        Triple(AdminModule.PACKAGES, "Plans, Promo, VAT/USO & Night Boost", Icons.Default.Wifi to AccentCyan),
        Triple(AdminModule.VOUCHERS, "Batch Generator & Hotspot Stock", Icons.Default.ConfirmationNumber to SuccessGreen),
        Triple(AdminModule.APPROVALS, "${uiState.collectorPayments.count { it.status == ApprovalStatuses.PENDING }} pending cash remittances", Icons.Default.Approval to WarningAmber),
        Triple(AdminModule.TICKETS, "${uiState.tickets.count { it.status != TicketStatuses.RESOLVED }} active support tickets", Icons.Default.SupportAgent to AccentCyan),
        Triple(AdminModule.FINANCE, "Cash-In, Expenses & Net Balance", Icons.Default.AccountBalance to SuccessGreen),
        Triple(AdminModule.NETWORK, "MikroTik, OLT, ODP & Fiber GIS Map", Icons.Default.Router to TealNetwork),
        Triple(AdminModule.TEAM, "Agents, Collectors & Technicians", Icons.Default.Group to PurpleTeam),
        Triple(AdminModule.INVENTORY, "ONTs, Fiber Dropcore & Warehouse", Icons.Default.Inventory2 to WarningAmber),
        Triple(AdminModule.SETTINGS, "ISP Profile, WhatsApp, Printer & URL", Icons.Default.Settings to PrimaryBlue),
        Triple(AdminModule.AUDIT, "Recent System Audit Logs", Icons.Default.History to TextMuted)
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SectionHeader("ISP Management Modules") }
        items(menuItems) { (module, desc, iconPair) ->
            val (icon, tint) = iconPair
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onOpenModule(module) }
                    .testTag("admin_module_${module.name.lowercase()}"),
                color = CardDark,
                border = BorderStroke(1.dp, BorderSlate),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(module.title, style = MaterialTheme.typography.titleSmall, color = TextWhite, fontWeight = FontWeight.Bold)
                        Text(desc, style = MaterialTheme.typography.bodySmall, color = TextHint)
                    }
                    Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = TextHint, modifier = Modifier.size(18.dp))
                }
            }
        }
        item {
            Spacer(Modifier.height(6.dp))
            Button(
                onClick = onLogout,
                colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Sign Out", color = TextWhite, fontWeight = FontWeight.Bold)
            }
        }
    }
}
