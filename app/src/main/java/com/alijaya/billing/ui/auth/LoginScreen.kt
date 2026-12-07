package com.alijaya.billing.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.alijaya.billing.R
import com.alijaya.billing.data.local.AppSettingsState
import com.alijaya.billing.data.local.InvoiceEntity
import com.alijaya.billing.data.model.InvoiceStatuses
import com.alijaya.billing.data.model.PortalRole
import com.alijaya.billing.domain.BillingEngine
import com.alijaya.billing.ui.PublicLookupState
import com.alijaya.billing.ui.components.InvoiceStatusBadge
import com.alijaya.billing.ui.components.NocCard
import com.alijaya.billing.ui.components.nocFieldColors
import com.alijaya.billing.ui.theme.AccentCyan
import com.alijaya.billing.ui.theme.BgDark
import com.alijaya.billing.ui.theme.BorderSlate
import com.alijaya.billing.ui.theme.CardDark
import com.alijaya.billing.ui.theme.CardDarkAlt
import com.alijaya.billing.ui.theme.PrimaryBlue
import com.alijaya.billing.ui.theme.PurpleTeam
import com.alijaya.billing.ui.theme.SuccessGreen
import com.alijaya.billing.ui.theme.SurfaceDark
import com.alijaya.billing.ui.theme.TealNetwork
import com.alijaya.billing.ui.theme.TextHint
import com.alijaya.billing.ui.theme.TextMuted
import com.alijaya.billing.ui.theme.TextWhite
import com.alijaya.billing.ui.theme.WarningAmber

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LoginScreen(
    settings: AppSettingsState,
    publicLookup: PublicLookupState,
    isBusy: Boolean,
    onLogin: (PortalRole, String, String) -> Unit,
    onQuickDemoLogin: (PortalRole) -> Unit,
    onSearchPublicBill: (String) -> Unit,
    onClearPublicBill: () -> Unit,
    onOpenQrisPay: (InvoiceEntity) -> Unit,
    onOpenServerConfig: () -> Unit
) {
    var selectedRole by remember { mutableStateOf(PortalRole.CUSTOMER) }
    var identifier by remember { mutableStateOf("081234567890") }
    var password by remember { mutableStateOf("123456") }
    var showPassword by remember { mutableStateOf(false) }
    var showQuickBillDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 560.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero NOC Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(20.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_network_hero_1796648242941),
                        contentDescription = "Fiber optic ISP network banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        BgDark.copy(alpha = 0.35f),
                                        BgDark.copy(alpha = 0.92f)
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_billing_logo_clean),
                            contentDescription = "ISP Billing Logo",
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = settings.ispName,
                                style = MaterialTheme.typography.headlineSmall,
                                color = TextWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = settings.ispTagline,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                                maxLines = 2
                            )
                        }
                        IconButton(
                            onClick = onOpenServerConfig,
                            modifier = Modifier.testTag("server_config_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Server & Printer Settings",
                                tint = AccentCyan
                            )
                        }
                    }
                }

                // Quick Bill Check Button
                OutlinedButton(
                    onClick = { showQuickBillDialog = true },
                    border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("quick_check_bill_button")
                ) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = AccentCyan)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Quick Check Bill & Pay via QRIS",
                        color = AccentCyan,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Login Form Card
                NocCard {
                    Text(
                        text = "Sign In to Portal",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Select your account role or use the 1-tap demo access below.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextHint
                    )
                    Spacer(Modifier.height(10.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        PortalRole.entries.forEach { role ->
                            val selected = selectedRole == role
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedRole = role
                                    identifier = defaultIdentifierFor(role)
                                    password = "123456"
                                },
                                label = { Text(role.shortBadge) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimaryBlue,
                                    selectedLabelColor = TextWhite,
                                    containerColor = SurfaceDark,
                                    labelColor = TextMuted
                                ),
                                modifier = Modifier.testTag("role_chip_${role.id}")
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = identifier,
                        onValueChange = { identifier = it },
                        label = {
                            Text(
                                if (selectedRole == PortalRole.CUSTOMER) "Customer ID / Phone / PPPoE"
                                else "Username or Phone"
                            )
                        },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = AccentCyan) },
                        singleLine = true,
                        colors = nocFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_identifier_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = AccentCyan) },
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (showPassword) "Hide password" else "Show password",
                                    tint = TextHint
                                )
                            }
                        },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        colors = nocFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_password_input")
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = { onLogin(selectedRole, identifier, password) },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("login_submit_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Sign In as ${selectedRole.shortBadge}", fontWeight = FontWeight.Bold)
                    }
                }

                // Instant Demo Portal Switcher
                NocCard(containerColor = CardDarkAlt) {
                    Text(
                        text = "Instant Role Access (Local Demo)",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Preview any portal immediately with pre-seeded fiber ISP records.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextHint
                    )
                    Spacer(Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            DemoRoleCard(
                                title = "Customer",
                                subtitle = "Bills, ONT, Tickets",
                                icon = Icons.Default.Person,
                                accent = AccentCyan,
                                modifier = Modifier.weight(1f).testTag("demo_login_customer"),
                                onClick = { onQuickDemoLogin(PortalRole.CUSTOMER) }
                            )
                            DemoRoleCard(
                                title = "Agent",
                                subtitle = "Vouchers & PPOB",
                                icon = Icons.Default.Storefront,
                                accent = SuccessGreen,
                                modifier = Modifier.weight(1f).testTag("demo_login_agent"),
                                onClick = { onQuickDemoLogin(PortalRole.AGENT) }
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            DemoRoleCard(
                                title = "Collector",
                                subtitle = "Field Collections",
                                icon = Icons.Default.Payments,
                                accent = WarningAmber,
                                modifier = Modifier.weight(1f).testTag("demo_login_collector"),
                                onClick = { onQuickDemoLogin(PortalRole.COLLECTOR) }
                            )
                            DemoRoleCard(
                                title = "Technician",
                                subtitle = "SPK, OLT, MikroTik",
                                icon = Icons.Default.Build,
                                accent = TealNetwork,
                                modifier = Modifier.weight(1f).testTag("demo_login_tech"),
                                onClick = { onQuickDemoLogin(PortalRole.TECH) }
                            )
                        }
                        DemoRoleCard(
                            title = "Admin & Cashier Console",
                            subtitle = "Full Billing, Customers, Network, Finance & Settings",
                            icon = Icons.Default.AdminPanelSettings,
                            accent = PurpleTeam,
                            modifier = Modifier.fillMaxWidth().testTag("demo_login_admin"),
                            onClick = { onQuickDemoLogin(PortalRole.ADMIN) }
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showQuickBillDialog) {
        PublicQuickBillDialog(
            state = publicLookup,
            onSearch = onSearchPublicBill,
            onPayQris = onOpenQrisPay,
            onDismiss = {
                onClearPublicBill()
                showQuickBillDialog = false
            }
        )
    }
}

private fun defaultIdentifierFor(role: PortalRole): String = when (role) {
    PortalRole.CUSTOMER -> "081234567890"
    PortalRole.AGENT -> "agent_rina"
    PortalRole.COLLECTOR -> "collector_andi"
    PortalRole.TECH -> "tech_fajar"
    PortalRole.ADMIN -> "admin"
}

@Composable
private fun DemoRoleCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        color = SurfaceDark,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(title, style = MaterialTheme.typography.labelLarge, color = TextWhite, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextHint)
            }
        }
    }
}

@Composable
private fun PublicQuickBillDialog(
    state: PublicLookupState,
    onSearch: (String) -> Unit,
    onPayQris: (InvoiceEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf(state.query.ifBlank { "ALJ-0001" }) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,
        title = {
            Text("Quick Check Bill", color = TextWhite, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Enter Customer ID (e.g. ALJ-0001), phone number, or name.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextHint
                )
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Customer ID / Phone") },
                    singleLine = true,
                    colors = nocFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { onSearch(query) },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Check Unpaid Bills")
                }

                if (state.searched) {
                    HorizontalDivider(color = BorderSlate)
                    val cust = state.customer
                    if (cust == null) {
                        Text("No matching customer found.", color = WarningAmber)
                    } else {
                        Text(
                            "${cust.name} (${cust.noPelanggan})",
                            style = MaterialTheme.typography.titleSmall,
                            color = AccentCyan,
                            fontWeight = FontWeight.Bold
                        )
                        val pending = state.invoices.filter { it.status == InvoiceStatuses.PENDING }
                        if (pending.isEmpty()) {
                            Text("All invoices are paid!", color = SuccessGreen)
                        } else {
                            pending.forEach { inv ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = SurfaceDark,
                                    border = BorderStroke(1.dp, BorderSlate)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(inv.invoiceNo, style = MaterialTheme.typography.labelLarge, color = TextWhite)
                                            Text(
                                                "${BillingEngine.monthLabel(inv.periodMonth, inv.periodYear)} • ${BillingEngine.formatRupiah(inv.amount)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = WarningAmber
                                            )
                                            InvoiceStatusBadge(inv.status)
                                        }
                                        Button(
                                            onClick = { onPayQris(inv) },
                                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                                        ) {
                                            Text("Pay QRIS", color = Color.Black, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = TextHint)
            }
        }
    )
}
