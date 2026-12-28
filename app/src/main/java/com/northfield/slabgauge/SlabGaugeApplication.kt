package com.northfield.slabgauge

import android.app.Application
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.northfield.slabgauge.billing.BillingRepository
import com.northfield.slabgauge.data.ai.CardParallelAiAnalyzer
import com.northfield.slabgauge.data.cloud.CloudSyncManager
import com.northfield.slabgauge.data.local.SlabGaugeDatabase
import com.northfield.slabgauge.data.prefs.SlabGaugePreferences

class SlabGaugeApplication : Application(), DefaultLifecycleObserver {
    val database: SlabGaugeDatabase by lazy { SlabGaugeDatabase.getInstance(this) }
    val preferences: SlabGaugePreferences by lazy { SlabGaugePreferences(this) }
    val billingRepository: BillingRepository by lazy { BillingRepository(this, preferences) }
    val cloudSyncManager: CloudSyncManager by lazy {
        CloudSyncManager(this, database.slabGaugeDao(), preferences)
    }
    val aiAnalyzer: CardParallelAiAnalyzer by lazy { CardParallelAiAnalyzer(this) }

    override fun onCreate() {
        super<Application>.onCreate()
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
        billingRepository.startConnection()
        cloudSyncManager.refreshAccountState()
    }

    override fun onResume(owner: LifecycleOwner) {
        billingRepository.refreshPurchases()
        cloudSyncManager.refreshAccountState()
    }
}
