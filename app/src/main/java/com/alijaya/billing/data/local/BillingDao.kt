package com.alijaya.billing.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BillingDao {
    // Packages
    @Query("SELECT * FROM packages ORDER BY id ASC")
    fun observePackages(): Flow<List<PackageEntity>>

    @Query("SELECT * FROM packages ORDER BY id ASC")
    suspend fun getPackagesOnce(): List<PackageEntity>

    @Query("SELECT * FROM packages WHERE id = :id LIMIT 1")
    suspend fun getPackageById(id: Int): PackageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPackage(pkg: PackageEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPackages(items: List<PackageEntity>)

    @Update
    suspend fun updatePackage(pkg: PackageEntity)

    @Delete
    suspend fun deletePackage(pkg: PackageEntity)

    // Customers
    @Query("SELECT * FROM customers ORDER BY id DESC")
    fun observeCustomers(): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers ORDER BY id ASC")
    suspend fun getCustomersOnce(): List<CustomerEntity>

    @Query("SELECT * FROM customers WHERE id = :id LIMIT 1")
    suspend fun getCustomerById(id: Int): CustomerEntity?

    @Query("SELECT * FROM customers WHERE noPelanggan = :query OR phone = :query OR pppoeUsername = :query LIMIT 1")
    suspend fun findCustomerByIdentifier(query: String): CustomerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: CustomerEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomers(items: List<CustomerEntity>)

    @Update
    suspend fun updateCustomer(customer: CustomerEntity)

    @Delete
    suspend fun deleteCustomer(customer: CustomerEntity)

    @Query("UPDATE customers SET status = :status WHERE id = :customerId")
    suspend fun updateCustomerStatus(customerId: Int, status: String)

    @Query("UPDATE customers SET promoCyclesUsed = 0 WHERE id = :customerId")
    suspend fun resetCustomerPromo(customerId: Int)

    @Query("UPDATE customers SET balance = balance + :delta WHERE id = :customerId")
    suspend fun adjustCustomerBalance(customerId: Int, delta: Long)

    // Invoices
    @Query("SELECT * FROM invoices ORDER BY id DESC")
    fun observeInvoices(): Flow<List<InvoiceEntity>>

    @Query("SELECT * FROM invoices ORDER BY id DESC")
    suspend fun getInvoicesOnce(): List<InvoiceEntity>

    @Query("SELECT * FROM invoices WHERE customerId = :customerId ORDER BY periodYear DESC, periodMonth DESC, id DESC")
    suspend fun getInvoicesForCustomer(customerId: Int): List<InvoiceEntity>

    @Query("SELECT * FROM invoices WHERE id = :id LIMIT 1")
    suspend fun getInvoiceById(id: Int): InvoiceEntity?

    @Query("SELECT COUNT(*) FROM invoices WHERE customerId = :customerId")
    suspend fun countInvoicesForCustomer(customerId: Int): Int

    @Query("SELECT COUNT(*) FROM invoices WHERE customerId = :customerId AND periodMonth = :month AND periodYear = :year AND status != 'cancelled'")
    suspend fun countInvoicesForPeriod(customerId: Int, month: Int, year: Int): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoice(invoice: InvoiceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoices(items: List<InvoiceEntity>)

    @Update
    suspend fun updateInvoice(invoice: InvoiceEntity)

    @Delete
    suspend fun deleteInvoice(invoice: InvoiceEntity)

    // Voucher Batches & Vouchers
    @Query("SELECT * FROM voucher_batches ORDER BY id DESC")
    fun observeVoucherBatches(): Flow<List<VoucherBatchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVoucherBatch(batch: VoucherBatchEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVoucherBatches(items: List<VoucherBatchEntity>)

    @Update
    suspend fun updateVoucherBatch(batch: VoucherBatchEntity)

    @Query("SELECT * FROM voucher_batches WHERE id = :batchId LIMIT 1")
    suspend fun getVoucherBatchById(batchId: Int): VoucherBatchEntity?

    @Query("SELECT * FROM vouchers ORDER BY id DESC")
    fun observeVouchers(): Flow<List<VoucherEntity>>

    @Query("SELECT * FROM vouchers WHERE status = 'available' AND batchId = :batchId ORDER BY id ASC LIMIT 1")
    suspend fun findAvailableVoucherInBatch(batchId: Int): VoucherEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVoucher(voucher: VoucherEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVouchers(items: List<VoucherEntity>)

    @Update
    suspend fun updateVoucher(voucher: VoucherEntity)

    @Delete
    suspend fun deleteVoucher(voucher: VoucherEntity)

    // Tickets
    @Query("SELECT * FROM tickets ORDER BY id DESC")
    fun observeTickets(): Flow<List<TicketEntity>>

    @Query("SELECT * FROM tickets WHERE id = :id LIMIT 1")
    suspend fun getTicketById(id: Int): TicketEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTicket(ticket: TicketEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTickets(items: List<TicketEntity>)

    @Update
    suspend fun updateTicket(ticket: TicketEntity)

    @Delete
    suspend fun deleteTicket(ticket: TicketEntity)

    // Network: Routers, OLTs, ODPs
    @Query("SELECT * FROM routers ORDER BY id ASC")
    fun observeRouters(): Flow<List<RouterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRouter(router: RouterEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRouters(items: List<RouterEntity>)

    @Update
    suspend fun updateRouter(router: RouterEntity)

    @Delete
    suspend fun deleteRouter(router: RouterEntity)

    @Query("SELECT * FROM olts ORDER BY id ASC")
    fun observeOlts(): Flow<List<OltEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOlt(olt: OltEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOlts(items: List<OltEntity>)

    @Update
    suspend fun updateOlt(olt: OltEntity)

    @Delete
    suspend fun deleteOlt(olt: OltEntity)

    @Query("SELECT * FROM odps ORDER BY id ASC")
    fun observeOdps(): Flow<List<OdpEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOdp(odp: OdpEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOdps(items: List<OdpEntity>)

    @Update
    suspend fun updateOdp(odp: OdpEntity)

    @Delete
    suspend fun deleteOdp(odp: OdpEntity)

    // Team: Agents, Collectors, Technicians
    @Query("SELECT * FROM agents ORDER BY id ASC")
    fun observeAgents(): Flow<List<AgentEntity>>

    @Query("SELECT * FROM agents WHERE id = :id LIMIT 1")
    suspend fun getAgentById(id: Int): AgentEntity?

    @Query("SELECT * FROM agents WHERE username = :identifier OR phone = :identifier LIMIT 1")
    suspend fun findAgentByIdentifier(identifier: String): AgentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAgent(agent: AgentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAgents(items: List<AgentEntity>)

    @Update
    suspend fun updateAgent(agent: AgentEntity)

    @Delete
    suspend fun deleteAgent(agent: AgentEntity)

    @Query("UPDATE agents SET balance = balance + :delta WHERE id = :agentId")
    suspend fun adjustAgentBalance(agentId: Int, delta: Long)

    @Query("SELECT * FROM collectors ORDER BY id ASC")
    fun observeCollectors(): Flow<List<CollectorEntity>>

    @Query("SELECT * FROM collectors WHERE id = :id LIMIT 1")
    suspend fun getCollectorById(id: Int): CollectorEntity?

    @Query("SELECT * FROM collectors WHERE username = :identifier OR phone = :identifier LIMIT 1")
    suspend fun findCollectorByIdentifier(identifier: String): CollectorEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollector(collector: CollectorEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollectors(items: List<CollectorEntity>)

    @Update
    suspend fun updateCollector(collector: CollectorEntity)

    @Delete
    suspend fun deleteCollector(collector: CollectorEntity)

    @Query("SELECT * FROM technicians ORDER BY id ASC")
    fun observeTechnicians(): Flow<List<TechnicianEntity>>

    @Query("SELECT * FROM technicians WHERE id = :id LIMIT 1")
    suspend fun getTechnicianById(id: Int): TechnicianEntity?

    @Query("SELECT * FROM technicians WHERE username = :identifier OR phone = :identifier LIMIT 1")
    suspend fun findTechnicianByIdentifier(identifier: String): TechnicianEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTechnician(tech: TechnicianEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTechnicians(items: List<TechnicianEntity>)

    @Update
    suspend fun updateTechnician(tech: TechnicianEntity)

    @Delete
    suspend fun deleteTechnician(tech: TechnicianEntity)

    // Collector Payments
    @Query("SELECT * FROM collector_payments ORDER BY id DESC")
    fun observeCollectorPayments(): Flow<List<CollectorPaymentEntity>>

    @Query("SELECT * FROM collector_payments WHERE id = :id LIMIT 1")
    suspend fun getCollectorPaymentById(id: Int): CollectorPaymentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollectorPayment(payment: CollectorPaymentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollectorPayments(items: List<CollectorPaymentEntity>)

    @Update
    suspend fun updateCollectorPayment(payment: CollectorPaymentEntity)

    // Agent & Customer PPOB Transactions
    @Query("SELECT * FROM agent_transactions ORDER BY id DESC")
    fun observeAgentTransactions(): Flow<List<AgentTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAgentTransaction(tx: AgentTransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAgentTransactions(items: List<AgentTransactionEntity>)

    // Inventory
    @Query("SELECT * FROM inventory_items ORDER BY id ASC")
    fun observeInventory(): Flow<List<InventoryItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInventoryItem(item: InventoryItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInventoryItems(items: List<InventoryItemEntity>)

    @Update
    suspend fun updateInventoryItem(item: InventoryItemEntity)

    @Delete
    suspend fun deleteInventoryItem(item: InventoryItemEntity)

    // Finance
    @Query("SELECT * FROM finance_records ORDER BY id DESC")
    fun observeFinanceRecords(): Flow<List<FinanceRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFinanceRecord(record: FinanceRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFinanceRecords(items: List<FinanceRecordEntity>)

    @Delete
    suspend fun deleteFinanceRecord(record: FinanceRecordEntity)

    // Audit Logs
    @Query("SELECT * FROM audit_logs ORDER BY id DESC LIMIT 150")
    fun observeAuditLogs(): Flow<List<AuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AuditLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLogs(items: List<AuditLogEntity>)

    // PPOB Products
    @Query("SELECT * FROM ppob_products ORDER BY id ASC")
    fun observePpobProducts(): Flow<List<PpobProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPpobProducts(items: List<PpobProductEntity>)
}
