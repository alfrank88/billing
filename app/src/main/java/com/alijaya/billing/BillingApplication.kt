package com.alijaya.billing

import android.app.Application
import com.alijaya.billing.data.local.AppPreferences
import com.alijaya.billing.data.local.BillingDatabase
import com.alijaya.billing.data.repository.BillingRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class BillingApplication : Application() {
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    val database by lazy { BillingDatabase.getInstance(this) }
    val preferences by lazy { AppPreferences(this) }
    val repository by lazy { BillingRepository(database.billingDao(), preferences) }

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch {
            repository.ensureSeeded()
        }
    }
}
