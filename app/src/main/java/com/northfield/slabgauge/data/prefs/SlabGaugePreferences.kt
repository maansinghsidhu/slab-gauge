package com.northfield.slabgauge.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.northfield.slabgauge.domain.model.GradingCompany
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.slabGaugeDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "slabgauge_prefs",
)

data class AppPreferencesState(
    val dynamicColorEnabled: Boolean = false,
    val defaultCompany: GradingCompany = GradingCompany.PSA,
    val debugProPreviewEnabled: Boolean = false,
    val billingProActive: Boolean = false,
    val lastSyncEpochMs: Long = 0L,
)

class SlabGaugePreferences(context: Context) {
    private val store = context.applicationContext.slabGaugeDataStore

    private object Keys {
        val dynamicColor = booleanPreferencesKey("dynamic_color_enabled")
        val defaultCompany = stringPreferencesKey("default_company")
        val debugProPreview = booleanPreferencesKey("debug_pro_preview_enabled")
        val billingProActive = booleanPreferencesKey("billing_pro_active")
        val lastSyncEpoch = longPreferencesKey("last_sync_epoch_ms")
    }

    val stateFlow: Flow<AppPreferencesState> = store.data
        .map { prefs ->
            val company = runCatching {
                GradingCompany.valueOf(prefs[Keys.defaultCompany] ?: GradingCompany.PSA.name)
            }.getOrDefault(GradingCompany.PSA)
            AppPreferencesState(
                dynamicColorEnabled = prefs[Keys.dynamicColor] ?: false,
                defaultCompany = company,
                debugProPreviewEnabled = prefs[Keys.debugProPreview] ?: false,
                billingProActive = prefs[Keys.billingProActive] ?: false,
                lastSyncEpochMs = prefs[Keys.lastSyncEpoch] ?: 0L,
            )
        }
        .flowOn(Dispatchers.IO)

    suspend fun getSnapshot(): AppPreferencesState = withContext(Dispatchers.IO) {
        stateFlow.first()
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            store.edit { it[Keys.dynamicColor] = enabled }
        }
    }

    suspend fun setDefaultCompany(company: GradingCompany) {
        withContext(Dispatchers.IO) {
            store.edit { it[Keys.defaultCompany] = company.name }
        }
    }

    suspend fun setDebugProPreview(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            store.edit { it[Keys.debugProPreview] = enabled }
        }
    }

    suspend fun setBillingProActive(active: Boolean) {
        withContext(Dispatchers.IO) {
            store.edit { it[Keys.billingProActive] = active }
        }
    }

    suspend fun setLastSyncEpoch(epochMs: Long) {
        withContext(Dispatchers.IO) {
            store.edit { it[Keys.lastSyncEpoch] = epochMs }
        }
    }
}
