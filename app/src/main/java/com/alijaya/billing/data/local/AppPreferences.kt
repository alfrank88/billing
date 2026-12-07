package com.alijaya.billing.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.alijaya.billing.data.model.PortalRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "billing_rtrw_prefs")

data class SessionState(
    val isLoggedIn: Boolean = false,
    val role: PortalRole = PortalRole.CUSTOMER,
    val entityId: Int = 1,
    val userName: String = "Budi Santoso",
    val userPhone: String = "081234567890"
)

data class AppSettingsState(
    val serverUrl: String = "http://192.168.1.100:4000",
    val ispName: String = "Ali Jaya Net",
    val ispTagline: String = "Fast & Reliable Fiber Internet Service",
    val ispPhone: String = "0812-7000-8899",
    val ispAddress: String = "Engku Putri Business Center Block B No. 5, Batam",
    val qrisMerchantName: String = "ALI JAYA NET QRIS",
    val autoIsolateEnabled: Boolean = true,
    val collectorAutoApprove: Boolean = false,
    val whatsappGatewayEnabled: Boolean = true,
    val whatsappFooter: String = "Thank you for subscribing to Ali Jaya Net.",
    val bluetoothPrinterName: String = "RPP02N-Thermal-58mm",
    val bluetoothPaperSizeMm: Int = 58,
    val digiflazzSandbox: Boolean = false,
    val lastSyncMessage: String = "Local Integrated Mode (Room DB)"
)

class AppPreferences(private val context: Context) {

    private object Keys {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val ROLE = stringPreferencesKey("role")
        val ENTITY_ID = intPreferencesKey("entity_id")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_PHONE = stringPreferencesKey("user_phone")

        val SERVER_URL = stringPreferencesKey("server_url")
        val ISP_NAME = stringPreferencesKey("isp_name")
        val ISP_TAGLINE = stringPreferencesKey("isp_tagline")
        val ISP_PHONE = stringPreferencesKey("isp_phone")
        val ISP_ADDRESS = stringPreferencesKey("isp_address")
        val QRIS_MERCHANT = stringPreferencesKey("qris_merchant")
        val AUTO_ISOLATE = booleanPreferencesKey("auto_isolate")
        val COLLECTOR_AUTO_APPROVE = booleanPreferencesKey("collector_auto_approve")
        val WA_ENABLED = booleanPreferencesKey("wa_enabled")
        val WA_FOOTER = stringPreferencesKey("wa_footer")
        val PRINTER_NAME = stringPreferencesKey("printer_name")
        val PRINTER_SIZE = intPreferencesKey("printer_size")
        val DIGIFLAZZ_SANDBOX = booleanPreferencesKey("digiflazz_sandbox")
        val LAST_SYNC_MSG = stringPreferencesKey("last_sync_msg")
    }

    val sessionFlow: Flow<SessionState> = context.dataStore.data.map { prefs ->
        SessionState(
            isLoggedIn = prefs[Keys.IS_LOGGED_IN] ?: false,
            role = PortalRole.fromId(prefs[Keys.ROLE]),
            entityId = prefs[Keys.ENTITY_ID] ?: 1,
            userName = prefs[Keys.USER_NAME] ?: "Budi Santoso",
            userPhone = prefs[Keys.USER_PHONE] ?: "081234567890"
        )
    }

    val settingsFlow: Flow<AppSettingsState> = context.dataStore.data.map { prefs ->
        AppSettingsState(
            serverUrl = prefs[Keys.SERVER_URL] ?: "http://192.168.1.100:4000",
            ispName = prefs[Keys.ISP_NAME] ?: "Ali Jaya Net",
            ispTagline = prefs[Keys.ISP_TAGLINE] ?: "Fast & Reliable Fiber Internet Service",
            ispPhone = prefs[Keys.ISP_PHONE] ?: "0812-7000-8899",
            ispAddress = prefs[Keys.ISP_ADDRESS] ?: "Engku Putri Business Center Block B No. 5, Batam",
            qrisMerchantName = prefs[Keys.QRIS_MERCHANT] ?: "ALI JAYA NET QRIS",
            autoIsolateEnabled = prefs[Keys.AUTO_ISOLATE] ?: true,
            collectorAutoApprove = prefs[Keys.COLLECTOR_AUTO_APPROVE] ?: false,
            whatsappGatewayEnabled = prefs[Keys.WA_ENABLED] ?: true,
            whatsappFooter = prefs[Keys.WA_FOOTER] ?: "Thank you for subscribing to Ali Jaya Net.",
            bluetoothPrinterName = prefs[Keys.PRINTER_NAME] ?: "RPP02N-Thermal-58mm",
            bluetoothPaperSizeMm = prefs[Keys.PRINTER_SIZE] ?: 58,
            digiflazzSandbox = prefs[Keys.DIGIFLAZZ_SANDBOX] ?: false,
            lastSyncMessage = prefs[Keys.LAST_SYNC_MSG] ?: "Local Integrated Mode (Room DB)"
        )
    }

    suspend fun saveSession(role: PortalRole, entityId: Int, userName: String, userPhone: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = true
            prefs[Keys.ROLE] = role.id
            prefs[Keys.ENTITY_ID] = entityId
            prefs[Keys.USER_NAME] = userName
            prefs[Keys.USER_PHONE] = userPhone
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = false
        }
    }

    suspend fun updateServerUrl(url: String, syncStatus: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SERVER_URL] = url.trim().trimEnd('/')
            prefs[Keys.LAST_SYNC_MSG] = syncStatus
        }
    }

    suspend fun updateSettings(settings: AppSettingsState) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SERVER_URL] = settings.serverUrl.trim().trimEnd('/')
            prefs[Keys.ISP_NAME] = settings.ispName
            prefs[Keys.ISP_TAGLINE] = settings.ispTagline
            prefs[Keys.ISP_PHONE] = settings.ispPhone
            prefs[Keys.ISP_ADDRESS] = settings.ispAddress
            prefs[Keys.QRIS_MERCHANT] = settings.qrisMerchantName
            prefs[Keys.AUTO_ISOLATE] = settings.autoIsolateEnabled
            prefs[Keys.COLLECTOR_AUTO_APPROVE] = settings.collectorAutoApprove
            prefs[Keys.WA_ENABLED] = settings.whatsappGatewayEnabled
            prefs[Keys.WA_FOOTER] = settings.whatsappFooter
            prefs[Keys.PRINTER_NAME] = settings.bluetoothPrinterName
            prefs[Keys.PRINTER_SIZE] = settings.bluetoothPaperSizeMm
            prefs[Keys.DIGIFLAZZ_SANDBOX] = settings.digiflazzSandbox
            prefs[Keys.LAST_SYNC_MSG] = settings.lastSyncMessage
        }
    }
}
