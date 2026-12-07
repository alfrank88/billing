package com.alijaya.billing.ui.customer

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Speed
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import com.alijaya.billing.data.local.InvoiceEntity
import com.alijaya.billing.data.local.PpobProductEntity
import com.alijaya.billing.data.model.CustomerStatuses
import com.alijaya.billing.data.model.InvoiceStatuses
import com.alijaya.billing.domain.BillingEngine
import com.alijaya.billing.ui.AppUiState
import com.alijaya.billing.ui.components.CustomerStatusBadge
import com.alijaya.billing.ui.components.EmptyStateCard
import com.alijaya.billing.ui.components.InvoiceStatusBadge
import com.alijaya.billing.ui.components.NocCard
import com.alijaya.billing.ui.components.SectionHeader
import com.alijaya.billing.ui.components.StatTile
import com.alijaya.billing.ui.components.TicketStatusBadge
import com.alijaya.billing.ui.components.nocFieldColors
import com.alijaya.billing.ui.theme.AccentCyan
import com.alijaya.billing.ui.theme.BgDark
import com.alijaya.billing.ui.theme.BorderSlate
import com.alijaya.billing.ui.theme.CardDark
import com.alijaya.billing.ui.theme.CardDarkAlt
import com.alijaya.billing.ui.theme.DangerBannerBg
import com.alijaya.billing.ui.theme.DangerRed
import com.alijaya.billing.ui.theme.PrimaryBlue
import com.alijaya.billing.ui.theme.SuccessGreen
import com.alijaya.billing.ui.theme.SurfaceDark
import com.alijaya.billing.ui.theme.TextHint
import com.alijaya.billing.ui.theme.TextMuted
import com.alijaya.billing.ui.theme.TextWhite
import com.alijaya.billing.ui.theme.WarningAmber

@Composable
fun CustomerHomeTab(
    uiState: AppUiState,
    onPayInvoiceQris: (InvoiceEntity) -> Unit,
    onOpenInvoicesTab: () -> Unit,
    onOpenPpobTab: () -> Unit,
    onOpenTicketsTab: () -> Unit,
    onUpdateWifi: (String, String) -> Unit,
    onRebootOnt: (Int) -> Unit,
    onLatencyCheck: (String) -> Unit
) {
    val customer = uiState.activeCustomer
    if (customer == null) {
        EmptyStateCard(Icons.Default.Wifi, "No Customer Profile", "Select or create a customer record.")
        return
    }
    val pkg = uiState.packageFor(customer.packageId)
    val myInvoices = uiState.invoices.filter { it.customerId == customer.id }
    val pendingInvoices = myInvoices.filter { it.status == InvoiceStatuses.PENDING }
    val totalDue = pendingInvoices.sumOf { it.amount }

    var showWifiDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (customer.status == CustomerStatuses.SUSPENDED) {
            item {
                NocCard(containerColor = DangerBannerBg, borderColor = DangerRed) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = WarningAmber)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Connection Suspended (Isolated)", color = TextWhite, fontWeight = FontWeight.Bold)
                            Text(
                                "Pay your pending invoice via QRIS to automatically restore internet access.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            }
        }

        // Main Subscription Card
        item {
            NocCard(borderColor = PrimaryBlue.copy(alpha = 0.6f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(customer.name, style = MaterialTheme.typography.titleLarge, color = TextWhite, fontWeight = FontWeight.Bold)
                        Text(
                            "${customer.noPelanggan} • ${customer.areaName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextHint
                        )
                    }
                    CustomerStatusBadge(customer.status)
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    StatTile(
                        title = "Internet Plan",
                        value = pkg?.speedLabel ?: "20 Mbps",
                        accentColor = AccentCyan,
                        icon = Icons.Default.Speed,
                        subtitle = pkg?.name ?: "Fiber Plan",
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        title = "Wallet Balance",
                        value = BillingEngine.formatRupiah(customer.balance),
                        accentColor = SuccessGreen,
                        icon = Icons.Default.AccountBalanceWallet,
                        subtitle = "PPOB & Top-Up",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Pending Invoice Summary
        item {
            NocCard(
                containerColor = CardDarkAlt,
                borderColor = if (pendingInvoices.isNotEmpty()) WarningAmber.copy(alpha = 0.5f) else SuccessGreen.copy(alpha = 0.4f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (pendingInvoices.isEmpty()) "All Bills Paid" else "${pendingInvoices.size} Unpaid Invoice(s)",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (pendingInvoices.isEmpty()) "Your fiber connection is in good standing."
                            else "Total Due: ${BillingEngine.formatRupiah(totalDue)} (Due ${pendingInvoices.first().dueDate})",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (pendingInvoices.isEmpty()) SuccessGreen else WarningAmber
                        )
                    }
                    if (pendingInvoices.isNotEmpty()) {
                        Button(
                            onClick = { onPayInvoiceQris(pendingInvoices.first()) },
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                            modifier = Modifier.testTag("customer_quick_pay_button")
                        ) {
                            Text("Pay QRIS", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // TR-069 ONT Device Control
        item {
            NocCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Router, contentDescription = null, tint = AccentCyan)
                        Spacer(Modifier.width(8.dp))
                        Text("Home ONT / Wi-Fi (TR-069)", style = MaterialTheme.typography.titleMedium, color = TextWhite, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        if (customer.ontOnline) "ONLINE" else "OFFLINE",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (customer.ontOnline) SuccessGreen else DangerRed,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(10.dp))
                InfoLine("Modem Model", customer.ontModel)
                InfoLine("Wi-Fi SSID", customer.wifiSsid)
                InfoLine("Optical RX Power", customer.ontRxPower)
                InfoLine("WAN IP / Uptime", "${customer.ontIp} (${customer.ontUptime})")
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { showWifiDialog = true },
                        modifier = Modifier.weight(1f).testTag("edit_wifi_button")
                    ) {
                        Icon(Icons.Default.Wifi, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Wi-Fi SSID")
                    }
                    OutlinedButton(
                        onClick = { onRebootOnt(customer.id) },
                        modifier = Modifier.weight(1f).testTag("reboot_ont_button")
                    ) {
                        Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Reboot")
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        onLatencyCheck("Latency check: Gateway 10.20.1.1 = 4.2ms | DNS 1.1.1.1 = 11.8ms (${pkg?.speedLabel ?: "20 Mbps"})")
                    },
                    modifier = Modifier.fillMaxWidth().testTag("latency_check_button")
                ) {
                    Icon(Icons.Default.NetworkCheck, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Run Connection Latency Check")
                }
            }
        }

        // Quick Actions
        item {
            SectionHeader("Quick Services")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = onOpenInvoicesTab,
                    colors = ButtonDefaults.buttonColors(containerColor = CardDarkAlt),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = AccentCyan, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Invoices", color = TextWhite)
                }
                Button(
                    onClick = onOpenPpobTab,
                    colors = ButtonDefaults.buttonColors(containerColor = CardDarkAlt),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Bolt, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("PPOB", color = TextWhite)
                }
                Button(
                    onClick = onOpenTicketsTab,
                    colors = ButtonDefaults.buttonColors(containerColor = CardDarkAlt),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.SupportAgent, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Support", color = TextWhite)
                }
            }
        }
    }

    if (showWifiDialog) {
        var ssid by remember { mutableStateOf(customer.wifiSsid) }
        var pass by remember { mutableStateOf(customer.wifiPassword) }
        AlertDialog(
            onDismissRequest = { showWifiDialog = false },
            containerColor = CardDark,
            title = { Text("Update Wi-Fi Settings", color = TextWhite, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = ssid,
                        onValueChange = { ssid = it },
                        label = { Text("Wi-Fi Name (SSID)") },
                        singleLine = true,
                        colors = nocFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = pass,
                        onValueChange = { pass = it },
                        label = { Text("New Wi-Fi Password (min 8 chars)") },
                        singleLine = true,
                        colors = nocFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateWifi(ssid, pass)
                        showWifiDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) { Text("Apply to ONT") }
            },
            dismissButton = {
                TextButton(onClick = { showWifiDialog = false }) { Text("Cancel", color = TextHint) }
            }
        )
    }
}

@Composable
fun CustomerInvoicesTab(
    uiState: AppUiState,
    onPayQris: (InvoiceEntity) -> Unit,
    onViewReceipt: (String) -> Unit
) {
    val customer = uiState.activeCustomer ?: return
    var filter by remember { mutableStateOf("all") }
    val allInvoices = uiState.invoices.filter { it.customerId == customer.id }
    val filtered = when (filter) {
        "pending" -> allInvoices.filter { it.status == InvoiceStatuses.PENDING }
        "paid" -> allInvoices.filter { it.status == InvoiceStatuses.PAID }
        else -> allInvoices
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("all" to "All", "pending" to "Unpaid", "paid" to "Paid").forEach { (key, label) ->
                FilterChip(
                    selected = filter == key,
                    onClick = { filter = key },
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
        if (filtered.isEmpty()) {
            EmptyStateCard(Icons.Default.ReceiptLong, "No Invoices", "No invoices match this filter.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered, key = { it.id }) { inv ->
                    NocCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(inv.invoiceNo, style = MaterialTheme.typography.titleSmall, color = TextWhite, fontWeight = FontWeight.Bold)
                                Text(
                                    "Period: ${BillingEngine.monthLabel(inv.periodMonth, inv.periodYear)} • Due: ${inv.dueDate}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextHint
                                )
                            }
                            InvoiceStatusBadge(inv.status)
                        }
                        if (inv.notes.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(inv.notes, style = MaterialTheme.typography.labelSmall, color = AccentCyan)
                        }
                        HorizontalDivider(color = BorderSlate, modifier = Modifier.padding(vertical = 8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                BillingEngine.formatRupiah(inv.amount),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextWhite,
                                fontWeight = FontWeight.Bold
                            )
                            if (inv.status == InvoiceStatuses.PENDING) {
                                Button(
                                    onClick = { onPayQris(inv) },
                                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                                ) {
                                    Text("Pay QRIS", color = Color.Black, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                OutlinedButton(onClick = {
                                    onViewReceipt(
                                        "=== PAYMENT RECEIPT ===\nInvoice : ${inv.invoiceNo}\nCustomer: ${customer.name}\nAmount  : ${BillingEngine.formatRupiah(inv.amount)}\nPaid At : ${inv.paidAt ?: "-"}\nMethod  : ${inv.paymentMethod ?: "QRIS"}"
                                    )
                                }) {
                                    Text("Receipt")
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
fun CustomerPpobTab(
    uiState: AppUiState,
    onTopUpBalance: (Int, Long) -> Unit,
    onBuyPpob: (PpobProductEntity, String) -> Unit
) {
    val customer = uiState.activeCustomer ?: return
    var category by remember { mutableStateOf("All") }
    var targetNumber by remember { mutableStateOf(customer.phone) }
    var showTopUpDialog by remember { mutableStateOf(false) }

    val categories = listOf("All", "Mobile Credit", "Data Plan", "Electricity Token")
    val products = uiState.ppobProducts.filter { category == "All" || it.category == category }
    val myTx = uiState.agentTransactions.filter { it.actorRole == "customer" && it.actorId == customer.id }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NocCard(borderColor = SuccessGreen.copy(alpha = 0.5f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Customer Wallet", style = MaterialTheme.typography.labelMedium, color = TextHint)
                        Text(
                            BillingEngine.formatRupiah(customer.balance),
                            style = MaterialTheme.typography.headlineSmall,
                            color = SuccessGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Button(
                        onClick = { showTopUpDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        modifier = Modifier.testTag("customer_topup_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Top Up")
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = targetNumber,
                onValueChange = { targetNumber = it },
                label = { Text("Phone Number / PLN Meter ID") },
                singleLine = true,
                colors = nocFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryBlue,
                            selectedLabelColor = TextWhite,
                            containerColor = SurfaceDark,
                            labelColor = TextMuted
                        )
                    )
                }
            }
        }

        items(products, key = { it.id }) { prod ->
            NocCard(containerColor = CardDarkAlt) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(prod.name, style = MaterialTheme.typography.titleSmall, color = TextWhite, fontWeight = FontWeight.Bold)
                        Text("${prod.category} • ${prod.brand}", style = MaterialTheme.typography.labelSmall, color = TextHint)
                        Text(
                            BillingEngine.formatRupiah(prod.sellPrice),
                            style = MaterialTheme.typography.bodyMedium,
                            color = AccentCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Button(
                        onClick = { onBuyPpob(prod, targetNumber) },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                    ) {
                        Text("Buy")
                    }
                }
            }
        }

        if (myTx.isNotEmpty()) {
            item { SectionHeader("Recent Wallet Transactions") }
            items(myTx.take(6), key = { it.id }) { tx ->
                NocCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tx.title, color = TextWhite, fontWeight = FontWeight.SemiBold)
                            Text("${tx.target} • ${tx.detail}", style = MaterialTheme.typography.labelSmall, color = TextHint)
                        }
                        Text(BillingEngine.formatRupiah(tx.amount), color = AccentCyan, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showTopUpDialog) {
        var amountInput by remember { mutableStateOf("50000") }
        AlertDialog(
            onDismissRequest = { showTopUpDialog = false },
            containerColor = CardDark,
            title = { Text("Top Up Customer Wallet", color = TextWhite, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(25000L, 50000L, 100000L).forEach { preset ->
                            OutlinedButton(onClick = { amountInput = preset.toString() }, modifier = Modifier.weight(1f)) {
                                Text("${preset / 1000}k")
                            }
                        }
                    }
                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { amountInput = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Amount (IDR)") },
                        singleLine = true,
                        colors = nocFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onTopUpBalance(customer.id, amountInput.toLongOrNull() ?: 50000L)
                        showTopUpDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                ) {
                    Text("Confirm Top-Up", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTopUpDialog = false }) { Text("Cancel", color = TextHint) }
            }
        )
    }
}

@Composable
fun CustomerTicketsTab(
    uiState: AppUiState,
    onCreateTicket: (String, String, String, String) -> Unit
) {
    val customer = uiState.activeCustomer ?: return
    val myTickets = uiState.tickets.filter { it.customerId == customer.id }
    var showCreate by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = BgDark,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreate = true },
                containerColor = PrimaryBlue,
                contentColor = TextWhite,
                modifier = Modifier.testTag("create_ticket_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create Support Ticket")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                SectionHeader("Support Tickets (${myTickets.size})")
            }
            if (myTickets.isEmpty()) {
                item {
                    EmptyStateCard(
                        Icons.Default.ConfirmationNumber,
                        "No Tickets Yet",
                        "Tap + to report a connection issue or request router relocation."
                    )
                }
            } else {
                items(myTickets, key = { it.id }) { ticket ->
                    NocCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(ticket.ticketNo, style = MaterialTheme.typography.labelLarge, color = AccentCyan, fontWeight = FontWeight.Bold)
                            TicketStatusBadge(ticket.status)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(ticket.subject, style = MaterialTheme.typography.titleSmall, color = TextWhite, fontWeight = FontWeight.Bold)
                        Text(ticket.message, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        if (ticket.technicianNotes.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text("Tech Note: ${ticket.technicianNotes}", style = MaterialTheme.typography.labelSmall, color = SuccessGreen)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Priority: ${ticket.priority.uppercase()} • Updated: ${ticket.updatedAt}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextHint
                        )
                    }
                }
            }
        }
    }

    if (showCreate) {
        var subject by remember { mutableStateOf("") }
        var message by remember { mutableStateOf("") }
        var priority by remember { mutableStateOf("normal") }
        AlertDialog(
            onDismissRequest = { showCreate = false },
            containerColor = CardDark,
            title = { Text("Open Support Ticket", color = TextWhite, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text("Issue Subject") },
                        singleLine = true,
                        colors = nocFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("Describe the issue") },
                        minLines = 3,
                        colors = nocFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("normal", "high", "urgent").forEach { p ->
                            FilterChip(
                                selected = priority == p,
                                onClick = { priority = p },
                                label = { Text(p.replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateTicket(subject, message, priority, "technical")
                        showCreate = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) { Text("Submit Ticket") }
            },
            dismissButton = {
                TextButton(onClick = { showCreate = false }) { Text("Cancel", color = TextHint) }
            }
        )
    }
}

@Composable
fun CustomerProfileTab(
    uiState: AppUiState,
    onOpenSettings: () -> Unit,
    onLogout: () -> Unit
) {
    val customer = uiState.activeCustomer
    val pkg = customer?.let { uiState.packageFor(it.packageId) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (customer != null) {
            item {
                NocCard {
                    Text(customer.name, style = MaterialTheme.typography.titleLarge, color = TextWhite, fontWeight = FontWeight.Bold)
                    Text(customer.noPelanggan, style = MaterialTheme.typography.labelLarge, color = AccentCyan)
                    HorizontalDivider(color = BorderSlate, modifier = Modifier.padding(vertical = 10.dp))
                    InfoLine("Phone", customer.phone)
                    InfoLine("Address", customer.address)
                    InfoLine("Plan", pkg?.name ?: "-")
                    InfoLine("PPPoE Username", customer.pppoeUsername)
                    InfoLine("Install Date", customer.installDate)
                    InfoLine("Promo Cycles Used", "${customer.promoCyclesUsed} / ${pkg?.promoCycles ?: 0}")
                }
            }
        }
        item {
            NocCard(containerColor = CardDarkAlt) {
                Text("ISP Helpdesk & App Config", style = MaterialTheme.typography.titleSmall, color = TextWhite, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                InfoLine("ISP Name", uiState.settings.ispName)
                InfoLine("Support Hotline", uiState.settings.ispPhone)
                InfoLine("Server Sync", uiState.settings.lastSyncMessage)
                Spacer(Modifier.height(10.dp))
                OutlinedButton(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth()) {
                    Text("Server & Printer Settings")
                }
                Spacer(Modifier.height(8.dp))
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
}

@Composable
fun InfoLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextHint)
        Spacer(Modifier.width(12.dp))
        Text(value, style = MaterialTheme.typography.bodySmall, color = TextWhite, fontWeight = FontWeight.Medium)
    }
}
