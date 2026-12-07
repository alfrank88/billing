package com.alijaya.billing.ui.collector

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.alijaya.billing.data.local.CustomerEntity
import com.alijaya.billing.data.local.InvoiceEntity
import com.alijaya.billing.data.model.ApprovalStatuses
import com.alijaya.billing.data.model.CustomerStatuses
import com.alijaya.billing.data.model.InvoiceStatuses
import com.alijaya.billing.domain.BillingEngine
import com.alijaya.billing.ui.AppUiState
import com.alijaya.billing.ui.components.ApprovalStatusBadge
import com.alijaya.billing.ui.components.CustomerStatusBadge
import com.alijaya.billing.ui.components.EmptyStateCard
import com.alijaya.billing.ui.components.NocCard
import com.alijaya.billing.ui.components.SearchFilterBar
import com.alijaya.billing.ui.components.SectionHeader
import com.alijaya.billing.ui.components.StatTile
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
fun CollectorBillingTab(
    uiState: AppUiState,
    onSubmitCollection: (Int, String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("unpaid") }
    var collectDialogTarget by remember { mutableStateOf<Pair<CustomerEntity, InvoiceEntity>?>(null) }

    val pendingByCustomer = remember(uiState.invoices) {
        uiState.invoices.filter { it.status == InvoiceStatuses.PENDING }.groupBy { it.customerId }
    }

    val filteredCustomers = uiState.customers.filter { cust ->
        val matchesQuery = query.isBlank() ||
            cust.name.contains(query, ignoreCase = true) ||
            cust.noPelanggan.contains(query, ignoreCase = true) ||
            cust.areaName.contains(query, ignoreCase = true)
        val hasPending = (pendingByCustomer[cust.id]?.isNotEmpty() == true)
        val matchesFilter = when (filter) {
            "unpaid" -> hasPending
            "suspended" -> cust.status == CustomerStatuses.SUSPENDED
            "deferred" -> cust.status == CustomerStatuses.DEFERRED
            else -> true
        }
        matchesQuery && matchesFilter
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        SearchFilterBar(query, { query = it }, "Search customer, ID, or area...")
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("unpaid" to "Unpaid", "all" to "All", "suspended" to "Suspended", "deferred" to "Deferred").forEach { (k, label) ->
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
        Spacer(Modifier.height(10.dp))

        if (filteredCustomers.isEmpty()) {
            EmptyStateCard(Icons.Default.Payments, "No Matching Customers", "Try changing the filter or search term.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filteredCustomers, key = { it.id }) { cust ->
                    val unpaid = pendingByCustomer[cust.id].orEmpty()
                    val firstUnpaid = unpaid.firstOrNull()
                    NocCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(cust.name, style = MaterialTheme.typography.titleSmall, color = TextWhite, fontWeight = FontWeight.Bold)
                                Text("${cust.noPelanggan} • ${cust.areaName}", style = MaterialTheme.typography.labelSmall, color = AccentCyan)
                                Text(cust.address, style = MaterialTheme.typography.bodySmall, color = TextHint)
                            }
                            CustomerStatusBadge(cust.status)
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                if (firstUnpaid == null) "All Paid"
                                else "${unpaid.size} bill(s) • ${BillingEngine.formatRupiah(unpaid.sumOf { it.amount })}",
                                color = if (firstUnpaid == null) SuccessGreen else WarningAmber,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodySmall
                            )
                            if (firstUnpaid != null) {
                                Button(
                                    onClick = { collectDialogTarget = cust to firstUnpaid },
                                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                                ) {
                                    Text("Collect Cash", color = Color.Black, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    collectDialogTarget?.let { (cust, inv) ->
        var note by remember { mutableStateOf("Cash collected at customer home") }
        AlertDialog(
            onDismissRequest = { collectDialogTarget = null },
            containerColor = CardDark,
            title = { Text("Submit Field Collection", color = TextWhite, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    InfoLine("Customer", "${cust.name} (${cust.noPelanggan})")
                    InfoLine("Invoice", inv.invoiceNo)
                    InfoLine("Amount", BillingEngine.formatRupiah(inv.amount))
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Collection Note") },
                        colors = nocFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSubmitCollection(inv.id, note)
                        collectDialogTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                ) { Text("Submit Payment", color = Color.Black, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { collectDialogTarget = null }) { Text("Cancel", color = TextHint) }
            }
        )
    }
}

@Composable
fun CollectorHistoryTab(uiState: AppUiState) {
    val collector = uiState.activeCollector ?: return
    val myRemittances = uiState.collectorPayments.filter { it.collectorId == collector.id }
    val approvedTotal = myRemittances.filter { it.status == ApprovalStatuses.APPROVED }.sumOf { it.amount }
    val pendingTotal = myRemittances.filter { it.status == ApprovalStatuses.PENDING }.sumOf { it.amount }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatTile(
                    title = "Approved Cash",
                    value = BillingEngine.formatRupiah(approvedTotal),
                    accentColor = SuccessGreen,
                    icon = Icons.Default.AssignmentTurnedIn,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    title = "Pending Review",
                    value = BillingEngine.formatRupiah(pendingTotal),
                    accentColor = WarningAmber,
                    icon = Icons.Default.History,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item { SectionHeader("Remittance Log (${myRemittances.size})") }
        if (myRemittances.isEmpty()) {
            item { EmptyStateCard(Icons.Default.History, "No Collections Yet", "Collected bills submitted from the field appear here.") }
        } else {
            items(myRemittances, key = { it.id }) { p ->
                NocCard(containerColor = CardDarkAlt) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.customerName, color = TextWhite, fontWeight = FontWeight.Bold)
                            Text("Period ${p.periodLabel} • ${p.submittedAt}", style = MaterialTheme.typography.labelSmall, color = TextHint)
                            Text(p.note, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(BillingEngine.formatRupiah(p.amount), color = AccentCyan, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            ApprovalStatusBadge(p.status)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CollectorRouteTab(uiState: AppUiState) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Field Route Map (ODP & Subscribers)")
            FiberGisMapCanvas(uiState = uiState, modifier = Modifier.fillMaxWidth().height(240.dp))
        }
        items(uiState.odps, key = { it.id }) { odp ->
            val count = uiState.customers.count { it.odpId == odp.id }
            NocCard(containerColor = CardDarkAlt) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = AccentCyan)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(odp.name, color = TextWhite, fontWeight = FontWeight.Bold)
                            Text("${odp.areaName} • ${odp.address}", style = MaterialTheme.typography.bodySmall, color = TextHint)
                        }
                    }
                    Text("$count cust", color = SuccessGreen, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun FiberGisMapCanvas(uiState: AppUiState, modifier: Modifier = Modifier) {
    NocCard(modifier = modifier, containerColor = SurfaceDark) {
        Text("Live Topology Coordinates (ODP Nodes & Subscribers)", style = MaterialTheme.typography.labelMedium, color = AccentCyan)
        Spacer(Modifier.height(8.dp))
        Box(modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp))) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val allLats = (uiState.odps.map { it.latitude } + uiState.customers.map { it.latitude }).ifEmpty { listOf(1.13) }
                val allLons = (uiState.odps.map { it.longitude } + uiState.customers.map { it.longitude }).ifEmpty { listOf(104.05) }
                val minLat = (allLats.minOrNull() ?: 1.12) - 0.005
                val maxLat = (allLats.maxOrNull() ?: 1.17) + 0.005
                val minLon = (allLons.minOrNull() ?: 104.02) - 0.005
                val maxLon = (allLons.maxOrNull() ?: 104.09) + 0.005

                fun toOffset(lat: Double, lon: Double): Offset {
                    val x = ((lon - minLon) / (maxLon - minLon).coerceAtLeast(0.001)).toFloat() * size.width
                    val y = (1f - ((lat - minLat) / (maxLat - minLat).coerceAtLeast(0.001)).toFloat()) * size.height
                    return Offset(x.coerceIn(16f, size.width - 16f), y.coerceIn(16f, size.height - 16f))
                }

                // Grid lines
                for (i in 1..4) {
                    val y = size.height * i / 5f
                    drawLine(BorderSlate.copy(alpha = 0.35f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                    val x = size.width * i / 5f
                    drawLine(BorderSlate.copy(alpha = 0.35f), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                }

                val odpMap = uiState.odps.associateBy { it.id }
                uiState.customers.forEach { cust ->
                    val cPos = toOffset(cust.latitude, cust.longitude)
                    val odp = odpMap[cust.odpId]
                    if (odp != null) {
                        val oPos = toOffset(odp.latitude, odp.longitude)
                        drawLine(
                            color = AccentCyan.copy(alpha = 0.45f),
                            start = oPos,
                            end = cPos,
                            strokeWidth = 2f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                        )
                    }
                    val dotColor = when (cust.status) {
                        CustomerStatuses.ACTIVE -> SuccessGreen
                        CustomerStatuses.SUSPENDED -> DangerRed
                        else -> WarningAmber
                    }
                    drawCircle(color = dotColor, radius = 8f, center = cPos)
                }
                uiState.odps.forEach { odp ->
                    val oPos = toOffset(odp.latitude, odp.longitude)
                    drawCircle(color = PrimaryBlue, radius = 13f, center = oPos)
                    drawCircle(color = AccentCyan, radius = 6f, center = oPos)
                }
            }
        }
    }
}

@Composable
fun CollectorProfileTab(
    uiState: AppUiState,
    onOpenSettings: () -> Unit,
    onLogout: () -> Unit
) {
    val collector = uiState.activeCollector
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (collector != null) {
            item {
                NocCard {
                    Text(collector.name, style = MaterialTheme.typography.titleLarge, color = TextWhite, fontWeight = FontWeight.Bold)
                    Text("Field Collector • ${collector.areaName}", style = MaterialTheme.typography.labelLarge, color = WarningAmber)
                    HorizontalDivider(color = BorderSlate, modifier = Modifier.padding(vertical = 10.dp))
                    InfoLine("Username", collector.username)
                    InfoLine("Phone", collector.phone)
                    InfoLine("Assigned Zone", collector.areaName)
                    InfoLine("Auto-Approve Mode", if (uiState.settings.collectorAutoApprove) "Enabled" else "Admin Review Required")
                }
            }
        }
        item {
            OutlinedButton(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth()) {
                Text("Server & Thermal Printer Setup")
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
