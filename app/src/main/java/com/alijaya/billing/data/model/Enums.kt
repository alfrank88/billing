package com.alijaya.billing.data.model

enum class PortalRole(val id: String, val displayName: String, val shortBadge: String) {
    CUSTOMER("customer", "Customer Portal", "Customer"),
    AGENT("agent", "Agent & Reseller", "Agent"),
    TECH("tech", "Field Technician", "Technician"),
    COLLECTOR("collector", "Field Collector", "Collector"),
    ADMIN("admin", "Admin & Cashier", "Admin");

    companion object {
        fun fromId(id: String?): PortalRole = entries.firstOrNull { it.id == id } ?: CUSTOMER
    }
}

object CustomerStatuses {
    const val ACTIVE = "active"
    const val SUSPENDED = "suspended"
    const val DEFERRED = "deferred"
}

object InvoiceStatuses {
    const val PENDING = "pending"
    const val PAID = "paid"
    const val CANCELLED = "cancelled"
}

object TicketStatuses {
    const val OPEN = "open"
    const val IN_PROGRESS = "in_progress"
    const val RESOLVED = "resolved"
    const val CLOSED = "closed"
}

object ApprovalStatuses {
    const val PENDING = "pending"
    const val APPROVED = "approved"
    const val REJECTED = "rejected"
}
