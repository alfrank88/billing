package com.alijaya.billing.data.repository

import com.alijaya.billing.data.local.AgentEntity
import com.alijaya.billing.data.local.AgentTransactionEntity
import com.alijaya.billing.data.local.AppPreferences
import com.alijaya.billing.data.local.AppSettingsState
import com.alijaya.billing.data.local.AuditLogEntity
import com.alijaya.billing.data.local.BillingDao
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
import com.alijaya.billing.data.local.SeedData
import com.alijaya.billing.data.local.SessionState
import com.alijaya.billing.data.local.TechnicianEntity
import com.alijaya.billing.data.local.TicketEntity
import com.alijaya.billing.data.local.VoucherBatchEntity
import com.alijaya.billing.data.local.VoucherEntity
import com.alijaya.billing.data.model.ApprovalStatuses
import com.alijaya.billing.data.model.CustomerStatuses
import com.alijaya.billing.data.model.InvoiceStatuses
import com.alijaya.billing.data.model.PortalRole
import com.alijaya.billing.data.model.TicketStatuses
import com.alijaya.billing.domain.BillingEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit
import kotlin.random.Random

data class ActionOutcome(
    val success: Boolean,
    val message: String,
    val receiptText: String? = null
)

class BillingRepository(
    private val dao: BillingDao,
    private val prefs: AppPreferences
) {
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(4, TimeUnit.SECONDS)
        .readTimeout(4, TimeUnit.SECONDS)
        .build()

    val sessionFlow: Flow<SessionState> = prefs.sessionFlow
    val settingsFlow: Flow<AppSettingsState> = prefs.settingsFlow
    val packagesFlow: Flow<List<PackageEntity>> = dao.observePackages()
    val customersFlow: Flow<List<CustomerEntity>> = dao.observeCustomers()
    val invoicesFlow: Flow<List<InvoiceEntity>> = dao.observeInvoices()
    val voucherBatchesFlow: Flow<List<VoucherBatchEntity>> = dao.observeVoucherBatches()
    val vouchersFlow: Flow<List<VoucherEntity>> = dao.observeVouchers()
    val ticketsFlow: Flow<List<TicketEntity>> = dao.observeTickets()
    val routersFlow: Flow<List<RouterEntity>> = dao.observeRouters()
    val oltsFlow: Flow<List<OltEntity>> = dao.observeOlts()
    val odpsFlow: Flow<List<OdpEntity>> = dao.observeOdps()
    val agentsFlow: Flow<List<AgentEntity>> = dao.observeAgents()
    val collectorsFlow: Flow<List<CollectorEntity>> = dao.observeCollectors()
    val techniciansFlow: Flow<List<TechnicianEntity>> = dao.observeTechnicians()
    val collectorPaymentsFlow: Flow<List<CollectorPaymentEntity>> = dao.observeCollectorPayments()
    val agentTransactionsFlow: Flow<List<AgentTransactionEntity>> = dao.observeAgentTransactions()
    val inventoryFlow: Flow<List<InventoryItemEntity>> = dao.observeInventory()
    val financeRecordsFlow: Flow<List<FinanceRecordEntity>> = dao.observeFinanceRecords()
    val auditLogsFlow: Flow<List<AuditLogEntity>> = dao.observeAuditLogs()
    val ppobProductsFlow: Flow<List<PpobProductEntity>> = dao.observePpobProducts()

    suspend fun ensureSeeded() {
        SeedData.populate(dao)
    }

    suspend fun login(role: PortalRole, identifier: String, password: String): ActionOutcome {
        val cleanId = identifier.trim()
        val cleanPass = password.trim()
        if (cleanId.isEmpty()) {
            return ActionOutcome(false, "Username or phone number is required")
        }
        return when (role) {
            PortalRole.CUSTOMER -> {
                val cust = dao.findCustomerByIdentifier(cleanId)
                    ?: return ActionOutcome(false, "Customer '$cleanId' not found")
                if (cleanPass.isNotEmpty() && cleanPass != cust.pppoePassword && cleanPass != "123456") {
                    return ActionOutcome(false, "Invalid customer password (demo default: 123456)")
                }
                prefs.saveSession(PortalRole.CUSTOMER, cust.id, cust.name, cust.phone)
                log(cust.name, role.id, "LOGIN", "Customer portal login ${cust.noPelanggan}")
                ActionOutcome(true, "Welcome back, ${cust.name}")
            }
            PortalRole.AGENT -> {
                val agent = dao.findAgentByIdentifier(cleanId)
                    ?: return ActionOutcome(false, "Agent '$cleanId' not found")
                if (cleanPass.isNotEmpty() && cleanPass != agent.password) {
                    return ActionOutcome(false, "Invalid agent password")
                }
                prefs.saveSession(PortalRole.AGENT, agent.id, agent.name, agent.phone)
                log(agent.name, role.id, "LOGIN", "Agent portal login")
                ActionOutcome(true, "Signed in as ${agent.name}")
            }
            PortalRole.COLLECTOR -> {
                val col = dao.findCollectorByIdentifier(cleanId)
                    ?: return ActionOutcome(false, "Collector '$cleanId' not found")
                if (cleanPass.isNotEmpty() && cleanPass != col.password) {
                    return ActionOutcome(false, "Invalid collector password")
                }
                prefs.saveSession(PortalRole.COLLECTOR, col.id, col.name, col.phone)
                log(col.name, role.id, "LOGIN", "Field collector login")
                ActionOutcome(true, "Signed in as Collector ${col.name}")
            }
            PortalRole.TECH -> {
                val tech = dao.findTechnicianByIdentifier(cleanId)
                    ?: return ActionOutcome(false, "Technician '$cleanId' not found")
                if (cleanPass.isNotEmpty() && cleanPass != tech.password) {
                    return ActionOutcome(false, "Invalid technician password")
                }
                prefs.saveSession(PortalRole.TECH, tech.id, tech.name, tech.phone)
                log(tech.name, role.id, "LOGIN", "Field technician login")
                ActionOutcome(true, "Signed in as Technician ${tech.name}")
            }
            PortalRole.ADMIN -> {
                val validUsers = setOf("admin", "cashier", "owner", "081270008899")
                if (!validUsers.contains(cleanId.lowercase())) {
                    return ActionOutcome(false, "Unknown admin account (use: admin / 123456)")
                }
                if (cleanPass.isNotEmpty() && cleanPass != "123456" && cleanPass != "admin") {
                    return ActionOutcome(false, "Invalid admin password (demo: 123456)")
                }
                val label = if (cleanId.lowercase() == "cashier") "Main Cashier" else "ISP Administrator"
                prefs.saveSession(PortalRole.ADMIN, 1, label, "0812-7000-8899")
                log(label, role.id, "LOGIN", "Management console login")
                ActionOutcome(true, "Signed in to $label Console")
            }
        }
    }

    suspend fun quickDemoLogin(role: PortalRole): ActionOutcome {
        return when (role) {
            PortalRole.CUSTOMER -> {
                val c = dao.getCustomersOnce().firstOrNull()
                if (c != null) {
                    prefs.saveSession(PortalRole.CUSTOMER, c.id, c.name, c.phone)
                    ActionOutcome(true, "Demo Customer Portal: ${c.name}")
                } else ActionOutcome(false, "No customer records found")
            }
            PortalRole.AGENT -> {
                prefs.saveSession(PortalRole.AGENT, 1, "Maju Cell Kiosk (Rina)", "081288990011")
                ActionOutcome(true, "Demo Agent Portal: Maju Cell Kiosk")
            }
            PortalRole.COLLECTOR -> {
                prefs.saveSession(PortalRole.COLLECTOR, 1, "Andi Saputra", "081270001111")
                ActionOutcome(true, "Demo Collector Portal: Andi Saputra")
            }
            PortalRole.TECH -> {
                prefs.saveSession(PortalRole.TECH, 1, "Fajar Pratama", "081260001111")
                ActionOutcome(true, "Demo Technician Portal: Fajar Pratama")
            }
            PortalRole.ADMIN -> {
                prefs.saveSession(PortalRole.ADMIN, 1, "ISP Administrator", "0812-7000-8899")
                ActionOutcome(true, "Demo Admin & Cashier Console")
            }
        }
    }

    suspend fun logout() {
        prefs.clearSession()
    }

    suspend fun testAndSaveServerUrl(url: String): ActionOutcome = withContext(Dispatchers.IO) {
        val normalized = url.trim().trimEnd('/')
        if (!normalized.startsWith("http://") && !normalized.startsWith("https://")) {
            return@withContext ActionOutcome(false, "URL must start with http:// or https://")
        }
        return@withContext try {
            val req = Request.Builder().url("$normalized/api/customer/ping").get().build()
            httpClient.newCall(req).execute().use { resp ->
                val statusMsg = if (resp.isSuccessful) {
                    "Connected to Server ($normalized)"
                } else {
                    "Server responded HTTP ${resp.code}, using Local Mode"
                }
                prefs.updateServerUrl(normalized, statusMsg)
                ActionOutcome(resp.isSuccessful, statusMsg)
            }
        } catch (_: Exception) {
            val fallbackMsg = "Server offline / local DB active ($normalized)"
            prefs.updateServerUrl(normalized, fallbackMsg)
            ActionOutcome(false, "Server unreachable — URL saved, running in Local Mode")
        }
    }

    suspend fun lookupPublicCustomerInvoices(query: String): Pair<CustomerEntity?, List<InvoiceEntity>> {
        val clean = query.trim()
        if (clean.isEmpty()) return null to emptyList()
        val cust = dao.findCustomerByIdentifier(clean)
            ?: dao.getCustomersOnce().firstOrNull {
                it.name.contains(clean, ignoreCase = true) ||
                    it.noPelanggan.equals(clean, ignoreCase = true) ||
                    it.phone.contains(clean)
            }
            ?: return null to emptyList()
        val invoices = dao.getInvoicesForCustomer(cust.id)
        return cust to invoices
    }

    suspend fun payInvoice(
        invoiceId: Int,
        method: String,
        paidByName: String,
        gateway: String = "manual",
        actorRole: String = "admin"
    ): ActionOutcome {
        val invoice = dao.getInvoiceById(invoiceId) ?: return ActionOutcome(false, "Invoice not found")
        if (invoice.status == InvoiceStatuses.PAID) {
            return ActionOutcome(false, "Invoice ${invoice.invoiceNo} is already paid")
        }
        val customer = dao.getCustomerById(invoice.customerId)
        val now = BillingEngine.nowTimestamp()
        dao.updateInvoice(
            invoice.copy(
                status = InvoiceStatuses.PAID,
                paidAt = now,
                paidByName = paidByName,
                paymentMethod = method,
                paymentGateway = gateway
            )
        )
        if (customer != null) {
            val remainingPending = dao.getInvoicesForCustomer(customer.id)
                .count { it.status == InvoiceStatuses.PENDING && it.id != invoice.id }
            if (remainingPending == 0 && customer.status != CustomerStatuses.ACTIVE) {
                dao.updateCustomer(customer.copy(status = CustomerStatuses.ACTIVE, ontOnline = true))
            }
        }
        dao.insertFinanceRecord(
            FinanceRecordEntity(
                kind = "cash_in",
                category = "Invoice Payment",
                description = "${invoice.invoiceNo} - ${customer?.name ?: "Customer"} ($method)",
                amount = invoice.amount,
                recordedBy = paidByName,
                createdAt = now
            )
        )
        log(paidByName, actorRole, "PAY_INVOICE", "${invoice.invoiceNo} ${BillingEngine.formatRupiah(invoice.amount)} ($method)")
        val receipt = buildString {
            appendLine("=== INTERNET PAYMENT RECEIPT ===")
            appendLine("Invoice No : ${invoice.invoiceNo}")
            appendLine("Customer   : ${customer?.name ?: "-"} (${customer?.noPelanggan ?: "-"})")
            appendLine("Period     : ${BillingEngine.monthLabel(invoice.periodMonth, invoice.periodYear)}")
            appendLine("Amount     : ${BillingEngine.formatRupiah(invoice.amount)}")
            appendLine("Method     : ${method.uppercase()}")
            appendLine("Timestamp  : $now")
            appendLine("Cashier    : $paidByName")
            appendLine("Status     : PAID")
        }
        return ActionOutcome(true, "Payment for ${invoice.invoiceNo} succeeded", receipt)
    }

    suspend fun unpayInvoice(invoiceId: Int, actorName: String): ActionOutcome {
        val invoice = dao.getInvoiceById(invoiceId) ?: return ActionOutcome(false, "Invoice not found")
        dao.updateInvoice(
            invoice.copy(
                status = InvoiceStatuses.PENDING,
                paidAt = null,
                paidByName = null,
                paymentMethod = null,
                paymentGateway = null
            )
        )
        log(actorName, "admin", "UNPAY_INVOICE", "Reverted ${invoice.invoiceNo} to Unpaid")
        return ActionOutcome(true, "Invoice ${invoice.invoiceNo} reverted to Unpaid")
    }

    suspend fun topUpCustomerBalance(customerId: Int, amount: Long, actorName: String): ActionOutcome {
        if (amount < 5000) return ActionOutcome(false, "Minimum top-up is Rp 5,000")
        val cust = dao.getCustomerById(customerId) ?: return ActionOutcome(false, "Customer not found")
        dao.adjustCustomerBalance(customerId, amount)
        val now = BillingEngine.nowTimestamp()
        dao.insertAgentTransaction(
            AgentTransactionEntity(
                actorRole = "customer",
                actorId = customerId,
                type = "topup",
                title = "Customer Wallet Top-Up",
                target = cust.noPelanggan,
                detail = "Balance added via QRIS / Cashier",
                amount = amount,
                createdAt = now
            )
        )
        log(actorName, "customer", "CUSTOMER_TOPUP", "${cust.name} +${BillingEngine.formatRupiah(amount)}")
        return ActionOutcome(true, "${cust.name}'s wallet increased by ${BillingEngine.formatRupiah(amount)}")
    }

    suspend fun buyCustomerPpob(customerId: Int, product: PpobProductEntity, targetNumber: String): ActionOutcome {
        val target = targetNumber.trim()
        if (target.length < 6) return ActionOutcome(false, "Enter a valid phone number or meter ID")
        val cust = dao.getCustomerById(customerId) ?: return ActionOutcome(false, "Customer not found")
        if (cust.balance < product.sellPrice) {
            return ActionOutcome(false, "Insufficient wallet balance. Required ${BillingEngine.formatRupiah(product.sellPrice)}")
        }
        dao.adjustCustomerBalance(customerId, -product.sellPrice)
        val sn = "SN${Random.nextInt(100000, 999999)}${Random.nextInt(100, 999)}"
        val now = BillingEngine.nowTimestamp()
        dao.insertAgentTransaction(
            AgentTransactionEntity(
                actorRole = "customer",
                actorId = customerId,
                type = "pulsa",
                title = product.name,
                target = target,
                detail = if (product.category == "Electricity Token") "TOKEN: $sn-${Random.nextInt(1000, 9999)}" else "SN: $sn",
                amount = product.sellPrice,
                profit = product.sellPrice - product.buyPrice,
                createdAt = now
            )
        )
        log(cust.name, "customer", "CUSTOMER_PPOB", "Purchased ${product.name} for $target")
        return ActionOutcome(
            true,
            "${product.name} processed for $target",
            "=== PPOB RECEIPT ===\nProduct: ${product.name}\nTarget : $target\nPrice  : ${BillingEngine.formatRupiah(product.sellPrice)}\nRef/SN : $sn\nTime   : $now"
        )
    }

    suspend fun updateWifiSettings(customerId: Int, ssid: String, password: String): ActionOutcome {
        val cleanSsid = ssid.trim()
        val cleanPass = password.trim()
        if (cleanSsid.length < 3) return ActionOutcome(false, "Wi-Fi SSID must be at least 3 characters")
        if (cleanPass.length < 8) return ActionOutcome(false, "Wi-Fi password must be at least 8 characters")
        val cust = dao.getCustomerById(customerId) ?: return ActionOutcome(false, "Customer not found")
        dao.updateCustomer(cust.copy(wifiSsid = cleanSsid, wifiPassword = cleanPass))
        log(cust.name, "customer", "ONT_WIFI_UPDATE", "Updated SSID to $cleanSsid")
        return ActionOutcome(true, "ONT Wi-Fi SSID & password updated to '$cleanSsid'")
    }

    suspend fun rebootOnt(customerId: Int, actorName: String): ActionOutcome {
        val cust = dao.getCustomerById(customerId) ?: return ActionOutcome(false, "Customer not found")
        dao.updateCustomer(cust.copy(ontUptime = "0d 00:00:08", ontOnline = true))
        log(actorName, "tech", "ONT_REBOOT", "Rebooted ONT ${cust.name} (${cust.ontModel})")
        return ActionOutcome(true, "Reboot command sent to ${cust.ontModel} (${cust.name})")
    }

    suspend fun createTicket(
        customerId: Int,
        subject: String,
        message: String,
        priority: String,
        category: String
    ): ActionOutcome {
        if (subject.isBlank() || message.isBlank()) {
            return ActionOutcome(false, "Subject and description are required")
        }
        val cust = dao.getCustomerById(customerId) ?: return ActionOutcome(false, "Customer not found")
        val now = BillingEngine.nowTimestamp()
        val ticketNo = "TKT-${Random.nextInt(100000, 999999)}"
        dao.insertTicket(
            TicketEntity(
                ticketNo = ticketNo,
                customerId = cust.id,
                customerName = cust.name,
                customerPhone = cust.phone,
                customerAddress = cust.address,
                subject = subject.trim(),
                message = message.trim(),
                status = TicketStatuses.OPEN,
                priority = priority,
                category = category,
                createdAt = now,
                updatedAt = now
            )
        )
        log(cust.name, "customer", "TICKET_CREATE", "Created ticket $ticketNo: ${subject.trim()}")
        return ActionOutcome(true, "Ticket $ticketNo submitted to technical support")
    }

    // Agent operations
    suspend fun sellAgentVoucher(agentId: Int, batchId: Int, buyerPhone: String): ActionOutcome {
        val agent = dao.getAgentById(agentId) ?: return ActionOutcome(false, "Agent not found")
        val batch = dao.getVoucherBatchById(batchId) ?: return ActionOutcome(false, "Voucher batch not found")
        val available = dao.findAvailableVoucherInBatch(batchId)
            ?: return ActionOutcome(false, "Out of stock for ${batch.profileName}")
        val modalPrice = ((batch.price * (100.0 - agent.commissionPercent)) / 100.0).toLong()
        if (agent.balance < modalPrice) {
            return ActionOutcome(false, "Insufficient agent balance (${BillingEngine.formatRupiah(modalPrice)} required)")
        }
        val now = BillingEngine.nowTimestamp()
        dao.adjustAgentBalance(agentId, -modalPrice)
        dao.updateVoucher(
            available.copy(
                status = "sold",
                buyerPhone = buyerPhone.trim(),
                soldByName = agent.name
            )
        )
        dao.updateVoucherBatch(batch.copy(soldCount = batch.soldCount + 1))
        val profit = batch.price - modalPrice
        dao.insertAgentTransaction(
            AgentTransactionEntity(
                actorRole = "agent",
                actorId = agentId,
                type = "voucher",
                title = "Voucher ${batch.profileName}",
                target = buyerPhone.ifBlank { "Walk-in Buyer" },
                detail = "Code: ${available.code} | Pass: ${available.password}",
                amount = modalPrice,
                profit = profit,
                createdAt = now
            )
        )
        log(agent.name, "agent", "AGENT_SELL_VOUCHER", "${available.code} (${batch.profileName})")
        val receipt = buildString {
            appendLine("=== WIFI HOTSPOT VOUCHER ===")
            appendLine("Plan     : ${batch.profileName} (${batch.validity})")
            appendLine("Username : ${available.code}")
            appendLine("Password : ${available.password}")
            appendLine("Price    : ${BillingEngine.formatRupiah(batch.price)}")
            appendLine("Agent    : ${agent.name}")
            appendLine("Time     : $now")
        }
        return ActionOutcome(true, "Voucher ${available.code} sold!", receipt)
    }

    suspend fun buyAgentPpob(agentId: Int, product: PpobProductEntity, targetNumber: String): ActionOutcome {
        val target = targetNumber.trim()
        if (target.length < 6) return ActionOutcome(false, "Invalid target number")
        val agent = dao.getAgentById(agentId) ?: return ActionOutcome(false, "Agent not found")
        if (agent.balance < product.buyPrice) {
            return ActionOutcome(false, "Insufficient agent balance (${BillingEngine.formatRupiah(product.buyPrice)})")
        }
        dao.adjustAgentBalance(agentId, -product.buyPrice)
        val sn = "DF${Random.nextInt(1000000, 9999999)}"
        val now = BillingEngine.nowTimestamp()
        val profit = product.sellPrice - product.buyPrice
        dao.insertAgentTransaction(
            AgentTransactionEntity(
                actorRole = "agent",
                actorId = agentId,
                type = "pulsa",
                title = product.name,
                target = target,
                detail = "SN: $sn (Retail ${BillingEngine.formatRupiah(product.sellPrice)})",
                amount = product.buyPrice,
                profit = profit,
                createdAt = now
            )
        )
        log(agent.name, "agent", "AGENT_PPOB", "${product.name} -> $target")
        val receipt = "=== AGENT PPOB RECEIPT ===\nProduct: ${product.name}\nTarget : $target\nSN     : $sn\nPrice  : ${BillingEngine.formatRupiah(product.sellPrice)}\nTime   : $now"
        return ActionOutcome(true, "${product.name} transaction succeeded!", receipt)
    }

    suspend fun payCustomerBillByAgent(agentId: Int, invoiceId: Int): ActionOutcome {
        val agent = dao.getAgentById(agentId) ?: return ActionOutcome(false, "Agent not found")
        val invoice = dao.getInvoiceById(invoiceId) ?: return ActionOutcome(false, "Invoice not found")
        if (invoice.status == InvoiceStatuses.PAID) return ActionOutcome(false, "Invoice is already paid")
        val fee = (invoice.amount * (agent.commissionPercent / 100.0)).toLong()
        val deduct = (invoice.amount - fee).coerceAtLeast(0L)
        if (agent.balance < deduct) {
            return ActionOutcome(false, "Insufficient agent balance (${BillingEngine.formatRupiah(deduct)} required)")
        }
        dao.adjustAgentBalance(agentId, -deduct)
        val outcome = payInvoice(invoiceId, "agent", "Agent: ${agent.name}", "agent_balance", "agent")
        if (outcome.success) {
            dao.insertAgentTransaction(
                AgentTransactionEntity(
                    actorRole = "agent",
                    actorId = agentId,
                    type = "billing",
                    title = "Bill Pay ${invoice.invoiceNo}",
                    target = invoice.invoiceNo,
                    detail = "Agent commission ${BillingEngine.formatRupiah(fee)}",
                    amount = deduct,
                    profit = fee,
                    createdAt = BillingEngine.nowTimestamp()
                )
            )
        }
        return outcome
    }

    suspend fun topUpAgentBalance(agentId: Int, amount: Long, actorName: String): ActionOutcome {
        if (amount < 10000) return ActionOutcome(false, "Minimum agent deposit is Rp 10,000")
        val agent = dao.getAgentById(agentId) ?: return ActionOutcome(false, "Agent not found")
        dao.adjustAgentBalance(agentId, amount)
        val now = BillingEngine.nowTimestamp()
        dao.insertAgentTransaction(
            AgentTransactionEntity(
                actorRole = "agent",
                actorId = agentId,
                type = "topup",
                title = "Partner Wallet Deposit",
                target = agent.username,
                detail = "By $actorName",
                amount = amount,
                createdAt = now
            )
        )
        log(actorName, "admin", "AGENT_TOPUP", "${agent.name} +${BillingEngine.formatRupiah(amount)}")
        return ActionOutcome(true, "${agent.name} wallet increased by ${BillingEngine.formatRupiah(amount)}")
    }

    // Collector operations
    suspend fun submitCollectorPayment(
        collectorId: Int,
        invoiceId: Int,
        note: String,
        autoApprove: Boolean
    ): ActionOutcome {
        val collector = dao.getCollectorById(collectorId) ?: return ActionOutcome(false, "Collector not found")
        val invoice = dao.getInvoiceById(invoiceId) ?: return ActionOutcome(false, "Invoice not found")
        if (invoice.status == InvoiceStatuses.PAID) return ActionOutcome(false, "Invoice is already paid")
        val customer = dao.getCustomerById(invoice.customerId)
            ?: return ActionOutcome(false, "Customer not found")
        val now = BillingEngine.nowTimestamp()
        val paymentId = dao.insertCollectorPayment(
            CollectorPaymentEntity(
                invoiceId = invoice.id,
                customerId = customer.id,
                customerName = customer.name,
                periodLabel = "${invoice.periodMonth}/${invoice.periodYear}",
                amount = invoice.amount,
                collectorId = collector.id,
                collectorName = collector.name,
                note = note.ifBlank { "Cash collected in the field" },
                status = if (autoApprove) ApprovalStatuses.APPROVED else ApprovalStatuses.PENDING,
                submittedAt = now,
                reviewedAt = if (autoApprove) now else null
            )
        )
        if (autoApprove) {
            payInvoice(invoice.id, "collector", "Collector: ${collector.name}", "cash", "collector")
            return ActionOutcome(true, "Payment received & auto-settled (#$paymentId)")
        }
        log(collector.name, "collector", "COLLECTOR_SUBMIT", "Collection ${customer.name} (${BillingEngine.formatRupiah(invoice.amount)})")
        return ActionOutcome(
            true,
            "Collection submitted for Admin approval",
            "=== FIELD COLLECTION SLIP ===\nCustomer : ${customer.name}\nInvoice  : ${invoice.invoiceNo}\nAmount   : ${BillingEngine.formatRupiah(invoice.amount)}\nCollector: ${collector.name}\nStatus   : Pending Admin Approval"
        )
    }

    suspend fun reviewCollectorPayment(paymentId: Int, approve: Boolean, reviewerName: String): ActionOutcome {
        val payment = dao.getCollectorPaymentById(paymentId) ?: return ActionOutcome(false, "Remittance not found")
        if (payment.status != ApprovalStatuses.PENDING) {
            return ActionOutcome(false, "This remittance has already been processed")
        }
        val now = BillingEngine.nowTimestamp()
        if (approve) {
            dao.updateCollectorPayment(payment.copy(status = ApprovalStatuses.APPROVED, reviewedAt = now))
            payInvoice(payment.invoiceId, "collector", "${payment.collectorName} (Approved by $reviewerName)", "cash", "admin")
            return ActionOutcome(true, "${payment.customerName}'s remittance approved & invoice settled")
        } else {
            dao.updateCollectorPayment(payment.copy(status = ApprovalStatuses.REJECTED, reviewedAt = now))
            log(reviewerName, "admin", "COLLECTOR_REJECT", "Rejected remittance for ${payment.customerName}")
            return ActionOutcome(true, "${payment.customerName}'s remittance rejected")
        }
    }

    // Technician operations
    suspend fun takeTicket(ticketId: Int, techId: Int): ActionOutcome {
        val ticket = dao.getTicketById(ticketId) ?: return ActionOutcome(false, "Ticket not found")
        val tech = dao.getTechnicianById(techId) ?: return ActionOutcome(false, "Technician not found")
        dao.updateTicket(
            ticket.copy(
                status = TicketStatuses.IN_PROGRESS,
                assignedTechId = tech.id,
                assignedTechName = tech.name,
                updatedAt = BillingEngine.nowTimestamp()
            )
        )
        log(tech.name, "tech", "TICKET_TAKE", "Assigned ticket ${ticket.ticketNo}")
        return ActionOutcome(true, "Ticket ${ticket.ticketNo} claimed by ${tech.name}")
    }

    suspend fun resolveTicket(ticketId: Int, notes: String, actorName: String, actorRole: String): ActionOutcome {
        val ticket = dao.getTicketById(ticketId) ?: return ActionOutcome(false, "Ticket not found")
        dao.updateTicket(
            ticket.copy(
                status = TicketStatuses.RESOLVED,
                technicianNotes = notes.trim().ifBlank { "Repair completed & connection restored" },
                updatedAt = BillingEngine.nowTimestamp()
            )
        )
        log(actorName, actorRole, "TICKET_RESOLVE", "Resolved ticket ${ticket.ticketNo}")
        return ActionOutcome(true, "Ticket ${ticket.ticketNo} marked Resolved")
    }

    suspend fun checkInTechnician(techId: Int): ActionOutcome {
        val tech = dao.getTechnicianById(techId) ?: return ActionOutcome(false, "Technician not found")
        val stamp = "${BillingEngine.nowTimestamp()} (Checked In)"
        dao.updateTechnician(tech.copy(lastAttendance = stamp))
        log(tech.name, "tech", "TECH_ATTENDANCE", "Technician attendance check-in")
        return ActionOutcome(true, "Attendance recorded: $stamp")
    }

    // Customer CRUD & isolation
    suspend fun saveCustomer(customer: CustomerEntity, actorName: String, actorRole: String): ActionOutcome {
        if (customer.name.isBlank() || customer.phone.isBlank()) {
            return ActionOutcome(false, "Customer name and phone number are required")
        }
        val finalCustomer = if (customer.id == 0 && customer.noPelanggan.isBlank()) {
            val nextNum = (dao.getCustomersOnce().maxOfOrNull { it.id } ?: 0) + 1
            customer.copy(
                noPelanggan = "ALJ-${nextNum.toString().padStart(4, '0')}",
                pppoeUsername = customer.pppoeUsername.ifBlank {
                    customer.name.lowercase().replace("[^a-z0-9]".toRegex(), "_")
                },
                wifiSsid = customer.wifiSsid.ifBlank { "ALJ_${customer.name.split(" ").first()}" },
                installDate = customer.installDate.ifBlank { BillingEngine.todayDate() }
            )
        } else customer

        dao.insertCustomer(finalCustomer)
        log(actorName, actorRole, if (customer.id == 0) "CUSTOMER_CREATE" else "CUSTOMER_UPDATE", finalCustomer.name)
        return ActionOutcome(true, "Customer ${finalCustomer.name} saved")
    }

    suspend fun deleteCustomer(customer: CustomerEntity, actorName: String): ActionOutcome {
        dao.deleteCustomer(customer)
        log(actorName, "admin", "CUSTOMER_DELETE", "Deleted customer ${customer.name} (${customer.noPelanggan})")
        return ActionOutcome(true, "Customer ${customer.name} deleted")
    }

    suspend fun updateCustomerStatus(
        customerId: Int,
        newStatus: String,
        actorName: String,
        actorRole: String
    ): ActionOutcome {
        val cust = dao.getCustomerById(customerId) ?: return ActionOutcome(false, "Customer not found")
        val online = newStatus != CustomerStatuses.SUSPENDED
        dao.updateCustomer(cust.copy(status = newStatus, ontOnline = online))
        log(actorName, actorRole, "CUSTOMER_STATUS", "${cust.name} -> $newStatus")
        val label = when (newStatus) {
            CustomerStatuses.SUSPENDED -> "Isolated (Suspended)"
            CustomerStatuses.DEFERRED -> "Deferred (Temporarily Unsuspended)"
            else -> "Active"
        }
        return ActionOutcome(true, "${cust.name} status: $label")
    }

    suspend fun resetCustomerPromo(customerId: Int, actorName: String): ActionOutcome {
        val cust = dao.getCustomerById(customerId) ?: return ActionOutcome(false, "Customer not found")
        dao.resetCustomerPromo(customerId)
        log(actorName, "admin", "RESET_PROMO", "Reset promo cycles for ${cust.name}")
        return ActionOutcome(true, "Promo cycle counter reset to 0 for ${cust.name}")
    }

    // Monthly bulk invoice generation matching services/billingService.js
    suspend fun generateMonthlyInvoices(month: Int, year: Int, actorName: String): ActionOutcome {
        val customers = dao.getCustomersOnce()
        val packagesById = dao.getPackagesOnce().associateBy { it.id }
        var created = 0
        var skipped = 0
        var promoApplied = 0

        for (cust in customers) {
            if (cust.status != CustomerStatuses.ACTIVE && cust.status != CustomerStatuses.DEFERRED) {
                skipped++
                continue
            }
            if (dao.countInvoicesForPeriod(cust.id, month, year) > 0) {
                skipped++
                continue
            }
            val pkg = packagesById[cust.packageId] ?: continue
            val existingCount = dao.countInvoicesForCustomer(cust.id)
            val computed = BillingEngine.computeInvoiceAmountAndMeta(cust, pkg, existingCount, month, year)
            val ym = "${year}${month.toString().padStart(2, '0')}"
            val invoiceNo = "INV-$ym-${cust.id.toString().padStart(4, '0')}"
            val dueDay = cust.isolateDay.coerceIn(1, 28).toString().padStart(2, '0')
            val dueDate = "$year-${month.toString().padStart(2, '0')}-$dueDay"

            dao.insertInvoice(
                InvoiceEntity(
                    invoiceNo = invoiceNo,
                    customerId = cust.id,
                    periodMonth = month,
                    periodYear = year,
                    amount = computed.finalAmount,
                    status = InvoiceStatuses.PENDING,
                    qrisUniqueCode = Random.nextInt(101, 699),
                    dueDate = dueDate,
                    notes = computed.note.ifBlank { "Monthly subscription ${pkg.name}" },
                    createdAt = BillingEngine.nowTimestamp()
                )
            )
            val nextStatus = if (cust.status == CustomerStatuses.DEFERRED) CustomerStatuses.ACTIVE else cust.status
            if (computed.usedPromo || nextStatus != cust.status) {
                dao.updateCustomer(
                    cust.copy(
                        promoCyclesUsed = computed.promoCyclesUsedAfter,
                        status = nextStatus
                    )
                )
            }
            if (computed.usedPromo) promoApplied++
            created++
        }

        log(actorName, "admin", "GENERATE_BULK_INVOICE", "Period $month/$year: $created created, $skipped skipped")
        return ActionOutcome(
            true,
            "Generated ${BillingEngine.monthLabel(month, year)}: $created invoices issued, $skipped skipped ($promoApplied promo)"
        )
    }

    // Packages CRUD
    suspend fun savePackage(pkg: PackageEntity, actorName: String): ActionOutcome {
        if (pkg.name.isBlank() || pkg.price <= 0) return ActionOutcome(false, "Plan name and valid price are required")
        val normalized = pkg.copy(speedLabel = pkg.speedLabel.ifBlank { "${pkg.speedDownMbps} Mbps" })
        dao.insertPackage(normalized)
        log(actorName, "admin", if (pkg.id == 0) "PACKAGE_CREATE" else "PACKAGE_UPDATE", normalized.name)
        return ActionOutcome(true, "Plan '${normalized.name}' saved")
    }

    suspend fun deletePackage(pkg: PackageEntity, actorName: String): ActionOutcome {
        dao.deletePackage(pkg)
        log(actorName, "admin", "PACKAGE_DELETE", pkg.name)
        return ActionOutcome(true, "Plan '${pkg.name}' deleted")
    }

    // Vouchers
    suspend fun generateVoucherBatch(
        profileName: String,
        price: Long,
        validity: String,
        count: Int,
        prefix: String,
        loginMode: String,
        actorName: String
    ): ActionOutcome {
        if (profileName.isBlank() || price <= 0 || count <= 0) {
            return ActionOutcome(false, "Provide profile, price, and voucher quantity")
        }
        val now = BillingEngine.todayDate()
        val batchId = dao.insertVoucherBatch(
            VoucherBatchEntity(
                profileName = profileName.trim(),
                price = price,
                validity = validity.trim().ifBlank { "24 Hours" },
                totalCount = count.coerceIn(1, 200),
                prefix = prefix.trim().uppercase().ifBlank { "VC" },
                loginMode = loginMode,
                createdAt = now
            )
        ).toInt()
        val pairs = BillingEngine.generateVoucherCodes(count, prefix, loginMode)
        val entities = pairs.map { (code, pass) ->
            VoucherEntity(
                batchId = batchId,
                code = code,
                password = pass,
                profileName = profileName.trim(),
                price = price,
                validity = validity.trim().ifBlank { "24 Hours" },
                status = "available",
                createdAt = now
            )
        }
        dao.insertVouchers(entities)
        log(actorName, "admin", "VOUCHER_GENERATE", "$count vouchers $profileName (${BillingEngine.formatRupiah(price)})")
        return ActionOutcome(true, "$count '$profileName' vouchers generated")
    }

    suspend fun deleteVoucher(voucher: VoucherEntity, actorName: String): ActionOutcome {
        dao.deleteVoucher(voucher)
        log(actorName, "admin", "VOUCHER_DELETE", voucher.code)
        return ActionOutcome(true, "Voucher ${voucher.code} deleted")
    }

    // Network entities
    suspend fun saveRouter(router: RouterEntity, actorName: String): ActionOutcome {
        if (router.name.isBlank() || router.host.isBlank()) return ActionOutcome(false, "Router name and host IP are required")
        dao.insertRouter(router)
        log(actorName, "admin", "ROUTER_SAVE", "${router.name} (${router.host})")
        return ActionOutcome(true, "Router ${router.name} saved")
    }

    suspend fun deleteRouter(router: RouterEntity, actorName: String) {
        dao.deleteRouter(router)
        log(actorName, "admin", "ROUTER_DELETE", router.name)
    }

    suspend fun saveOlt(olt: OltEntity, actorName: String): ActionOutcome {
        if (olt.name.isBlank() || olt.host.isBlank()) return ActionOutcome(false, "OLT name and host IP are required")
        dao.insertOlt(olt)
        log(actorName, "admin", "OLT_SAVE", "${olt.name} (${olt.brand})")
        return ActionOutcome(true, "OLT ${olt.name} saved")
    }

    suspend fun saveOdp(odp: OdpEntity, actorName: String): ActionOutcome {
        if (odp.name.isBlank()) return ActionOutcome(false, "ODP name is required")
        dao.insertOdp(odp)
        log(actorName, "admin", "ODP_SAVE", odp.name)
        return ActionOutcome(true, "ODP ${odp.name} saved")
    }

    // Team CRUD
    suspend fun saveAgent(agent: AgentEntity, actorName: String): ActionOutcome {
        if (agent.name.isBlank() || agent.username.isBlank()) return ActionOutcome(false, "Agent name and username are required")
        dao.insertAgent(agent)
        log(actorName, "admin", "AGENT_SAVE", agent.name)
        return ActionOutcome(true, "Agent ${agent.name} saved")
    }

    suspend fun saveCollector(collector: CollectorEntity, actorName: String): ActionOutcome {
        if (collector.name.isBlank() || collector.username.isBlank()) return ActionOutcome(false, "Collector name and username are required")
        dao.insertCollector(collector)
        log(actorName, "admin", "COLLECTOR_SAVE", collector.name)
        return ActionOutcome(true, "Collector ${collector.name} saved")
    }

    suspend fun saveTechnician(tech: TechnicianEntity, actorName: String): ActionOutcome {
        if (tech.name.isBlank() || tech.username.isBlank()) return ActionOutcome(false, "Technician name and username are required")
        dao.insertTechnician(tech)
        log(actorName, "admin", "TECH_SAVE", tech.name)
        return ActionOutcome(true, "Technician ${tech.name} saved")
    }

    // Inventory & Finance
    suspend fun adjustInventory(item: InventoryItemEntity, delta: Int, actorName: String): ActionOutcome {
        val nextQty = (item.quantity + delta).coerceAtLeast(0)
        dao.updateInventoryItem(item.copy(quantity = nextQty))
        log(actorName, "admin", "INVENTORY_ADJUST", "${item.name}: ${item.quantity} -> $nextQty")
        return ActionOutcome(true, "${item.name} stock updated to $nextQty ${item.unit}")
    }

    suspend fun saveInventoryItem(item: InventoryItemEntity, actorName: String): ActionOutcome {
        if (item.name.isBlank()) return ActionOutcome(false, "Item name is required")
        dao.insertInventoryItem(item)
        log(actorName, "admin", "INVENTORY_ADD", "${item.name} (${item.quantity} ${item.unit})")
        return ActionOutcome(true, "Inventory item '${item.name}' saved")
    }

    suspend fun addFinanceRecord(kind: String, category: String, description: String, amount: Long, actorName: String): ActionOutcome {
        if (description.isBlank() || amount <= 0) return ActionOutcome(false, "Provide valid description and amount")
        dao.insertFinanceRecord(
            FinanceRecordEntity(
                kind = kind,
                category = category.ifBlank { if (kind == "cash_in") "Other Income" else "Operations" },
                description = description.trim(),
                amount = amount,
                recordedBy = actorName,
                createdAt = BillingEngine.nowTimestamp()
            )
        )
        log(actorName, "admin", if (kind == "cash_in") "FINANCE_CASH_IN" else "FINANCE_EXPENSE", "${BillingEngine.formatRupiah(amount)} - $description")
        return ActionOutcome(true, "Finance entry recorded")
    }

    suspend fun deleteFinanceRecord(record: FinanceRecordEntity, actorName: String) {
        dao.deleteFinanceRecord(record)
        log(actorName, "admin", "FINANCE_DELETE", record.description)
    }

    suspend fun updateAppSettings(settings: AppSettingsState, actorName: String): ActionOutcome {
        prefs.updateSettings(settings)
        log(actorName, "admin", "SETTINGS_UPDATE", "Updated ISP & gateway settings")
        return ActionOutcome(true, "ISP & device settings saved")
    }

    private suspend fun log(actorName: String, actorRole: String, action: String, target: String) {
        dao.insertAuditLog(
            AuditLogEntity(
                actorName = actorName,
                actorRole = actorRole,
                action = action,
                targetSummary = target,
                createdAt = BillingEngine.nowTimestamp()
            )
        )
    }
}
