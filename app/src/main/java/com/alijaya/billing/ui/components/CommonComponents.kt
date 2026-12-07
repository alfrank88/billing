package com.alijaya.billing.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.alijaya.billing.data.local.AppSettingsState
import com.alijaya.billing.data.local.InvoiceEntity
import com.alijaya.billing.data.model.ApprovalStatuses
import com.alijaya.billing.data.model.CustomerStatuses
import com.alijaya.billing.data.model.InvoiceStatuses
import com.alijaya.billing.data.model.TicketStatuses
import com.alijaya.billing.domain.BillingEngine
import com.alijaya.billing.ui.theme.AccentCyan
import com.alijaya.billing.ui.theme.BorderSlate
import com.alijaya.billing.ui.theme.CardDark
import com.alijaya.billing.ui.theme.CardDarkAlt
import com.alijaya.billing.ui.theme.DangerRed
import com.alijaya.billing.ui.theme.MonoTextStyle
import com.alijaya.billing.ui.theme.PrimaryBlue
import com.alijaya.billing.ui.theme.SuccessGreen
import com.alijaya.billing.ui.theme.SurfaceDark
import com.alijaya.billing.ui.theme.TextHint
import com.alijaya.billing.ui.theme.TextMuted
import com.alijaya.billing.ui.theme.TextWhite
import com.alijaya.billing.ui.theme.WarningAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IspTopBar(
    title: String,
    subtitle: String,
    roleBadge: String,
    onSettingsClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = SurfaceDark,
            titleContentColor = TextWhite
        ),
        title = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(Modifier.width(8.dp))
                    StatusBadge(label = roleBadge, color = AccentCyan)
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextHint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        actions = {
            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier.testTag("topbar_settings_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Server & Printer Settings",
                    tint = TextMuted
                )
            }
            IconButton(
                onClick = onLogoutClick,
                modifier = Modifier.testTag("topbar_logout_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = "Sign Out",
                    tint = DangerRed
                )
            }
        }
    )
}

@Composable
fun NocCard(
    modifier: Modifier = Modifier,
    borderColor: Color = BorderSlate,
    containerColor: Color = CardDark,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun StatusBadge(
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun CustomerStatusBadge(status: String) {
    val (label, color) = when (status) {
        CustomerStatuses.ACTIVE -> "Active" to SuccessGreen
        CustomerStatuses.SUSPENDED -> "Suspended" to DangerRed
        CustomerStatuses.DEFERRED -> "Deferred" to WarningAmber
        else -> status.replaceFirstChar { it.uppercase() } to AccentCyan
    }
    StatusBadge(label = label, color = color)
}

@Composable
fun InvoiceStatusBadge(status: String) {
    val (label, color) = when (status) {
        InvoiceStatuses.PAID -> "Paid" to SuccessGreen
        InvoiceStatuses.PENDING -> "Unpaid" to WarningAmber
        InvoiceStatuses.CANCELLED -> "Cancelled" to TextHint
        else -> status to TextMuted
    }
    StatusBadge(label = label, color = color)
}

@Composable
fun TicketStatusBadge(status: String) {
    val (label, color) = when (status) {
        TicketStatuses.OPEN -> "Open" to WarningAmber
        TicketStatuses.IN_PROGRESS -> "In Progress" to AccentCyan
        TicketStatuses.RESOLVED -> "Resolved" to SuccessGreen
        TicketStatuses.CLOSED -> "Closed" to TextHint
        else -> status to TextMuted
    }
    StatusBadge(label = label, color = color)
}

@Composable
fun ApprovalStatusBadge(status: String) {
    val (label, color) = when (status) {
        ApprovalStatuses.APPROVED -> "Approved" to SuccessGreen
        ApprovalStatuses.REJECTED -> "Rejected" to DangerRed
        else -> "Pending Approval" to WarningAmber
    }
    StatusBadge(label = label, color = color)
}

@Composable
fun StatTile(
    title: String,
    value: String,
    accentColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    NocCard(
        modifier = modifier,
        containerColor = CardDarkAlt,
        borderColor = accentColor.copy(alpha = 0.35f)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = TextHint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = TextWhite,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SearchFilterBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    testTag: String = "search_input"
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(placeholder, color = TextHint) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = AccentCyan) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Close, contentDescription = "Clear search", tint = TextHint)
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = nocFieldColors(),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = TextWhite,
            fontWeight = FontWeight.Bold
        )
        if (actionLabel != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(actionLabel, color = AccentCyan)
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    NocCard(containerColor = CardDarkAlt) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = AccentCyan.copy(alpha = 0.7f),
                modifier = Modifier.size(40.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, color = TextWhite, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextHint)
        }
    }
}

@Composable
fun nocFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AccentCyan,
    unfocusedBorderColor = BorderSlate,
    focusedTextColor = TextWhite,
    unfocusedTextColor = TextWhite,
    focusedLabelColor = AccentCyan,
    unfocusedLabelColor = TextHint,
    cursorColor = AccentCyan,
    focusedContainerColor = SurfaceDark,
    unfocusedContainerColor = SurfaceDark
)

@Composable
fun QrisPaymentDialog(
    invoice: InvoiceEntity,
    customerName: String,
    settings: AppSettingsState,
    onDismiss: () -> Unit,
    onConfirmPaid: () -> Unit
) {
    val totalWithUnique = invoice.amount + invoice.qrisUniqueCode
    val payload = remember(invoice.id, settings.qrisMerchantName) {
        BillingEngine.buildQrisPayload(invoice.invoiceNo, totalWithUnique, settings.qrisMerchantName)
    }
    val qrBitmap = remember(payload) { BillingEngine.generateQrBitmap(payload, 512) }
    val clipboard = LocalClipboardManager.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.QrCode2, contentDescription = null, tint = AccentCyan)
                Spacer(Modifier.width(8.dp))
                Text("QRIS Payment", color = TextWhite, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(settings.qrisMerchantName, style = MaterialTheme.typography.labelLarge, color = AccentCyan)
                Text("$customerName • ${invoice.invoiceNo}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                Spacer(Modifier.height(12.dp))
                if (qrBitmap != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White,
                        modifier = Modifier.padding(4.dp)
                    ) {
                        Image(
                            bitmap = qrBitmap,
                            contentDescription = "QRIS payment QR code",
                            modifier = Modifier
                                .size(210.dp)
                                .padding(10.dp)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Base Invoice", style = MaterialTheme.typography.bodySmall, color = TextHint)
                    Text(BillingEngine.formatRupiah(invoice.amount), style = MaterialTheme.typography.bodySmall, color = TextWhite)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Unique Code", style = MaterialTheme.typography.bodySmall, color = TextHint)
                    Text("+${invoice.qrisUniqueCode}", style = MaterialTheme.typography.bodySmall, color = WarningAmber)
                }
                HorizontalDivider(color = BorderSlate, modifier = Modifier.padding(vertical = 8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total Due", style = MaterialTheme.typography.titleSmall, color = TextWhite, fontWeight = FontWeight.Bold)
                    Text(
                        BillingEngine.formatRupiah(totalWithUnique),
                        style = MaterialTheme.typography.titleMedium,
                        color = SuccessGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { clipboard.setText(AnnotatedString(payload)) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Copy QRIS Payload")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmPaid,
                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                modifier = Modifier.testTag("qris_confirm_pay_button")
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Confirm & Mark Paid", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = TextHint)
            }
        }
    )
}

@Composable
fun ReceiptPreviewDialog(
    receiptText: String,
    printerName: String,
    onDismiss: () -> Unit,
    onPrintTriggered: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Print, contentDescription = null, tint = AccentCyan)
                Spacer(Modifier.width(8.dp))
                Text("Receipt Preview", color = TextWhite, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SurfaceDark,
                    border = BorderStroke(1.dp, BorderSlate),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = receiptText,
                        style = MonoTextStyle,
                        color = TextWhite,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Thermal Printer: $printerName",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextHint
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onPrintTriggered("Receipt queued for $printerName") },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Print Slip")
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = {
                    clipboard.setText(AnnotatedString(receiptText))
                    onPrintTriggered("Receipt copied to clipboard")
                }) {
                    Text("Copy", color = AccentCyan)
                }
                TextButton(onClick = onDismiss) {
                    Text("Close", color = TextHint)
                }
            }
        }
    )
}

@Composable
fun ServerConfigDialog(
    settings: AppSettingsState,
    onTestServer: (String) -> Unit,
    onSavePrinter: (String, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var serverUrl by remember(settings.serverUrl) { mutableStateOf(settings.serverUrl) }
    var printerName by remember(settings.bluetoothPrinterName) { mutableStateOf(settings.bluetoothPrinterName) }
    var paperSize by remember(settings.bluetoothPaperSizeMm) { mutableStateOf(settings.bluetoothPaperSizeMm) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Wifi, contentDescription = null, tint = AccentCyan)
                Spacer(Modifier.width(8.dp))
                Text("Server & Printer Setup", color = TextWhite, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Status: ${settings.lastSyncMessage}",
                    style = MaterialTheme.typography.labelMedium,
                    color = AccentCyan
                )
                OutlinedTextField(
                    value = serverUrl,
                    onValueChange = { serverUrl = it },
                    label = { Text("Billing Server Base URL") },
                    singleLine = true,
                    colors = nocFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("server_url_input")
                )
                OutlinedTextField(
                    value = printerName,
                    onValueChange = { printerName = it },
                    label = { Text("Bluetooth Thermal Printer") },
                    singleLine = true,
                    colors = nocFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(58, 80).forEach { mm ->
                        OutlinedButton(
                            onClick = { paperSize = mm },
                            border = BorderStroke(1.dp, if (paperSize == mm) AccentCyan else BorderSlate),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("${mm}mm Roll", color = if (paperSize == mm) AccentCyan else TextMuted)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSavePrinter(printerName, paperSize)
                    onTestServer(serverUrl)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                modifier = Modifier.testTag("save_server_config_button")
            ) {
                Text("Save & Ping")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextHint)
            }
        }
    )
}

@Composable
fun LogoutConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,
        title = { Text("Sign Out", color = TextWhite, fontWeight = FontWeight.Bold) },
        text = { Text("Are you sure you want to sign out of your active portal session?", color = TextMuted) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                modifier = Modifier.testTag("confirm_logout_button")
            ) {
                Text("Sign Out", color = TextWhite)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextHint)
            }
        }
    )
}
