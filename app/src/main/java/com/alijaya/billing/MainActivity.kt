package com.alijaya.billing

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.SettingsEthernet
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.alijaya.billing.data.model.PortalRole
import com.alijaya.billing.ui.AppUiState
import com.alijaya.billing.ui.BillingViewModel
import com.alijaya.billing.ui.admin.AdminBillingTab
import com.alijaya.billing.ui.admin.AdminCustomersTab
import com.alijaya.billing.ui.admin.AdminHomeTab
import com.alijaya.billing.ui.admin.AdminMenuHubTab
import com.alijaya.billing.ui.admin.AdminModule
import com.alijaya.billing.ui.admin.AdminModuleContainer
import com.alijaya.billing.ui.agent.AgentBillingTab
import com.alijaya.billing.ui.agent.AgentHistoryTab
import com.alijaya.billing.ui.agent.AgentHomeTab
import com.alijaya.billing.ui.agent.AgentPpobTab
import com.alijaya.billing.ui.agent.AgentProfileTab
import com.alijaya.billing.ui.auth.LoginScreen
import com.alijaya.billing.ui.collector.CollectorBillingTab
import com.alijaya.billing.ui.collector.CollectorHistoryTab
import com.alijaya.billing.ui.collector.CollectorProfileTab
import com.alijaya.billing.ui.collector.CollectorRouteTab
import com.alijaya.billing.ui.components.IspTopBar
import com.alijaya.billing.ui.components.LogoutConfirmDialog
import com.alijaya.billing.ui.components.QrisPaymentDialog
import com.alijaya.billing.ui.components.ReceiptPreviewDialog
import com.alijaya.billing.ui.components.ServerConfigDialog
import com.alijaya.billing.ui.customer.CustomerHomeTab
import com.alijaya.billing.ui.customer.CustomerInvoicesTab
import com.alijaya.billing.ui.customer.CustomerPpobTab
import com.alijaya.billing.ui.customer.CustomerProfileTab
import com.alijaya.billing.ui.customer.CustomerTicketsTab
import com.alijaya.billing.ui.tech.TechFiberTab
import com.alijaya.billing.ui.tech.TechMikrotikTab
import com.alijaya.billing.ui.tech.TechProfileTab
import com.alijaya.billing.ui.tech.TechTasksTab
import com.alijaya.billing.ui.theme.AccentCyan
import com.alijaya.billing.ui.theme.BgDark
import com.alijaya.billing.ui.theme.BillingTheme
import com.alijaya.billing.ui.theme.PrimaryBlue
import com.alijaya.billing.ui.theme.SurfaceDark
import com.alijaya.billing.ui.theme.TextHint
import com.alijaya.billing.ui.theme.TextWhite
import kotlinx.serialization.Serializable

@Serializable
object LoginRoute

@Serializable
object PortalRoute

private data class PortalNavTab(
    val id: String,
    val label: String,
    val icon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BillingTheme {
                BillingAppRoot()
            }
        }
    }
}

@Composable
fun BillingAppRoot(viewModel: BillingViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarMsg by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val receiptText by viewModel.receiptText.collectAsStateWithLifecycle()
    val qrisInvoice by viewModel.qrisInvoice.collectAsStateWithLifecycle()
    val publicLookup by viewModel.publicLookup.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    var showServerDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(snackbarMsg) {
        snackbarMsg?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    LaunchedEffect(uiState.session.isLoggedIn) {
        val currentRoute = navController.currentBackStackEntry?.destination?.route
        if (uiState.session.isLoggedIn && currentRoute?.contains("PortalRoute") != true) {
            navController.navigate(PortalRoute) {
                popUpTo(LoginRoute) { inclusive = true }
            }
        } else if (!uiState.session.isLoggedIn && currentRoute?.contains("LoginRoute") != true) {
            navController.navigate(LoginRoute) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    Scaffold(
        containerColor = BgDark,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { outerPadding ->
        NavHost(
            navController = navController,
            startDestination = if (uiState.session.isLoggedIn) PortalRoute else LoginRoute,
            modifier = Modifier
                .fillMaxSize()
                .padding(outerPadding)
        ) {
            composable<LoginRoute> {
                LoginScreen(
                    settings = uiState.settings,
                    publicLookup = publicLookup,
                    isBusy = isBusy,
                    onLogin = viewModel::login,
                    onQuickDemoLogin = viewModel::quickDemoLogin,
                    onSearchPublicBill = viewModel::searchPublicBill,
                    onClearPublicBill = viewModel::clearPublicLookup,
                    onOpenQrisPay = viewModel::openQrisPayment,
                    onOpenServerConfig = { showServerDialog = true }
                )
            }

            composable<PortalRoute> {
                PortalContainer(
                    uiState = uiState,
                    viewModel = viewModel,
                    onOpenServerConfig = { showServerDialog = true },
                    onOpenLogoutConfirm = { showLogoutDialog = true }
                )
            }
        }
    }

    qrisInvoice?.let { inv ->
        val custName = uiState.customerFor(inv.customerId)?.name ?: "Customer"
        QrisPaymentDialog(
            invoice = inv,
            customerName = custName,
            settings = uiState.settings,
            onDismiss = viewModel::closeQrisPayment,
            onConfirmPaid = { viewModel.payInvoice(inv.id, method = "qris", gateway = "qris_instant") }
        )
    }

    receiptText?.let { text ->
        ReceiptPreviewDialog(
            receiptText = text,
            printerName = uiState.settings.bluetoothPrinterName,
            onDismiss = viewModel::closeReceipt,
            onPrintTriggered = { msg -> viewModel.showMessage(msg) }
        )
    }

    if (showServerDialog) {
        ServerConfigDialog(
            settings = uiState.settings,
            onTestServer = viewModel::testServerConnection,
            onSavePrinter = { name, size ->
                viewModel.updateSettings(
                    uiState.settings.copy(bluetoothPrinterName = name, bluetoothPaperSizeMm = size)
                )
            },
            onDismiss = { showServerDialog = false }
        )
    }

    if (showLogoutDialog) {
        LogoutConfirmDialog(
            onConfirm = {
                showLogoutDialog = false
                viewModel.logout()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }
}

@Composable
private fun PortalContainer(
    uiState: AppUiState,
    viewModel: BillingViewModel,
    onOpenServerConfig: () -> Unit,
    onOpenLogoutConfirm: () -> Unit
) {
    val role = uiState.session.role
    val tabs = remember(role) { tabsForRole(role) }
    var selectedTab by rememberSaveable(role.id) { mutableIntStateOf(0) }
    var activeAdminModule by rememberSaveable(role.id) { mutableStateOf<AdminModule?>(null) }

    if (selectedTab >= tabs.size) selectedTab = 0

    if (role == PortalRole.ADMIN && activeAdminModule != null) {
        AdminModuleContainer(
            module = activeAdminModule!!,
            uiState = uiState,
            viewModel = viewModel,
            onBack = { activeAdminModule = null }
        )
        return
    }

    BackHandler(enabled = selectedTab != 0) {
        selectedTab = 0
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(BgDark)) {
        val useRail = maxWidth >= 720.dp

        if (useRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = SurfaceDark,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    tabs.forEachIndexed { idx, tab ->
                        NavigationRailItem(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = AccentCyan,
                                selectedTextColor = AccentCyan,
                                indicatorColor = PrimaryBlue.copy(alpha = 0.25f),
                                unselectedIconColor = TextHint,
                                unselectedTextColor = TextHint
                            ),
                            modifier = Modifier.testTag("nav_tab_${tab.id}")
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    IspTopBar(
                        title = uiState.settings.ispName,
                        subtitle = "${uiState.session.userName} • ${role.displayName}",
                        roleBadge = role.shortBadge,
                        onSettingsClick = onOpenServerConfig,
                        onLogoutClick = onOpenLogoutConfirm
                    )
                    Column(modifier = Modifier.weight(1f).widthIn(max = 900.dp)) {
                        PortalTabBody(
                            role = role,
                            tabId = tabs[selectedTab].id,
                            uiState = uiState,
                            viewModel = viewModel,
                            onSwitchTab = { id ->
                                val idx = tabs.indexOfFirst { it.id == id }
                                if (idx >= 0) selectedTab = idx
                            },
                            onOpenAdminModule = { activeAdminModule = it },
                            onOpenSettings = onOpenServerConfig,
                            onLogout = onOpenLogoutConfirm
                        )
                    }
                }
            }
        } else {
            Scaffold(
                containerColor = BgDark,
                topBar = {
                    IspTopBar(
                        title = uiState.settings.ispName,
                        subtitle = "${uiState.session.userName} • ${role.displayName}",
                        roleBadge = role.shortBadge,
                        onSettingsClick = onOpenServerConfig,
                        onLogoutClick = onOpenLogoutConfirm
                    )
                },
                bottomBar = {
                    NavigationBar(containerColor = SurfaceDark) {
                        tabs.forEachIndexed { idx, tab ->
                            NavigationBarItem(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = {
                                    Text(
                                        tab.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = TextWhite,
                                    selectedTextColor = AccentCyan,
                                    indicatorColor = PrimaryBlue,
                                    unselectedIconColor = TextHint,
                                    unselectedTextColor = TextHint
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.id}")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    PortalTabBody(
                        role = role,
                        tabId = tabs[selectedTab].id,
                        uiState = uiState,
                        viewModel = viewModel,
                        onSwitchTab = { id ->
                            val idx = tabs.indexOfFirst { it.id == id }
                            if (idx >= 0) selectedTab = idx
                        },
                        onOpenAdminModule = { activeAdminModule = it },
                        onOpenSettings = onOpenServerConfig,
                        onLogout = onOpenLogoutConfirm
                    )
                }
            }
        }
    }
}

@Composable
private fun PortalTabBody(
    role: PortalRole,
    tabId: String,
    uiState: AppUiState,
    viewModel: BillingViewModel,
    onSwitchTab: (String) -> Unit,
    onOpenAdminModule: (AdminModule) -> Unit,
    onOpenSettings: () -> Unit,
    onLogout: () -> Unit
) {
    when (role) {
        PortalRole.CUSTOMER -> when (tabId) {
            "home" -> CustomerHomeTab(
                uiState = uiState,
                onPayInvoiceQris = viewModel::openQrisPayment,
                onOpenInvoicesTab = { onSwitchTab("invoices") },
                onOpenPpobTab = { onSwitchTab("ppob") },
                onOpenTicketsTab = { onSwitchTab("tickets") },
                onUpdateWifi = viewModel::updateWifiSettings,
                onRebootOnt = viewModel::rebootOnt,
                onLatencyCheck = viewModel::showMessage
            )
            "invoices" -> CustomerInvoicesTab(
                uiState = uiState,
                onPayQris = viewModel::openQrisPayment,
                onViewReceipt = viewModel::openReceipt
            )
            "ppob" -> CustomerPpobTab(
                uiState = uiState,
                onTopUpBalance = viewModel::topUpCustomerBalance,
                onBuyPpob = viewModel::buyCustomerPpob
            )
            "tickets" -> CustomerTicketsTab(
                uiState = uiState,
                onCreateTicket = viewModel::createTicket
            )
            else -> CustomerProfileTab(
                uiState = uiState,
                onOpenSettings = onOpenSettings,
                onLogout = onLogout
            )
        }

        PortalRole.AGENT -> when (tabId) {
            "home" -> AgentHomeTab(
                uiState = uiState,
                onSellVoucher = viewModel::sellAgentVoucher,
                onTopUpAgent = viewModel::topUpAgentBalance
            )
            "ppob" -> AgentPpobTab(
                uiState = uiState,
                onBuyPpob = viewModel::buyAgentPpob
            )
            "billing" -> AgentBillingTab(
                uiState = uiState,
                onPayCustomerBill = viewModel::payCustomerBillByAgent
            )
            "history" -> AgentHistoryTab(
                uiState = uiState,
                onOpenReceipt = viewModel::openReceipt
            )
            else -> AgentProfileTab(
                uiState = uiState,
                onOpenSettings = onOpenSettings,
                onLogout = onLogout
            )
        }

        PortalRole.COLLECTOR -> when (tabId) {
            "billing" -> CollectorBillingTab(
                uiState = uiState,
                onSubmitCollection = viewModel::submitCollectorPayment
            )
            "history" -> CollectorHistoryTab(uiState = uiState)
            "map" -> CollectorRouteTab(uiState = uiState)
            else -> CollectorProfileTab(
                uiState = uiState,
                onOpenSettings = onOpenSettings,
                onLogout = onLogout
            )
        }

        PortalRole.TECH -> when (tabId) {
            "tasks" -> TechTasksTab(
                uiState = uiState,
                onTakeTicket = viewModel::takeTicket,
                onResolveTicket = viewModel::resolveTicket,
                onCreateCustomer = viewModel::saveCustomer
            )
            "mikrotik" -> TechMikrotikTab(
                uiState = uiState,
                onToggleStatus = viewModel::updateCustomerStatus,
                onRebootOnt = viewModel::rebootOnt
            )
            "fiber" -> TechFiberTab(
                uiState = uiState,
                onSaveOdp = viewModel::saveOdp
            )
            else -> TechProfileTab(
                uiState = uiState,
                onCheckIn = viewModel::checkInTechnician,
                onOpenSettings = onOpenSettings,
                onLogout = onLogout
            )
        }

        PortalRole.ADMIN -> when (tabId) {
            "home" -> AdminHomeTab(
                uiState = uiState,
                onOpenCustomers = { onSwitchTab("customers") },
                onOpenBilling = { onSwitchTab("billing") },
                onOpenModule = onOpenAdminModule
            )
            "customers" -> AdminCustomersTab(
                uiState = uiState,
                onSaveCustomer = viewModel::saveCustomer,
                onDeleteCustomer = viewModel::deleteCustomer,
                onUpdateStatus = viewModel::updateCustomerStatus,
                onResetPromo = viewModel::resetCustomerPromo,
                onTopUpCustomer = viewModel::topUpCustomerBalance
            )
            "billing" -> AdminBillingTab(
                uiState = uiState,
                onGenerateBulk = viewModel::generateMonthlyInvoices,
                onPayCash = { id -> viewModel.payInvoice(id, method = "cash", gateway = "cashier") },
                onPayQris = viewModel::openQrisPayment,
                onUnpay = viewModel::unpayInvoice,
                onViewReceipt = viewModel::openReceipt
            )
            else -> AdminMenuHubTab(
                uiState = uiState,
                onOpenModule = onOpenAdminModule,
                onLogout = onLogout
            )
        }
    }
}

private fun tabsForRole(role: PortalRole): List<PortalNavTab> = when (role) {
    PortalRole.CUSTOMER -> listOf(
        PortalNavTab("home", "Home", Icons.Default.Home),
        PortalNavTab("invoices", "Bills", Icons.Default.ReceiptLong),
        PortalNavTab("ppob", "PPOB", Icons.Default.AccountBalanceWallet),
        PortalNavTab("tickets", "Support", Icons.Default.SupportAgent),
        PortalNavTab("profile", "Profile", Icons.Default.Person)
    )
    PortalRole.AGENT -> listOf(
        PortalNavTab("home", "Vouchers", Icons.Default.Home),
        PortalNavTab("ppob", "PPOB", Icons.Default.PhoneAndroid),
        PortalNavTab("billing", "Bills", Icons.Default.Payments),
        PortalNavTab("history", "History", Icons.Default.History),
        PortalNavTab("profile", "Profile", Icons.Default.Person)
    )
    PortalRole.COLLECTOR -> listOf(
        PortalNavTab("billing", "Collect", Icons.Default.Payments),
        PortalNavTab("history", "Ledger", Icons.Default.History),
        PortalNavTab("map", "Route", Icons.Default.Map),
        PortalNavTab("profile", "Profile", Icons.Default.Person)
    )
    PortalRole.TECH -> listOf(
        PortalNavTab("tasks", "SPK", Icons.Default.Build),
        PortalNavTab("mikrotik", "MikroTik", Icons.Default.Router),
        PortalNavTab("fiber", "OLT/Map", Icons.Default.SettingsEthernet),
        PortalNavTab("profile", "Profile", Icons.Default.Person)
    )
    PortalRole.ADMIN -> listOf(
        PortalNavTab("home", "Dashboard", Icons.Default.Dashboard),
        PortalNavTab("customers", "Clients", Icons.Default.People),
        PortalNavTab("billing", "Billing", Icons.Default.ReceiptLong),
        PortalNavTab("menus", "Modules", Icons.Default.Apps)
    )
}
