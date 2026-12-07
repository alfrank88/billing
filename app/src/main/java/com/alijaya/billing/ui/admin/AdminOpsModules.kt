package com.alijaya.billing.ui.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Approval
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import com.alijaya.billing.data.local.PackageEntity
import com.alijaya.billing.data.local.TicketEntity
import com.alijaya.billing.data.local.VoucherEntity
import com.alijaya.billing.data.model.ApprovalStatuses
import com.alijaya.billing.data.model.TicketStatuses
import com.alijaya.billing.domain.BillingEngine
import com.alijaya.billing.ui.AppUiState
import com.alijaya.billing.ui.BillingViewModel
import com.alijaya.billing.ui.components.ApprovalStatusBadge
import com.alijaya.billing.ui.components.EmptyStateCard
import com.alijaya.billing.ui.components.NocCard
import com.alijaya.billing.ui.components.SectionHeader
import com.alijaya.billing.ui.components.StatTile
import com.alijaya.billing.ui.components.StatusBadge
import com.alijaya.billing.ui.components.TicketStatusBadge
import com.alijaya.billing.ui.components.nocFieldColors
import com.alijaya.billing.ui.theme.AccentCyan
import com.alijaya.billing.ui.theme.BgDark
import com.alijaya.billing.ui.theme.CardDark
import com.alijaya.billing.ui.theme.CardDarkAlt
import com.alijaya.billing.ui.theme.DangerRed
import com.alijaya.billing.ui.theme.PrimaryBlue
import com.alijaya.billing.ui.theme.SuccessGreen
import com.alijaya.billing.ui.theme.SurfaceDark
import com.alijaya.billing.ui.theme.TextHint
import com.alijaya.billing.ui.theme.TextMuted
import com.alijaya.billing.ui.theme.TextWhite
import com.alijaya.billing.ui.theme.WarningAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminModuleContainer(
    module: AdminModule,
    uiState: AppUiState,
    viewModel: BillingViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    Scaffold(
        containerColor = BgDark,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceDark, titleContentColor = TextWhite),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AccentCyan)
                    }
                },
                title = { Text(module.title, fontWeight = FontWeight.Bold) }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (module) {
                AdminModule.PACKAGES -> AdminPackagesContent(uiState, viewModel::savePackage, viewModel::deletePackage)
                AdminModule.VOUCHERS -> AdminVouchersContent(uiState, viewModel::generateVoucherBatch, viewModel::deleteVoucher, viewModel::openReceipt)
                AdminModule.APPROVALS -> AdminApprovalsContent(uiState, viewModel::reviewCollectorPayment)
                AdminModule.TICKETS -> AdminTicketsContent(uiState, viewModel::takeTicket, viewModel::resolveTicket)
                AdminModule.FINANCE -> AdminFinanceContent(uiState, viewModel::addFinanceRecord, viewModel::deleteFinanceRecord)
                AdminModule.NETWORK -> AdminNetworkContent(uiState, viewModel::saveRouter, viewModel::saveOlt, viewModel::saveOdp)
                AdminModule.TEAM -> AdminTeamContent(uiState, viewModel::saveAgent, viewModel::topUpAgentBalance, viewModel::saveCollector, viewModel::saveTechnician)
                AdminModule.INVENTORY -> AdminInventoryContent(uiState, viewModel::adjustInventory, viewModel::saveInventoryItem)
                AdminModule.SETTINGS -> AdminSettingsContent(uiState, viewModel::updateSettings, viewModel::testServerConnection)
                AdminModule.AUDIT -> AdminAuditLogsContent(uiState)
            }
        }
    }
}

@Composable
private fun AdminPackagesContent(
    uiState: AppUiState,
    onSave: (PackageEntity) -> Unit,
    onDelete: (PackageEntity) -> Unit
) {
    var editing by remember { mutableStateOf<PackageEntity?>(null) }
    var showCreate by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Button(
                onClick = { showCreate = true },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Add New Plan")
            }
        }
        items(uiState.packages, key = { it.id }) { pkg ->
            NocCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(pkg.name, style = MaterialTheme.typography.titleSmall, color = TextWhite, fontWeight = FontWeight.Bold)
                        Text(
                            "${pkg.speedLabel} (${pkg.speedDownMbps}/${pkg.speedUpMbps} Mbps) • ${BillingEngine.formatRupiah(pkg.price)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = AccentCyan
                        )
                        val flags = buildList {
                            if (pkg.promoPrice != null && pkg.promoCycles > 0) add("Promo ${BillingEngine.formatRupiah(pkg.promoPrice)} (${pkg.promoCycles}x)")
                            if (pkg.usePpn) add("VAT ${pkg.ppnPercentage}%")
                            if (pkg.useUso) add("USO ${pkg.usoPercentage}%")
                            if (pkg.prorateFirstInvoice) add("Prorate")
                            if (pkg.jamKalongEnabled) add("NightBoost")
                            if (pkg.fupEnabled) add("FUP ${pkg.fupLimitGb}GB")
                        }
                        if (flags.isNotEmpty()) {
                            Text(flags.joinToString(" • "), style = MaterialTheme.typography.labelSmall, color = SuccessGreen)
                        }
                    }
                    Row {
                        IconButton(onClick = { editing = pkg }) { Icon(Icons.Default.Edit, contentDescription = "Edit Plan", tint = AccentCyan) }
                        IconButton(onClick = { onDelete(pkg) }) { Icon(Icons.Default.Delete, contentDescription = "Delete Plan", tint = DangerRed) }
                    }
                }
            }
        }
    }

    if (showCreate || editing != null) {
        val base = editing ?: PackageEntity(name = "", price = 175000)
        var name by remember { mutableStateOf(base.name) }
        var price by remember { mutableStateOf(base.price.toString()) }
        var promo by remember { mutableStateOf(base.promoPrice?.toString() ?: "") }
        var promoCycles by remember { mutableStateOf(base.promoCycles.toString()) }
        var speedDown by remember { mutableStateOf(base.speedDownMbps.toString()) }
        var usePpn by remember { mutableStateOf(base.usePpn) }
        var prorate by remember { mutableStateOf(base.prorateFirstInvoice) }

        AlertDialog(
            onDismissRequest = { showCreate = false; editing = null },
            containerColor = CardDark,
            title = { Text(if (editing == null) "Create Plan" else "Edit Plan", color = TextWhite, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Plan Name") }, singleLine = true, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = price, onValueChange = { price = it.filter { c -> c.isDigit() } }, label = { Text("Monthly Price (IDR)") }, singleLine = true, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = speedDown, onValueChange = { speedDown = it.filter { c -> c.isDigit() } }, label = { Text("Download Speed (Mbps)") }, singleLine = true, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = promo, onValueChange = { promo = it.filter { c -> c.isDigit() } }, label = { Text("Intro Promo Price (optional)") }, singleLine = true, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = promoCycles, onValueChange = { promoCycles = it.filter { c -> c.isDigit() } }, label = { Text("Promo Cycles Count") }, singleLine = true, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = usePpn, onCheckedChange = { usePpn = it })
                        Text("Apply 11% VAT (PPN)", color = TextMuted)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = prorate, onCheckedChange = { prorate = it })
                        Text("Prorate First Invoice", color = TextMuted)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val spd = speedDown.toIntOrNull() ?: 20
                    onSave(
                        base.copy(
                            name = name,
                            price = price.toLongOrNull() ?: 175000L,
                            promoPrice = promo.toLongOrNull(),
                            promoCycles = promoCycles.toIntOrNull() ?: 0,
                            speedDownMbps = spd,
                            speedUpMbps = (spd / 2).coerceAtLeast(5),
                            speedLabel = "$spd Mbps",
                            usePpn = usePpn,
                            prorateFirstInvoice = prorate
                        )
                    )
                    showCreate = false
                    editing = null
                }) { Text("Save Plan") }
            },
            dismissButton = { TextButton(onClick = { showCreate = false; editing = null }) { Text("Cancel", color = TextHint) } }
        )
    }
}

@Composable
private fun AdminVouchersContent(
    uiState: AppUiState,
    onGenerate: (String, Long, String, Int, String, String) -> Unit,
    onDelete: (VoucherEntity) -> Unit,
    onReceipt: (String) -> Unit
) {
    var showGenerate by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Button(
                onClick = { showGenerate = true },
                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.ConfirmationNumber, contentDescription = null, tint = Color.Black)
                Spacer(Modifier.width(6.dp))
                Text("Generate Voucher Batch", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
        items(uiState.vouchers, key = { it.id }) { v ->
            NocCard(containerColor = CardDarkAlt) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${v.code} (${v.profileName})", style = MaterialTheme.typography.titleSmall, color = TextWhite, fontWeight = FontWeight.Bold)
                        Text("Pass: ${v.password} • ${v.validity} • ${BillingEngine.formatRupiah(v.price)}", style = MaterialTheme.typography.bodySmall, color = AccentCyan)
                    }
                    StatusBadge(v.status.uppercase(), if (v.status == "available") SuccessGreen else WarningAmber)
                    IconButton(onClick = { onDelete(v) }) { Icon(Icons.Default.Delete, contentDescription = "Delete Voucher", tint = DangerRed) }
                }
                OutlinedButton(
                    onClick = {
                        onReceipt("=== HOTSPOT VOUCHER ===\nPlan    : ${v.profileName}\nCode    : ${v.code}\nPassword: ${v.password}\nValidity: ${v.validity}\nPrice   : ${BillingEngine.formatRupiah(v.price)}")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Print / Share Voucher") }
            }
        }
    }

    if (showGenerate) {
        var profile by remember { mutableStateOf("HS-24HR-5K") }
        var price by remember { mutableStateOf("5000") }
        var validity by remember { mutableStateOf("24 Hours") }
        var count by remember { mutableStateOf("10") }
        var prefix by remember { mutableStateOf("1D") }
        AlertDialog(
            onDismissRequest = { showGenerate = false },
            containerColor = CardDark,
            title = { Text("Generate Hotspot Batch", color = TextWhite, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = profile, onValueChange = { profile = it }, label = { Text("Profile Name") }, singleLine = true, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = price, onValueChange = { price = it.filter { c -> c.isDigit() } }, label = { Text("Price (IDR)") }, singleLine = true, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = validity, onValueChange = { validity = it }, label = { Text("Validity (e.g. 3 Hours, 1 Day)") }, singleLine = true, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = count, onValueChange = { count = it.filter { c -> c.isDigit() } }, label = { Text("Quantity (1-200)") }, singleLine = true, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = prefix, onValueChange = { prefix = it }, label = { Text("Code Prefix") }, singleLine = true, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    onGenerate(profile, price.toLongOrNull() ?: 5000L, validity, count.toIntOrNull() ?: 10, prefix, "voucher")
                    showGenerate = false
                }) { Text("Generate") }
            },
            dismissButton = { TextButton(onClick = { showGenerate = false }) { Text("Cancel", color = TextHint) } }
        )
    }
}

@Composable
private fun AdminApprovalsContent(
    uiState: AppUiState,
    onReview: (Int, Boolean) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (uiState.collectorPayments.isEmpty()) {
            item { EmptyStateCard(Icons.Default.Approval, "No Collector Remittances", "Field collector cash settlements will appear here.") }
        } else {
            items(uiState.collectorPayments, key = { it.id }) { p ->
                NocCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.customerName, color = TextWhite, fontWeight = FontWeight.Bold)
                            Text("By: ${p.collectorName} • Period ${p.periodLabel}", style = MaterialTheme.typography.bodySmall, color = AccentCyan)
                            Text(p.note, style = MaterialTheme.typography.bodySmall, color = TextHint)
                            Text(BillingEngine.formatRupiah(p.amount), style = MaterialTheme.typography.titleMedium, color = SuccessGreen, fontWeight = FontWeight.Bold)
                        }
                        ApprovalStatusBadge(p.status)
                    }
                    if (p.status == ApprovalStatuses.PENDING) {
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(onClick = { onReview(p.id, false) }, modifier = Modifier.weight(1f)) {
                                Text("Reject", color = DangerRed)
                            }
                            Button(
                                onClick = { onReview(p.id, true) },
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                modifier = Modifier.weight(1f)
                            ) { Text("Approve", color = Color.Black, fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminTicketsContent(
    uiState: AppUiState,
    onTake: (Int) -> Unit,
    onResolve: (Int, String) -> Unit
) {
    var resolveTarget by remember { mutableStateOf<TicketEntity?>(null) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (uiState.tickets.isEmpty()) {
            item { EmptyStateCard(Icons.Default.SupportAgent, "No Tickets", "All customer support tickets are clear.") }
        } else {
            items(uiState.tickets, key = { it.id }) { t ->
                NocCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(t.ticketNo, color = AccentCyan, fontWeight = FontWeight.Bold)
                        TicketStatusBadge(t.status)
                    }
                    Text(t.subject, color = TextWhite, fontWeight = FontWeight.Bold)
                    Text("${t.customerName} • ${t.customerAddress}", style = MaterialTheme.typography.bodySmall, color = TextHint)
                    Text(t.message, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    if (t.status != TicketStatuses.RESOLVED && t.status != TicketStatuses.CLOSED) {
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            if (t.status == TicketStatuses.OPEN) {
                                OutlinedButton(onClick = { onTake(t.id) }, modifier = Modifier.weight(1f)) {
                                    Text("Assign Tech")
                                }
                            }
                            Button(
                                onClick = { resolveTarget = t },
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                modifier = Modifier.weight(1f)
                            ) { Text("Resolve", color = Color.Black, fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
        }
    }

    resolveTarget?.let { ticket ->
        var note by remember { mutableStateOf("Resolved by Admin Desk.") }
        AlertDialog(
            onDismissRequest = { resolveTarget = null },
            containerColor = CardDark,
            title = { Text("Resolve ${ticket.ticketNo}", color = TextWhite) },
            text = { OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Resolution Note") }, colors = nocFieldColors()) },
            confirmButton = {
                Button(onClick = { onResolve(ticket.id, note); resolveTarget = null }) { Text("Resolve") }
            },
            dismissButton = { TextButton(onClick = { resolveTarget = null }) { Text("Cancel", color = TextHint) } }
        )
    }
}

@Composable
private fun AdminFinanceContent(
    uiState: AppUiState,
    onAddRecord: (String, String, String, Long) -> Unit,
    onDelete: (com.alijaya.billing.data.local.FinanceRecordEntity) -> Unit
) {
    val cashIn = uiState.financeRecords.filter { it.kind == "cash_in" }.sumOf { it.amount }
    val expense = uiState.financeRecords.filter { it.kind == "expense" }.sumOf { it.amount }
    var showAddKind by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatTile("Total Cash-In", BillingEngine.formatRupiahShort(cashIn), SuccessGreen, Icons.Default.AccountBalance, modifier = Modifier.weight(1f))
                StatTile("Expenses", BillingEngine.formatRupiahShort(expense), DangerRed, Icons.Default.AccountBalance, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            NocCard(containerColor = CardDarkAlt) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Net Cash Position", color = TextHint)
                    Text(BillingEngine.formatRupiah(cashIn - expense), color = AccentCyan, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = { showAddKind = "cash_in" }, colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen), modifier = Modifier.weight(1f)) {
                    Text("+ Cash-In", color = Color.Black, fontWeight = FontWeight.Bold)
                }
                Button(onClick = { showAddKind = "expense" }, colors = ButtonDefaults.buttonColors(containerColor = DangerRed), modifier = Modifier.weight(1f)) {
                    Text("+ Expense", color = TextWhite, fontWeight = FontWeight.Bold)
                }
            }
        }
        item { SectionHeader("Ledger Entries (${uiState.financeRecords.size})") }
        items(uiState.financeRecords, key = { it.id }) { rec ->
            val isIncome = rec.kind == "cash_in"
            NocCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(rec.category, color = TextWhite, fontWeight = FontWeight.Bold)
                        Text(rec.description, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        Text("${rec.createdAt} • ${rec.recordedBy}", style = MaterialTheme.typography.labelSmall, color = TextHint)
                    }
                    Text(
                        "${if (isIncome) "+" else "-"}${BillingEngine.formatRupiah(rec.amount)}",
                        color = if (isIncome) SuccessGreen else DangerRed,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = { onDelete(rec) }) { Icon(Icons.Default.Delete, contentDescription = "Delete Entry", tint = TextHint) }
                }
            }
        }
    }

    showAddKind?.let { kind ->
        var category by remember { mutableStateOf(if (kind == "cash_in") "Installation Fee" else "Operations") }
        var desc by remember { mutableStateOf("") }
        var amount by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddKind = null },
            containerColor = CardDark,
            title = { Text(if (kind == "cash_in") "Add Cash-In" else "Add Expense", color = TextWhite, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = amount, onValueChange = { amount = it.filter { c -> c.isDigit() } }, label = { Text("Amount (IDR)") }, singleLine = true, colors = nocFieldColors(), modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    onAddRecord(kind, category, desc, amount.toLongOrNull() ?: 0L)
                    showAddKind = null
                }) { Text("Save Entry") }
            },
            dismissButton = { TextButton(onClick = { showAddKind = null }) { Text("Cancel", color = TextHint) } }
        )
    }
}
