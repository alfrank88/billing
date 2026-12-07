package com.alijaya.billing.ui.agent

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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.alijaya.billing.data.local.PpobProductEntity
import com.alijaya.billing.data.local.VoucherBatchEntity
import com.alijaya.billing.data.model.InvoiceStatuses
import com.alijaya.billing.domain.BillingEngine
import com.alijaya.billing.ui.AppUiState
import com.alijaya.billing.ui.components.EmptyStateCard
import com.alijaya.billing.ui.components.NocCard
import com.alijaya.billing.ui.components.SearchFilterBar
import com.alijaya.billing.ui.components.SectionHeader
import com.alijaya.billing.ui.components.StatTile
import com.alijaya.billing.ui.components.StatusBadge
import com.alijaya.billing.ui.components.nocFieldColors
import com.alijaya.billing.ui.customer.InfoLine
import com.alijaya.billing.ui.theme.AccentCyan
import com.alijaya.billing.ui.theme.BorderSlate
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

@Composable
fun AgentHomeTab(
    uiState: AppUiState,
    onSellVoucher: (Int, String) -> Unit,
    onTopUpAgent: (Int, Long) -> Unit
) {
    val agent = uiState.activeAgent ?: return
    val myTx = uiState.agentTransactions.filter { it.actorRole == "agent" && it.actorId == agent.id }
    val totalProfit = myTx.sumOf { it.profit }

    var sellTargetBatch by remember { mutableStateOf<VoucherBatchEntity?>(null) }
    var showTopUpDialog by remember { mutableStateOf(false) }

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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(agent.name, style = MaterialTheme.typography.titleMedium, color = TextWhite, fontWeight = FontWeight.Bold)
                        Text("Partner Commission: ${agent.commissionPercent}%", style = MaterialTheme.typography.labelMedium, color = AccentCyan)
                    }
                    Button(
                        onClick = { showTopUpDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        modifier = Modifier.testTag("agent_topup_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Deposit")
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    StatTile(
                        title = "Agent Balance",
                        value = BillingEngine.formatRupiah(agent.balance),
                        accentColor = SuccessGreen,
                        icon = Icons.Default.AccountBalanceWallet,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        title = "Earned Profit",
                        value = BillingEngine.formatRupiah(totalProfit),
                        accentColor = WarningAmber,
                        icon = Icons.Default.TrendingUp,
                        subtitle = "${myTx.size} transactions",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item { SectionHeader("Hotspot Voucher Packages") }

        if (uiState.voucherBatches.isEmpty()) {
            item { EmptyStateCard(Icons.Default.ConfirmationNumber, "No Voucher Stock", "Ask Admin to generate hotspot voucher batches.") }
        } else {
            items(uiState.voucherBatches, key = { it.id }) { batch ->
                val availableCount = uiState.vouchers.count { it.batchId == batch.id && it.status == "available" }
                val modalCost = ((batch.price * (100.0 - agent.commissionPercent)) / 100.0).toLong()
                NocCard(containerColor = CardDarkAlt) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(batch.profileName, style = MaterialTheme.typography.titleSmall, color = TextWhite, fontWeight = FontWeight.Bold)
                            Text("Validity: ${batch.validity} • Stock: $availableCount left", style = MaterialTheme.typography.bodySmall, color = TextHint)
                            Text(
                                "Cost: ${BillingEngine.formatRupiah(modalCost)}  |  Retail: ${BillingEngine.formatRupiah(batch.price)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = AccentCyan
                            )
                        }
                        Button(
                            onClick = { sellTargetBatch = batch },
                            enabled = availableCount > 0,
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                        ) {
                            Text("Sell", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    sellTargetBatch?.let { batch ->
        var phone by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { sellTargetBatch = null },
            containerColor = CardDark,
            title = { Text("Sell ${batch.profileName}", color = TextWhite, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Retail Price: ${BillingEngine.formatRupiah(batch.price)} (${batch.validity})",
                        color = AccentCyan,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Buyer Phone (optional)") },
                        singleLine = true,
                        colors = nocFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSellVoucher(batch.id, phone)
                        sellTargetBatch = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                ) { Text("Confirm & Issue Code", color = Color.Black, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { sellTargetBatch = null }) { Text("Cancel", color = TextHint) }
            }
        )
    }

    if (showTopUpDialog) {
        var amountStr by remember { mutableStateOf("200000") }
        AlertDialog(
            onDismissRequest = { showTopUpDialog = false },
            containerColor = CardDark,
            title = { Text("Deposit Agent Balance", color = TextWhite, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(100000L, 250000L, 500000L).forEach { amt ->
                            OutlinedButton(onClick = { amountStr = amt.toString() }, modifier = Modifier.weight(1f)) {
                                Text("${amt / 1000}k")
                            }
                        }
                    }
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it.filter { c -> c.isDigit() } },
                        label = { Text("Deposit Amount (IDR)") },
                        singleLine = true,
                        colors = nocFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onTopUpAgent(agent.id, amountStr.toLongOrNull() ?: 100000L)
                        showTopUpDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) { Text("Add Deposit") }
            },
            dismissButton = {
                TextButton(onClick = { showTopUpDialog = false }) { Text("Cancel", color = TextHint) }
            }
        )
    }
}

@Composable
fun AgentPpobTab(
    uiState: AppUiState,
    onBuyPpob: (PpobProductEntity, String) -> Unit
) {
    val agent = uiState.activeAgent ?: return
    var category by remember { mutableStateOf("All") }
    var target by remember { mutableStateOf("") }
    val categories = listOf("All", "Mobile Credit", "Data Plan", "Electricity Token")
    val products = uiState.ppobProducts.filter { category == "All" || it.category == category }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            NocCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Agent Balance", color = TextHint, style = MaterialTheme.typography.labelLarge)
                    Text(BillingEngine.formatRupiah(agent.balance), color = SuccessGreen, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = target,
                    onValueChange = { target = it },
                    label = { Text("Customer Phone or PLN Meter ID") },
                    leadingIcon = { Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = AccentCyan) },
                    singleLine = true,
                    colors = nocFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("agent_ppob_target_input")
                )
            }
        }
        item {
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
            val margin = prod.sellPrice - prod.buyPrice
            NocCard(containerColor = CardDarkAlt) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(prod.name, style = MaterialTheme.typography.titleSmall, color = TextWhite, fontWeight = FontWeight.Bold)
                        Text("${prod.category} • ${prod.brand}", style = MaterialTheme.typography.labelSmall, color = TextHint)
                        Text(
                            "Agent Cost: ${BillingEngine.formatRupiah(prod.buyPrice)} (+${BillingEngine.formatRupiah(margin)} profit)",
                            style = MaterialTheme.typography.labelMedium,
                            color = AccentCyan
                        )
                    }
                    Button(
                        onClick = { onBuyPpob(prod, target) },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                    ) { Text("Process") }
                }
            }
        }
    }
}

@Composable
fun AgentBillingTab(
    uiState: AppUiState,
    onPayCustomerBill: (Int) -> Unit
) {
    val agent = uiState.activeAgent ?: return
    var query by remember { mutableStateOf("") }
    val pendingInvoices = uiState.invoices.filter { inv ->
        if (inv.status != InvoiceStatuses.PENDING) return@filter false
        val cust = uiState.customerFor(inv.customerId)
        query.isBlank() ||
            inv.invoiceNo.contains(query, ignoreCase = true) ||
            (cust?.name?.contains(query, ignoreCase = true) == true) ||
            (cust?.noPelanggan?.contains(query, ignoreCase = true) == true)
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        SearchFilterBar(query, { query = it }, "Search customer name, ID, or invoice...")
        Spacer(Modifier.height(10.dp))
        if (pendingInvoices.isEmpty()) {
            EmptyStateCard(Icons.Default.Payments, "No Unpaid Bills", "All matching customer invoices are already paid.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(pendingInvoices, key = { it.id }) { inv ->
                    val cust = uiState.customerFor(inv.customerId)
                    val commission = (inv.amount * (agent.commissionPercent / 100.0)).toLong()
                    NocCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(cust?.name ?: "Customer #${inv.customerId}", color = TextWhite, fontWeight = FontWeight.Bold)
                                Text("${inv.invoiceNo} • ${BillingEngine.monthLabel(inv.periodMonth, inv.periodYear)}", style = MaterialTheme.typography.bodySmall, color = TextHint)
                                Text(
                                    "Bill: ${BillingEngine.formatRupiah(inv.amount)} | Fee: +${BillingEngine.formatRupiah(commission)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SuccessGreen
                                )
                            }
                            Button(
                                onClick = { onPayCustomerBill(inv.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                            ) {
                                Text("Pay Bill", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AgentHistoryTab(
    uiState: AppUiState,
    onOpenReceipt: (String) -> Unit
) {
    val agent = uiState.activeAgent ?: return
    val txs = uiState.agentTransactions.filter { it.actorRole == "agent" && it.actorId == agent.id }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SectionHeader("Transaction History (${txs.size})") }
        if (txs.isEmpty()) {
            item { EmptyStateCard(Icons.Default.History, "No Transactions", "Your voucher, PPOB, and bill payment records will appear here.") }
        } else {
            items(txs, key = { it.id }) { tx ->
                NocCard(containerColor = CardDarkAlt) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(tx.title, color = TextWhite, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(8.dp))
                                StatusBadge(tx.type.uppercase(), AccentCyan)
                            }
                            Text("Target: ${tx.target} • ${tx.detail}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            Text(tx.createdAt, style = MaterialTheme.typography.labelSmall, color = TextHint)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(BillingEngine.formatRupiah(tx.amount), color = TextWhite, fontWeight = FontWeight.Bold)
                            if (tx.profit > 0) {
                                Text("+${BillingEngine.formatRupiah(tx.profit)}", style = MaterialTheme.typography.labelSmall, color = SuccessGreen)
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = {
                            onOpenReceipt("=== AGENT TRANSACTION ===\nItem  : ${tx.title}\nTarget: ${tx.target}\nDetail: ${tx.detail}\nAmount: ${BillingEngine.formatRupiah(tx.amount)}\nTime  : ${tx.createdAt}")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("View / Print Receipt") }
                }
            }
        }
    }
}

@Composable
fun AgentProfileTab(
    uiState: AppUiState,
    onOpenSettings: () -> Unit,
    onLogout: () -> Unit
) {
    val agent = uiState.activeAgent
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (agent != null) {
            item {
                NocCard {
                    Text(agent.name, style = MaterialTheme.typography.titleLarge, color = TextWhite, fontWeight = FontWeight.Bold)
                    Text("Partner Agent • @${agent.username}", style = MaterialTheme.typography.labelLarge, color = AccentCyan)
                    HorizontalDivider(color = BorderSlate, modifier = Modifier.padding(vertical = 10.dp))
                    InfoLine("Phone", agent.phone)
                    InfoLine("Commission Rate", "${agent.commissionPercent}%")
                    InfoLine("Wallet Balance", BillingEngine.formatRupiah(agent.balance))
                    InfoLine("Account Status", agent.status.uppercase())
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
