package com.alijaya.billing.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        PackageEntity::class,
        CustomerEntity::class,
        InvoiceEntity::class,
        VoucherBatchEntity::class,
        VoucherEntity::class,
        TicketEntity::class,
        RouterEntity::class,
        OltEntity::class,
        OdpEntity::class,
        AgentEntity::class,
        CollectorEntity::class,
        TechnicianEntity::class,
        CollectorPaymentEntity::class,
        AgentTransactionEntity::class,
        InventoryItemEntity::class,
        FinanceRecordEntity::class,
        AuditLogEntity::class,
        PpobProductEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BillingDatabase : RoomDatabase() {
    abstract fun billingDao(): BillingDao

    companion object {
        @Volatile
        private var INSTANCE: BillingDatabase? = null

        fun getInstance(context: Context): BillingDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BillingDatabase::class.java,
                    "billing_rtrw.db"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                getInstance(context).let { database ->
                                    SeedData.populate(database.billingDao())
                                }
                            }
                        }
                    })
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

object SeedData {
    suspend fun populate(dao: BillingDao) {
        if (dao.getPackagesOnce().isNotEmpty()) return

        dao.insertPackages(
            listOf(
                PackageEntity(
                    id = 1,
                    name = "Home Fiber 20 Mbps",
                    price = 175000,
                    promoPrice = 140000,
                    promoCycles = 3,
                    speedDownMbps = 20,
                    speedUpMbps = 10,
                    speedLabel = "20 Mbps",
                    billingType = "monthly",
                    profileMikrotik = "pppoe-20m",
                    usePpn = false,
                    prorateFirstInvoice = true,
                    description = "Affordable family 20 Mbps unlimited plan + 3-month intro promo"
                ),
                PackageEntity(
                    id = 2,
                    name = "Family Plus 35 Mbps",
                    price = 250000,
                    promoPrice = 200000,
                    promoCycles = 2,
                    speedDownMbps = 35,
                    speedUpMbps = 15,
                    speedLabel = "35 Mbps",
                    billingType = "monthly",
                    profileMikrotik = "pppoe-35m",
                    jamKalongEnabled = true,
                    jamKalongProfileMalam = "pppoe-50m-night",
                    usePpn = true,
                    ppnPercentage = 11.0,
                    prorateFirstInvoice = true,
                    description = "4K streaming & remote work with Night Boost 00:00–06:00"
                ),
                PackageEntity(
                    id = 3,
                    name = "Gamer Pro 50 Mbps",
                    price = 350000,
                    speedDownMbps = 50,
                    speedUpMbps = 25,
                    speedLabel = "50 Mbps",
                    billingType = "monthly",
                    profileMikrotik = "pppoe-50m",
                    fupEnabled = true,
                    fupLimitGb = 1000,
                    fupProfileTurun = "pppoe-15m-fup",
                    usePpn = true,
                    ppnPercentage = 11.0,
                    prorateFirstInvoice = true,
                    description = "Low-latency gaming routing + 1000 GB FUP threshold"
                ),
                PackageEntity(
                    id = 4,
                    name = "Business Dedicated 100 Mbps",
                    price = 650000,
                    speedDownMbps = 100,
                    speedUpMbps = 50,
                    speedLabel = "100 Mbps",
                    billingType = "monthly",
                    profileMikrotik = "pppoe-100m",
                    usePpn = true,
                    ppnPercentage = 11.0,
                    useUso = true,
                    usoPercentage = 1.75,
                    prorateFirstInvoice = true,
                    description = "Priority symmetrical business bandwidth + VAT & USO"
                ),
                PackageEntity(
                    id = 5,
                    name = "Hotspot Voucher 24 Hours",
                    price = 5000,
                    speedDownMbps = 10,
                    speedUpMbps = 5,
                    speedLabel = "10 Mbps",
                    billingType = "voucher",
                    profileMikrotik = "hs-24h",
                    isHotspot = true,
                    prorateFirstInvoice = false,
                    description = "Prepaid 24-hour Wi-Fi hotspot voucher"
                )
            )
        )

        dao.insertRouters(
            listOf(
                RouterEntity(
                    id = 1,
                    name = "CCR-Core-Batam",
                    host = "192.168.10.1",
                    port = 8728,
                    username = "api-billing",
                    isActive = true,
                    isDefault = true,
                    connectionStatus = "online",
                    activePppoeCount = 142,
                    activeHotspotCount = 38,
                    cpuLoadPercent = 19,
                    notes = "Primary BGP + PPPoE Concentrator"
                ),
                RouterEntity(
                    id = 2,
                    name = "RB4011-Bengkong",
                    host = "192.168.20.1",
                    port = 8728,
                    username = "api-billing",
                    isActive = true,
                    isDefault = false,
                    connectionStatus = "online",
                    activePppoeCount = 64,
                    activeHotspotCount = 21,
                    cpuLoadPercent = 27,
                    notes = "Bengkong & Sadai distribution node"
                ),
                RouterEntity(
                    id = 3,
                    name = "RB750Gr3-Nongsa",
                    host = "192.168.30.1",
                    port = 8728,
                    username = "api-billing",
                    isActive = true,
                    isDefault = false,
                    connectionStatus = "warning",
                    activePppoeCount = 28,
                    activeHotspotCount = 14,
                    cpuLoadPercent = 62,
                    notes = "Nongsa coastal relay node"
                )
            )
        )

        dao.insertOlts(
            listOf(
                OltEntity(
                    id = 1,
                    name = "OLT-ZTE-C320-Core",
                    host = "10.10.1.2",
                    snmpCommunity = "alijaya-ro",
                    snmpPort = 161,
                    brand = "ZTE",
                    model = "C320",
                    totalPorts = 16,
                    onlineOnus = 128,
                    totalOnus = 134,
                    isActive = true
                ),
                OltEntity(
                    id = 2,
                    name = "OLT-HSGQ-EPON-02",
                    host = "10.10.2.2",
                    snmpCommunity = "public",
                    snmpPort = 161,
                    brand = "HSGQ",
                    model = "E08R",
                    totalPorts = 8,
                    onlineOnus = 61,
                    totalOnus = 65,
                    isActive = true
                )
            )
        )

        dao.insertOdps(
            listOf(
                OdpEntity(1, "ODP-BC-01", "Batam Center", 1.1284, 104.0532, 8, 6, 1, "Engku Putri Block A"),
                OdpEntity(2, "ODP-BC-02", "Batam Center", 1.1312, 104.0581, 16, 11, 1, "Dutamas Estate Phase 2"),
                OdpEntity(3, "ODP-BK-01", "Bengkong", 1.1520, 104.0270, 8, 7, 2, "Bengkong Indah St."),
                OdpEntity(4, "ODP-NG-01", "Nongsa", 1.1685, 104.0912, 8, 4, 2, "Nongsa Sambau Sector")
            )
        )

        dao.insertCustomers(
            listOf(
                CustomerEntity(
                    id = 1,
                    noPelanggan = "ALJ-0001",
                    name = "Budi Santoso",
                    phone = "081234567890",
                    email = "budi@alijaya.net",
                    address = "Dutamas Residence Block C4 No. 12, Batam Center",
                    packageId = 1,
                    pppoeUsername = "budi_dutamas",
                    wifiSsid = "ALJ_Budi_Home",
                    ontModel = "ZTE F609 v3",
                    ontRxPower = "-19.8 dBm",
                    ontUptime = "6d 09:42:11",
                    ontIp = "10.20.1.14",
                    ontOnline = true,
                    installDate = "2026-09-05",
                    isolateDay = 20,
                    status = "active",
                    promoCyclesUsed = 2,
                    balance = 75000,
                    latitude = 1.1292,
                    longitude = 104.0545,
                    odpId = 1,
                    routerId = 1,
                    areaName = "Batam Center"
                ),
                CustomerEntity(
                    id = 2,
                    noPelanggan = "ALJ-0002",
                    name = "Siti Aminah",
                    phone = "081299887766",
                    address = "Bengkong Indah 2 Block F No. 7",
                    packageId = 2,
                    pppoeUsername = "siti_bengkong",
                    wifiSsid = "ALJ_Siti_5G",
                    ontModel = "Huawei HG8245H5",
                    ontRxPower = "-22.1 dBm",
                    ontUptime = "3d 18:10:04",
                    ontIp = "10.20.2.25",
                    ontOnline = true,
                    installDate = "2026-10-12",
                    isolateDay = 20,
                    status = "active",
                    promoCyclesUsed = 1,
                    balance = 25000,
                    latitude = 1.1531,
                    longitude = 104.0285,
                    odpId = 3,
                    routerId = 2,
                    areaName = "Bengkong"
                ),
                CustomerEntity(
                    id = 3,
                    noPelanggan = "ALJ-0003",
                    name = "Hendra Wijaya",
                    phone = "081377665544",
                    address = "Nongsa Block K No. 22",
                    packageId = 1,
                    pppoeUsername = "hendra_nongsa",
                    wifiSsid = "Hendra_WiFi",
                    ontModel = "ZTE F670L",
                    ontRxPower = "-26.9 dBm",
                    ontUptime = "0d 00:00:00",
                    ontIp = "0.0.0.0",
                    ontOnline = false,
                    installDate = "2026-07-18",
                    isolateDay = 15,
                    status = "suspended",
                    promoCyclesUsed = 3,
                    balance = 0,
                    latitude = 1.1695,
                    longitude = 104.0928,
                    odpId = 4,
                    routerId = 3,
                    areaName = "Nongsa",
                    notes = "Auto-suspended: 2 overdue invoices"
                ),
                CustomerEntity(
                    id = 4,
                    noPelanggan = "ALJ-0004",
                    name = "Rina Kusuma",
                    phone = "085211223344",
                    address = "Taman Marchelia No. 8, Batam Center",
                    packageId = 3,
                    pppoeUsername = "rina_gamer",
                    wifiSsid = "Rina_Pro50",
                    ontModel = "Fiberhome HG6145F",
                    ontRxPower = "-18.4 dBm",
                    ontUptime = "12d 04:55:31",
                    ontIp = "10.20.1.33",
                    ontOnline = true,
                    installDate = "2026-06-01",
                    isolateDay = 20,
                    status = "deferred",
                    promoCyclesUsed = 0,
                    balance = 10000,
                    latitude = 1.1324,
                    longitude = 104.0596,
                    odpId = 2,
                    routerId = 1,
                    areaName = "Batam Center",
                    notes = "Temporarily unsuspended until payday"
                ),
                CustomerEntity(
                    id = 5,
                    noPelanggan = "ALJ-0005",
                    name = "Prosperity Coffee Shop",
                    phone = "081166554433",
                    address = "Greenland Shophouse Block J No. 3, Batam Center",
                    packageId = 4,
                    pppoeUsername = "coffee_prosperity",
                    wifiSsid = "CoffeeShop_Guest",
                    ontModel = "Huawei EG8145V5",
                    ontRxPower = "-17.9 dBm",
                    ontUptime = "19d 11:02:49",
                    ontIp = "10.20.1.88",
                    ontOnline = true,
                    installDate = "2026-05-03",
                    isolateDay = 25,
                    status = "active",
                    promoCyclesUsed = 0,
                    balance = 150000,
                    latitude = 1.1275,
                    longitude = 104.0518,
                    odpId = 1,
                    routerId = 1,
                    areaName = "Batam Center"
                ),
                CustomerEntity(
                    id = 6,
                    noPelanggan = "ALJ-0006",
                    name = "Agus Salim",
                    phone = "082199001122",
                    address = "Bengkong Harapan 1 No. 19",
                    packageId = 2,
                    pppoeUsername = "agus_harapan",
                    wifiSsid = "Agus_HomeNet",
                    ontModel = "ZTE F609",
                    ontRxPower = "-23.2 dBm",
                    ontUptime = "4d 02:18:10",
                    ontIp = "10.20.2.41",
                    ontOnline = true,
                    installDate = "2026-11-18",
                    isolateDay = 20,
                    status = "active",
                    promoCyclesUsed = 1,
                    balance = 0,
                    latitude = 1.1508,
                    longitude = 104.0254,
                    odpId = 3,
                    routerId = 2,
                    areaName = "Bengkong"
                )
            )
        )

        dao.insertInvoices(
            listOf(
                InvoiceEntity(
                    id = 1,
                    invoiceNo = "INV-202612-0001",
                    customerId = 1,
                    periodMonth = 12,
                    periodYear = 2026,
                    amount = 140000,
                    status = "pending",
                    qrisUniqueCode = 142,
                    dueDate = "2026-12-20",
                    notes = "AUTO: Promo Price Cycle 3/3",
                    createdAt = "2026-12-01 08:00"
                ),
                InvoiceEntity(
                    id = 2,
                    invoiceNo = "INV-202611-0001",
                    customerId = 1,
                    periodMonth = 11,
                    periodYear = 2026,
                    amount = 140000,
                    status = "paid",
                    qrisUniqueCode = 215,
                    dueDate = "2026-11-20",
                    paidAt = "2026-11-15 14:22",
                    paidByName = "Instant QRIS",
                    paymentMethod = "qris",
                    paymentGateway = "midtrans",
                    notes = "AUTO: Promo Price Cycle 2/3",
                    createdAt = "2026-11-01 08:00"
                ),
                InvoiceEntity(
                    id = 3,
                    invoiceNo = "INV-202612-0002",
                    customerId = 2,
                    periodMonth = 12,
                    periodYear = 2026,
                    amount = 222000,
                    status = "pending",
                    qrisUniqueCode = 308,
                    dueDate = "2026-12-20",
                    notes = "AUTO: Promo 2/2 | VAT 11%",
                    createdAt = "2026-12-01 08:00"
                ),
                InvoiceEntity(
                    id = 4,
                    invoiceNo = "INV-202611-0003",
                    customerId = 3,
                    periodMonth = 11,
                    periodYear = 2026,
                    amount = 175000,
                    status = "pending",
                    qrisUniqueCode = 119,
                    dueDate = "2026-11-15",
                    notes = "Prior month overdue (Suspended)",
                    createdAt = "2026-11-01 08:00"
                ),
                InvoiceEntity(
                    id = 5,
                    invoiceNo = "INV-202612-0003",
                    customerId = 3,
                    periodMonth = 12,
                    periodYear = 2026,
                    amount = 175000,
                    status = "pending",
                    qrisUniqueCode = 407,
                    dueDate = "2026-12-15",
                    notes = "Current cycle invoice",
                    createdAt = "2026-12-01 08:00"
                ),
                InvoiceEntity(
                    id = 6,
                    invoiceNo = "INV-202612-0004",
                    customerId = 4,
                    periodMonth = 12,
                    periodYear = 2026,
                    amount = 388500,
                    status = "pending",
                    qrisUniqueCode = 511,
                    dueDate = "2026-12-20",
                    notes = "AUTO: VAT 11% (Deferred)",
                    createdAt = "2026-12-01 08:00"
                ),
                InvoiceEntity(
                    id = 7,
                    invoiceNo = "INV-202612-0005",
                    customerId = 5,
                    periodMonth = 12,
                    periodYear = 2026,
                    amount = 732875,
                    status = "paid",
                    qrisUniqueCode = 104,
                    dueDate = "2026-12-25",
                    paidAt = "2026-12-04 10:15",
                    paidByName = "Admin Cashier",
                    paymentMethod = "cash",
                    notes = "AUTO: VAT 11% | USO 1.75%",
                    createdAt = "2026-12-01 08:00"
                ),
                InvoiceEntity(
                    id = 8,
                    invoiceNo = "INV-202612-0006",
                    customerId = 6,
                    periodMonth = 12,
                    periodYear = 2026,
                    amount = 222000,
                    status = "pending",
                    qrisUniqueCode = 289,
                    dueDate = "2026-12-20",
                    notes = "Awaiting collector approval",
                    createdAt = "2026-12-01 08:00"
                )
            )
        )

        dao.insertVoucherBatches(
            listOf(
                VoucherBatchEntity(1, "HS-3HR-2K", 2000, "3 Hours", 6, 2, "3H", "voucher", "vc-admin", "2026-12-01"),
                VoucherBatchEntity(2, "HS-24HR-5K", 5000, "1 Day", 6, 1, "1D", "voucher", "vc-admin", "2026-12-03")
            )
        )

        dao.insertVouchers(
            listOf(
                VoucherEntity(1, 1, "3HK7M2", "3HK7M2", "HS-3HR-2K", 2000, "3 Hours", "sold", "0812334455", "Agent Rina", "2026-12-01"),
                VoucherEntity(2, 1, "3HP9X4", "3HP9X4", "HS-3HR-2K", 2000, "3 Hours", "sold", "0812991122", "Agent Rina", "2026-12-01"),
                VoucherEntity(3, 1, "3HR4N8", "3HR4N8", "HS-3HR-2K", 2000, "3 Hours", "available", "", "", "2026-12-01"),
                VoucherEntity(4, 1, "3HW6T5", "3HW6T5", "HS-3HR-2K", 2000, "3 Hours", "available", "", "", "2026-12-01"),
                VoucherEntity(5, 2, "1DB8Q3", "1DB8Q3", "HS-24HR-5K", 5000, "1 Day", "sold", "0852778899", "Admin", "2026-12-03"),
                VoucherEntity(6, 2, "1DC2Y7", "1DC2Y7", "HS-24HR-5K", 5000, "1 Day", "available", "", "", "2026-12-03"),
                VoucherEntity(7, 2, "1DF5V9", "1DF5V9", "HS-24HR-5K", 5000, "1 Day", "available", "", "", "2026-12-03"),
                VoucherEntity(8, 2, "1DG9Z2", "1DG9Z2", "HS-24HR-5K", 5000, "1 Day", "available", "", "", "2026-12-03")
            )
        )

        dao.insertAgents(
            listOf(
                AgentEntity(1, "Maju Cell Kiosk (Rina)", "081288990011", "agent_rina", "123456", 850000, 5.0, "active"),
                AgentEntity(2, "Bengkong Net Partner (Dedi)", "081399001122", "agent_dedi", "123456", 420000, 7.0, "active")
            )
        )

        dao.insertCollectors(
            listOf(
                CollectorEntity(1, "Andi Saputra", "081270001111", "collector_andi", "123456", "Batam Center", "active"),
                CollectorEntity(2, "Rahmat Hidayat", "081270002222", "collector_rahmat", "123456", "Bengkong & Nongsa", "active")
            )
        )

        dao.insertTechnicians(
            listOf(
                TechnicianEntity(1, "Fajar Pratama", "081260001111", "tech_fajar", "123456", "Batam Center", "active", "2026-12-07 08:05 (Checked In)"),
                TechnicianEntity(2, "Dimas Setiawan", "081260002222", "tech_dimas", "123456", "Bengkong & Nongsa", "active", "Not Checked In")
            )
        )

        dao.insertTickets(
            listOf(
                TicketEntity(
                    id = 1,
                    ticketNo = "TKT-202612-001",
                    customerId = 1,
                    customerName = "Budi Santoso",
                    customerPhone = "081234567890",
                    customerAddress = "Dutamas Residence Block C4 No. 12",
                    subject = "Slow speed during evening peak hours",
                    message = "Download speed drops below 5 Mbps after 20:00.",
                    status = "in_progress",
                    priority = "high",
                    category = "technical",
                    assignedTechId = 1,
                    assignedTechName = "Fajar Pratama",
                    technicianNotes = "Inspecting optical attenuation on ODP-BC-01 patchcord.",
                    createdAt = "2026-12-06 20:15",
                    updatedAt = "2026-12-07 07:45"
                ),
                TicketEntity(
                    id = 2,
                    ticketNo = "TKT-202612-002",
                    customerId = 3,
                    customerName = "Hendra Wijaya",
                    customerPhone = "081377665544",
                    customerAddress = "Nongsa Block K No. 22",
                    subject = "Blinking red LOS indicator on ONT",
                    message = "Modem LOS LED started blinking red after heavy rain yesterday.",
                    status = "open",
                    priority = "urgent",
                    category = "outage",
                    createdAt = "2026-12-07 06:30",
                    updatedAt = "2026-12-07 06:30"
                ),
                TicketEntity(
                    id = 3,
                    ticketNo = "TKT-202612-003",
                    customerId = 2,
                    customerName = "Siti Aminah",
                    customerPhone = "081299887766",
                    customerAddress = "Bengkong Indah 2 Block F No. 7",
                    subject = "Change Wi-Fi Password & Relocate ONT",
                    message = "Please help move the fiber modem to the living room.",
                    status = "resolved",
                    priority = "normal",
                    category = "installation",
                    assignedTechId = 2,
                    assignedTechName = "Dimas Setiawan",
                    technicianNotes = "Relocated dropcore 10m; optical RX -22.1 dBm normal.",
                    rating = 5,
                    createdAt = "2026-12-04 10:00",
                    updatedAt = "2026-12-05 14:20"
                )
            )
        )

        dao.insertCollectorPayments(
            listOf(
                CollectorPaymentEntity(
                    id = 1,
                    invoiceId = 8,
                    customerId = 6,
                    customerName = "Agus Salim",
                    periodLabel = "12/2026",
                    amount = 222000,
                    collectorId = 1,
                    collectorName = "Andi Saputra",
                    note = "Cash collected directly at customer residence",
                    status = "pending",
                    submittedAt = "2026-12-07 09:15"
                ),
                CollectorPaymentEntity(
                    id = 2,
                    invoiceId = 2,
                    customerId = 1,
                    customerName = "Budi Santoso",
                    periodLabel = "11/2026",
                    amount = 140000,
                    collectorId = 1,
                    collectorName = "Andi Saputra",
                    note = "Paid via collector bank transfer",
                    status = "approved",
                    submittedAt = "2026-11-15 13:10",
                    reviewedAt = "2026-11-15 14:22"
                )
            )
        )

        dao.insertAgentTransactions(
            listOf(
                AgentTransactionEntity(1, "agent", 1, "voucher", "Voucher HS-3HR-2K", "0812334455", "Code: 3HK7M2", 1600, 400, "success", "2026-12-06 16:40"),
                AgentTransactionEntity(2, "agent", 1, "pulsa", "Telkomsel 25,000", "081234567890", "SN: 882194021", 25200, 1300, "success", "2026-12-06 18:05"),
                AgentTransactionEntity(3, "customer", 1, "topup", "Customer Wallet Top-Up", "ALJ-0001", "Via Instant QRIS", 75000, 0, "success", "2026-12-05 11:20")
            )
        )

        dao.insertInventoryItems(
            listOf(
                InventoryItemEntity(1, "ONT / Modem", "ONT ZTE F609 v3 (Refurbished)", "ONT-ZTE-609", "unit", 14, 5, 165000, "Main Warehouse"),
                InventoryItemEntity(2, "ONT / Modem", "ONT Dual Band ZTE F670L", "ONT-ZTE-670", "unit", 3, 5, 295000, "Main Warehouse"),
                InventoryItemEntity(3, "Fiber Cable", "Dropcore 1 Core 1000m", "FO-DC-1000", "roll", 2, 3, 580000, "Main Warehouse"),
                InventoryItemEntity(4, "FO Accessories", "Fast Connector SC/UPC", "ACC-FC-SC", "pcs", 45, 20, 4500, "Tech Field Kit")
            )
        )

        dao.insertFinanceRecords(
            listOf(
                FinanceRecordEntity(1, "cash_in", "New Installation", "Registration fees for 2 Batam Center customers", 300000, "Admin Cashier", "2026-12-02 15:00"),
                FinanceRecordEntity(2, "cash_in", "Voucher Sales", "Bengkong agent voucher stock settlement", 250000, "Admin Cashier", "2026-12-05 17:30"),
                FinanceRecordEntity(3, "expense", "Upstream Bandwidth", "December Metro-E transit payment", 2500000, "Owner", "2026-12-01 09:00"),
                FinanceRecordEntity(4, "expense", "Field Operations", "Fuel & technician splicing toolkit", 185000, "Admin", "2026-12-06 13:45")
            )
        )

        dao.insertPpobProducts(
            listOf(
                PpobProductEntity(1, "Mobile Credit", "Telkomsel", "TSEL10", "Telkomsel 10,000", 10350, 11500),
                PpobProductEntity(2, "Mobile Credit", "Telkomsel", "TSEL25", "Telkomsel 25,000", 25100, 26500),
                PpobProductEntity(3, "Mobile Credit", "XL / Axis", "XL25", "XL 25,000", 24900, 26500),
                PpobProductEntity(4, "Mobile Credit", "Indosat", "ISAT50", "Indosat 50,000", 49500, 51500),
                PpobProductEntity(5, "Data Plan", "Telkomsel", "TDATA15", "Combo Sakti 15 GB", 48000, 52000),
                PpobProductEntity(6, "Data Plan", "XL / Axis", "XDATA30", "Xtra Combo 30 GB", 62000, 67000),
                PpobProductEntity(7, "Electricity Token", "PLN Prepaid", "PLN20", "Power Token 20,000", 20250, 22500),
                PpobProductEntity(8, "Electricity Token", "PLN Prepaid", "PLN50", "Power Token 50,000", 50250, 52500),
                PpobProductEntity(9, "Electricity Token", "PLN Prepaid", "PLN100", "Power Token 100,000", 100250, 102500)
            )
        )

        dao.insertAuditLogs(
            listOf(
                AuditLogEntity(1, "Admin", "admin", "GENERATE_BULK_INVOICE", "Issued 12/2026 invoices for 6 customers", "2026-12-01 08:00"),
                AuditLogEntity(2, "Fajar Pratama", "tech", "TICKET_TAKE", "Assigned ticket TKT-202612-001 (Budi Santoso)", "2026-12-07 07:45"),
                AuditLogEntity(3, "Andi Saputra", "collector", "COLLECTOR_SUBMIT", "Agus Salim cash collection Rp 222,000 awaiting approval", "2026-12-07 09:15")
            )
        )
    }
}
