package com.alijaya.billing.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "packages")
data class PackageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val price: Long,
    val promoPrice: Long? = null,
    val promoCycles: Int = 0,
    val speedDownMbps: Int = 20,
    val speedUpMbps: Int = 10,
    val speedLabel: String = "20 Mbps",
    val billingType: String = "bulanan",
    val profileMikrotik: String = "",
    val jamKalongEnabled: Boolean = false,
    val jamKalongProfileMalam: String = "",
    val fupEnabled: Boolean = false,
    val fupLimitGb: Int = 0,
    val fupProfileTurun: String = "",
    val usePpn: Boolean = false,
    val ppnPercentage: Double = 11.0,
    val useUso: Boolean = false,
    val usoPercentage: Double = 1.75,
    val prorateFirstInvoice: Boolean = true,
    val isHotspot: Boolean = false,
    val description: String = "",
    val isActive: Boolean = true
)

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val noPelanggan: String,
    val name: String,
    val phone: String,
    val email: String = "",
    val address: String = "",
    val packageId: Int,
    val pppoeUsername: String = "",
    val pppoePassword: String = "123456",
    val wifiSsid: String = "",
    val wifiPassword: String = "12345678",
    val ontModel: String = "ZTE F609",
    val ontRxPower: String = "-21.4 dBm",
    val ontUptime: String = "2d 14:22:10",
    val ontIp: String = "10.10.10.12",
    val ontOnline: Boolean = true,
    val tr069Connected: Boolean = true,
    val installDate: String = "2026-08-01",
    val isolateDay: Int = 20,
    val autoIsolate: Boolean = true,
    val status: String = "active", // active, suspended, deferred
    val promoCyclesUsed: Int = 0,
    val balance: Long = 0,
    val latitude: Double = 1.563623,
    val longitude: Double = 124.877533,
    val odpId: Int = 1,
    val routerId: Int = 1,
    val areaName: String = "Batam Center",
    val notes: String = ""
)

@Entity(tableName = "invoices")
data class InvoiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val invoiceNo: String,
    val customerId: Int,
    val periodMonth: Int,
    val periodYear: Int,
    val amount: Long,
    val status: String = "pending", // pending, paid, cancelled
    val qrisUniqueCode: Int = 0,
    val dueDate: String,
    val paidAt: String? = null,
    val paidByName: String? = null,
    val paymentMethod: String? = null,
    val paymentGateway: String? = null,
    val notes: String = "",
    val createdAt: String
)

@Entity(tableName = "voucher_batches")
data class VoucherBatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val profileName: String,
    val price: Long,
    val validity: String,
    val totalCount: Int,
    val soldCount: Int = 0,
    val prefix: String = "VC",
    val loginMode: String = "voucher", // voucher (user==pass) or member
    val comment: String = "vc-admin",
    val createdAt: String
)

@Entity(tableName = "vouchers")
data class VoucherEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val batchId: Int,
    val code: String,
    val password: String,
    val profileName: String,
    val price: Long,
    val validity: String,
    val status: String = "available", // available, sold, used
    val buyerPhone: String = "",
    val soldByName: String = "",
    val createdAt: String
)

@Entity(tableName = "tickets")
data class TicketEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val ticketNo: String,
    val customerId: Int,
    val customerName: String,
    val customerPhone: String,
    val customerAddress: String,
    val subject: String,
    val message: String,
    val status: String = "open", // open, in_progress, resolved, closed
    val priority: String = "normal", // low, normal, high, urgent
    val category: String = "technical",
    val assignedTechId: Int? = null,
    val assignedTechName: String = "",
    val technicianNotes: String = "",
    val rating: Int = 0,
    val createdAt: String,
    val updatedAt: String
)

@Entity(tableName = "routers")
data class RouterEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val host: String,
    val port: Int = 8728,
    val username: String = "billing",
    val isActive: Boolean = true,
    val isDefault: Boolean = false,
    val connectionStatus: String = "online",
    val activePppoeCount: Int = 0,
    val activeHotspotCount: Int = 0,
    val cpuLoadPercent: Int = 18,
    val notes: String = ""
)

@Entity(tableName = "olts")
data class OltEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val host: String,
    val snmpCommunity: String = "public",
    val snmpPort: Int = 161,
    val brand: String = "ZTE",
    val model: String = "C320",
    val totalPorts: Int = 16,
    val onlineOnus: Int = 0,
    val totalOnus: Int = 0,
    val isActive: Boolean = true
)

@Entity(tableName = "odps")
data class OdpEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val areaName: String,
    val latitude: Double,
    val longitude: Double,
    val portCount: Int = 8,
    val portUsed: Int = 0,
    val oltId: Int = 1,
    val address: String = "",
    val notes: String = ""
)

@Entity(tableName = "agents")
data class AgentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val username: String,
    val password: String = "123456",
    val balance: Long = 0,
    val commissionPercent: Double = 5.0,
    val status: String = "active"
)

@Entity(tableName = "collectors")
data class CollectorEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val username: String,
    val password: String = "123456",
    val areaName: String = "Semua Area",
    val status: String = "active"
)

@Entity(tableName = "technicians")
data class TechnicianEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val username: String,
    val password: String = "123456",
    val areaName: String = "Batam Center",
    val status: String = "active",
    val lastAttendance: String = "Not Checked In"
)

@Entity(tableName = "collector_payments")
data class CollectorPaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val invoiceId: Int,
    val customerId: Int,
    val customerName: String,
    val periodLabel: String,
    val amount: Long,
    val collectorId: Int,
    val collectorName: String,
    val note: String = "",
    val status: String = "pending", // pending, approved, rejected
    val submittedAt: String,
    val reviewedAt: String? = null
)

@Entity(tableName = "agent_transactions")
data class AgentTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val actorRole: String = "agent", // agent or customer
    val actorId: Int = 1,
    val type: String, // voucher, pulsa, billing, topup
    val title: String,
    val target: String,
    val detail: String,
    val amount: Long,
    val profit: Long = 0,
    val status: String = "success",
    val createdAt: String
)

@Entity(tableName = "inventory_items")
data class InventoryItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String,
    val name: String,
    val sku: String,
    val unit: String = "pcs",
    val quantity: Int = 0,
    val minimumQty: Int = 5,
    val unitCost: Long = 0,
    val location: String = "Main Warehouse"
)

@Entity(tableName = "finance_records")
data class FinanceRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val kind: String, // cash_in or expense
    val category: String,
    val description: String,
    val amount: Long,
    val recordedBy: String = "Admin",
    val createdAt: String
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val actorName: String,
    val actorRole: String,
    val action: String,
    val targetSummary: String,
    val createdAt: String
)

@Entity(tableName = "ppob_products")
data class PpobProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String, // Pulsa, Paket Data, Token PLN
    val brand: String,
    val sku: String,
    val name: String,
    val buyPrice: Long,
    val sellPrice: Long
)
