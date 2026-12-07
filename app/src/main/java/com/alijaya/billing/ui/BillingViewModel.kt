package com.alijaya.billing.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.alijaya.billing.BillingApplication
import com.alijaya.billing.data.local.AgentEntity
import com.alijaya.billing.data.local.AgentTransactionEntity
import com.alijaya.billing.data.local.AppSettingsState
import com.alijaya.billing.data.local.AuditLogEntity
import com.alijaya.billing.data.local.CollectorEntity
import com.alijaya.billing.data.local.CollectorPaymentEntity
import com.alijaya.billing.data.local.CustomerEntity
import com.alijaya.billing.data.local.FinanceRecordEntity
import com.alijaya.billing.data.local.InventoryItemEntity
import com.alijaya.billing.data.local.InvoiceEntity
import com.alijaya.billing.data.local.OdpEntity
import com.alijaya.billing.data.local.OltEntity
import com.alijaya.billing.data.local.PackageEntity
import com.alijaya.billing.data.local.PpobProductEntity
import com.alijaya.billing.data.local.RouterEntity
import com.alijaya.billing.data.local.SessionState
import com.alijaya.billing.data.local.TechnicianEntity
import com.alijaya.billing.data.local.TicketEntity
import com.alijaya.billing.data.local.VoucherBatchEntity
import com.alijaya.billing.data.local.VoucherEntity
import com.alijaya.billing.data.model.PortalRole
import com.alijaya.billing.data.repository.ActionOutcome
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AppUiState(
    val session: SessionState = SessionState(),
    val settings: AppSettingsState = AppSettingsState(),
    val packages: List<PackageEntity> = emptyList(),
    val customers: List<CustomerEntity> = emptyList(),
    val invoices: List<InvoiceEntity> = emptyList(),
    val voucherBatches: List<VoucherBatchEntity> = emptyList(),
    val vouchers: List<VoucherEntity> = emptyList(),
    val tickets: List<TicketEntity> = emptyList(),
    val routers: List<RouterEntity> = emptyList(),
    val olts: List<OltEntity> = emptyList(),
    val odps: List<OdpEntity> = emptyList(),
    val agents: List<AgentEntity> = emptyList(),
    val collectors: List<CollectorEntity> = emptyList(),
    val technicians: List<TechnicianEntity> = emptyList(),
    val collectorPayments: List<CollectorPaymentEntity> = emptyList(),
    val agentTransactions: List<AgentTransactionEntity> = emptyList(),
    val inventory: List<InventoryItemEntity> = emptyList(),
    val financeRecords: List<FinanceRecordEntity> = emptyList(),
    val auditLogs: List<AuditLogEntity> = emptyList(),
    val ppobProducts: List<PpobProductEntity> = emptyList()
) {
    val activeCustomer: CustomerEntity?
        get() = customers.firstOrNull { it.id == session.entityId } ?: customers.firstOrNull()

    val activeAgent: AgentEntity?
        get() = agents.firstOrNull { it.id == session.entityId } ?: agents.firstOrNull()

    val activeCollector: CollectorEntity?
        get() = collectors.firstOrNull { it.id == session.entityId } ?: collectors.firstOrNull()

    val activeTechnician: TechnicianEntity?
        get() = technicians.firstOrNull { it.id == session.entityId } ?: technicians.firstOrNull()

    fun packageFor(packageId: Int): PackageEntity? = packages.firstOrNull { it.id == packageId }
    fun customerFor(customerId: Int): CustomerEntity? = customers.firstOrNull { it.id == customerId }
    fun odpFor(odpId: Int): OdpEntity? = odps.firstOrNull { it.id == odpId }
}

data class PublicLookupState(
    val query: String = "",
    val searched: Boolean = false,
    val customer: CustomerEntity? = null,
    val invoices: List<InvoiceEntity> = emptyList()
)

class BillingViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = (application as BillingApplication).repository

    private val coreDataFlow = combine(
        repo.sessionFlow,
        repo.settingsFlow,
        repo.packagesFlow,
        repo.customersFlow,
        repo.invoicesFlow
    ) { session, settings, packages, customers, invoices ->
        CoreGroup(session, settings, packages, customers, invoices)
    }

    private val networkAndVoucherFlow = combine(
        repo.voucherBatchesFlow,
        repo.vouchersFlow,
        repo.ticketsFlow,
        repo.routersFlow,
        repo.oltsFlow
    ) { batches, vouchers, tickets, routers, olts ->
        NetworkGroup(batches, vouchers, tickets, routers, olts)
    }

    private val teamFlow = combine(
        repo.odpsFlow,
        repo.agentsFlow,
        repo.collectorsFlow,
        repo.techniciansFlow,
        repo.collectorPaymentsFlow
    ) { odps, agents, collectors, techs, colPayments ->
        TeamGroup(odps, agents, collectors, techs, colPayments)
    }

    private val opsFlow = combine(
        repo.agentTransactionsFlow,
        repo.inventoryFlow,
        repo.financeRecordsFlow,
        repo.auditLogsFlow,
        repo.ppobProductsFlow
    ) { agentTx, inventory, finance, audits, ppob ->
        OpsGroup(agentTx, inventory, finance, audits, ppob)
    }

    val uiState: StateFlow<AppUiState> = combine(
        coreDataFlow,
        networkAndVoucherFlow,
        teamFlow,
        opsFlow
    ) { core, net, team, ops ->
        AppUiState(
            session = core.session,
            settings = core.settings,
            packages = core.packages,
            customers = core.customers,
            invoices = core.invoices,
            voucherBatches = net.batches,
            vouchers = net.vouchers,
            tickets = net.tickets,
            routers = net.routers,
            olts = net.olts,
            odps = team.odps,
            agents = team.agents,
            collectors = team.collectors,
            technicians = team.techs,
            collectorPayments = team.colPayments,
            agentTransactions = ops.agentTx,
            inventory = ops.inventory,
            financeRecords = ops.finance,
            auditLogs = ops.audits,
            ppobProducts = ops.ppob
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppUiState())

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _receiptText = MutableStateFlow<String?>(null)
    val receiptText: StateFlow<String?> = _receiptText.asStateFlow()

    private val _qrisInvoice = MutableStateFlow<InvoiceEntity?>(null)
    val qrisInvoice: StateFlow<InvoiceEntity?> = _qrisInvoice.asStateFlow()

    private val _publicLookup = MutableStateFlow(PublicLookupState())
    val publicLookup: StateFlow<PublicLookupState> = _publicLookup.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun openReceipt(text: String) {
        _receiptText.value = text
    }

    fun closeReceipt() {
        _receiptText.value = null
    }

    fun openQrisPayment(invoice: InvoiceEntity) {
        _qrisInvoice.value = invoice
    }

    fun closeQrisPayment() {
        _qrisInvoice.value = null
    }

    private fun handleOutcome(outcome: ActionOutcome) {
        _snackbarMessage.value = outcome.message
        if (outcome.receiptText != null) {
            _receiptText.value = outcome.receiptText
        }
    }

    fun login(role: PortalRole, identifier: String, password: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val outcome = repo.login(role, identifier, password)
            _isBusy.value = false
            handleOutcome(outcome)
        }
    }

    fun quickDemoLogin(role: PortalRole) {
        viewModelScope.launch {
            _isBusy.value = true
            val outcome = repo.quickDemoLogin(role)
            _isBusy.value = false
            handleOutcome(outcome)
        }
    }

    fun logout() {
        viewModelScope.launch {
            repo.logout()
            _snackbarMessage.value = "Signed out successfully"
        }
    }

    fun testServerConnection(url: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val outcome = repo.testAndSaveServerUrl(url)
            _isBusy.value = false
            handleOutcome(outcome)
        }
    }

    fun searchPublicBill(query: String) {
        viewModelScope.launch {
            val (customer, invoices) = repo.lookupPublicCustomerInvoices(query)
            _publicLookup.value = PublicLookupState(
                query = query,
                searched = true,
                customer = customer,
                invoices = invoices
            )
            if (customer == null) {
                _snackbarMessage.value = "No customer found for '$query'"
            }
        }
    }

    fun clearPublicLookup() {
        _publicLookup.value = PublicLookupState()
    }

    fun payInvoice(invoiceId: Int, method: String = "qris", gateway: String = "qris_instant") {
        viewModelScope.launch {
            val sess = uiState.value.session
            val actor = if (sess.isLoggedIn) sess.userName else "Quick QRIS Guest"
            val role = if (sess.isLoggedIn) sess.role.id else "public"
            val outcome = repo.payInvoice(invoiceId, method, actor, gateway, role)
            _qrisInvoice.value = null
            handleOutcome(outcome)
            val currentLookup = _publicLookup.value
            if (currentLookup.searched && currentLookup.query.isNotBlank()) {
                val (cust, invs) = repo.lookupPublicCustomerInvoices(currentLookup.query)
                _publicLookup.value = currentLookup.copy(customer = cust, invoices = invs)
            }
        }
    }

    fun unpayInvoice(invoiceId: Int) {
        viewModelScope.launch {
            handleOutcome(repo.unpayInvoice(invoiceId, uiState.value.session.userName))
        }
    }

    fun topUpCustomerBalance(customerId: Int, amount: Long) {
        viewModelScope.launch {
            handleOutcome(repo.topUpCustomerBalance(customerId, amount, uiState.value.session.userName))
        }
    }

    fun buyCustomerPpob(product: PpobProductEntity, targetNumber: String) {
        val custId = uiState.value.activeCustomer?.id ?: return
        viewModelScope.launch {
            handleOutcome(repo.buyCustomerPpob(custId, product, targetNumber))
        }
    }

    fun updateWifiSettings(ssid: String, password: String) {
        val custId = uiState.value.activeCustomer?.id ?: return
        viewModelScope.launch {
            handleOutcome(repo.updateWifiSettings(custId, ssid, password))
        }
    }

    fun rebootOnt(customerId: Int) {
        viewModelScope.launch {
            handleOutcome(repo.rebootOnt(customerId, uiState.value.session.userName))
        }
    }

    fun createTicket(subject: String, message: String, priority: String, category: String) {
        val custId = uiState.value.activeCustomer?.id ?: return
        viewModelScope.launch {
            handleOutcome(repo.createTicket(custId, subject, message, priority, category))
        }
    }

    // Agent
    fun sellAgentVoucher(batchId: Int, buyerPhone: String) {
        val agentId = uiState.value.activeAgent?.id ?: return
        viewModelScope.launch {
            handleOutcome(repo.sellAgentVoucher(agentId, batchId, buyerPhone))
        }
    }

    fun buyAgentPpob(product: PpobProductEntity, targetNumber: String) {
        val agentId = uiState.value.activeAgent?.id ?: return
        viewModelScope.launch {
            handleOutcome(repo.buyAgentPpob(agentId, product, targetNumber))
        }
    }

    fun payCustomerBillByAgent(invoiceId: Int) {
        val agentId = uiState.value.activeAgent?.id ?: return
        viewModelScope.launch {
            handleOutcome(repo.payCustomerBillByAgent(agentId, invoiceId))
        }
    }

    fun topUpAgentBalance(agentId: Int, amount: Long) {
        viewModelScope.launch {
            handleOutcome(repo.topUpAgentBalance(agentId, amount, uiState.value.session.userName))
        }
    }

    // Collector
    fun submitCollectorPayment(invoiceId: Int, note: String) {
        val colId = uiState.value.activeCollector?.id ?: return
        val autoApprove = uiState.value.settings.collectorAutoApprove
        viewModelScope.launch {
            handleOutcome(repo.submitCollectorPayment(colId, invoiceId, note, autoApprove))
        }
    }

    fun reviewCollectorPayment(paymentId: Int, approve: Boolean) {
        viewModelScope.launch {
            handleOutcome(repo.reviewCollectorPayment(paymentId, approve, uiState.value.session.userName))
        }
    }

    // Technician
    fun takeTicket(ticketId: Int) {
        val techId = uiState.value.activeTechnician?.id ?: 1
        viewModelScope.launch {
            handleOutcome(repo.takeTicket(ticketId, techId))
        }
    }

    fun resolveTicket(ticketId: Int, notes: String) {
        val sess = uiState.value.session
        viewModelScope.launch {
            handleOutcome(repo.resolveTicket(ticketId, notes, sess.userName, sess.role.id))
        }
    }

    fun checkInTechnician() {
        val techId = uiState.value.activeTechnician?.id ?: 1
        viewModelScope.launch {
            handleOutcome(repo.checkInTechnician(techId))
        }
    }

    // Customer & Billing Admin
    fun saveCustomer(customer: CustomerEntity) {
        val sess = uiState.value.session
        viewModelScope.launch {
            handleOutcome(repo.saveCustomer(customer, sess.userName, sess.role.id))
        }
    }

    fun deleteCustomer(customer: CustomerEntity) {
        viewModelScope.launch {
            handleOutcome(repo.deleteCustomer(customer, uiState.value.session.userName))
        }
    }

    fun updateCustomerStatus(customerId: Int, newStatus: String) {
        val sess = uiState.value.session
        viewModelScope.launch {
            handleOutcome(repo.updateCustomerStatus(customerId, newStatus, sess.userName, sess.role.id))
        }
    }

    fun resetCustomerPromo(customerId: Int) {
        viewModelScope.launch {
            handleOutcome(repo.resetCustomerPromo(customerId, uiState.value.session.userName))
        }
    }

    fun generateMonthlyInvoices(month: Int, year: Int) {
        viewModelScope.launch {
            handleOutcome(repo.generateMonthlyInvoices(month, year, uiState.value.session.userName))
        }
    }

    fun savePackage(pkg: PackageEntity) {
        viewModelScope.launch {
            handleOutcome(repo.savePackage(pkg, uiState.value.session.userName))
        }
    }

    fun deletePackage(pkg: PackageEntity) {
        viewModelScope.launch {
            handleOutcome(repo.deletePackage(pkg, uiState.value.session.userName))
        }
    }

    fun generateVoucherBatch(
        profileName: String,
        price: Long,
        validity: String,
        count: Int,
        prefix: String,
        loginMode: String
    ) {
        viewModelScope.launch {
            handleOutcome(
                repo.generateVoucherBatch(
                    profileName, price, validity, count, prefix, loginMode, uiState.value.session.userName
                )
            )
        }
    }

    fun deleteVoucher(voucher: VoucherEntity) {
        viewModelScope.launch {
            handleOutcome(repo.deleteVoucher(voucher, uiState.value.session.userName))
        }
    }

    fun saveRouter(router: RouterEntity) {
        viewModelScope.launch {
            handleOutcome(repo.saveRouter(router, uiState.value.session.userName))
        }
    }

    fun deleteRouter(router: RouterEntity) {
        viewModelScope.launch {
            repo.deleteRouter(router, uiState.value.session.userName)
            _snackbarMessage.value = "Router ${router.name} deleted"
        }
    }

    fun saveOlt(olt: OltEntity) {
        viewModelScope.launch {
            handleOutcome(repo.saveOlt(olt, uiState.value.session.userName))
        }
    }

    fun saveOdp(odp: OdpEntity) {
        viewModelScope.launch {
            handleOutcome(repo.saveOdp(odp, uiState.value.session.userName))
        }
    }

    fun saveAgent(agent: AgentEntity) {
        viewModelScope.launch {
            handleOutcome(repo.saveAgent(agent, uiState.value.session.userName))
        }
    }

    fun saveCollector(collector: CollectorEntity) {
        viewModelScope.launch {
            handleOutcome(repo.saveCollector(collector, uiState.value.session.userName))
        }
    }

    fun saveTechnician(tech: TechnicianEntity) {
        viewModelScope.launch {
            handleOutcome(repo.saveTechnician(tech, uiState.value.session.userName))
        }
    }

    fun adjustInventory(item: InventoryItemEntity, delta: Int) {
        viewModelScope.launch {
            handleOutcome(repo.adjustInventory(item, delta, uiState.value.session.userName))
        }
    }

    fun saveInventoryItem(item: InventoryItemEntity) {
        viewModelScope.launch {
            handleOutcome(repo.saveInventoryItem(item, uiState.value.session.userName))
        }
    }

    fun addFinanceRecord(kind: String, category: String, description: String, amount: Long) {
        viewModelScope.launch {
            handleOutcome(repo.addFinanceRecord(kind, category, description, amount, uiState.value.session.userName))
        }
    }

    fun deleteFinanceRecord(record: FinanceRecordEntity) {
        viewModelScope.launch {
            repo.deleteFinanceRecord(record, uiState.value.session.userName)
            _snackbarMessage.value = "Entry deleted"
        }
    }

    fun updateSettings(settings: AppSettingsState) {
        viewModelScope.launch {
            handleOutcome(repo.updateAppSettings(settings, uiState.value.session.userName))
        }
    }

    private data class CoreGroup(
        val session: SessionState,
        val settings: AppSettingsState,
        val packages: List<PackageEntity>,
        val customers: List<CustomerEntity>,
        val invoices: List<InvoiceEntity>
    )

    private data class NetworkGroup(
        val batches: List<VoucherBatchEntity>,
        val vouchers: List<VoucherEntity>,
        val tickets: List<TicketEntity>,
        val routers: List<RouterEntity>,
        val olts: List<OltEntity>
    )

    private data class TeamGroup(
        val odps: List<OdpEntity>,
        val agents: List<AgentEntity>,
        val collectors: List<CollectorEntity>,
        val techs: List<TechnicianEntity>,
        val colPayments: List<CollectorPaymentEntity>
    )

    private data class OpsGroup(
        val agentTx: List<AgentTransactionEntity>,
        val inventory: List<InventoryItemEntity>,
        val finance: List<FinanceRecordEntity>,
        val audits: List<AuditLogEntity>,
        val ppob: List<PpobProductEntity>
    )
}
