package com.northfield.slabgauge.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.northfield.slabgauge.data.prefs.SlabGaugePreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ProPlanProduct(
    val productId: String,
    val productType: String,
    val fallbackPrice: String,
) {
    YEARLY("slabgauge_pro_yearly", BillingClient.ProductType.SUBS, "$29.99"),
    MONTHLY("slabgauge_pro_monthly", BillingClient.ProductType.SUBS, "$4.99"),
    LIFETIME("slabgauge_pro_lifetime", BillingClient.ProductType.INAPP, "$49.99"),
}

data class BillingProductOffer(
    val plan: ProPlanProduct,
    val formattedPrice: String,
    val productDetails: ProductDetails?,
    val offerToken: String?,
)

data class EntitlementState(
    val isPro: Boolean = false,
    val isProFromBilling: Boolean = false,
    val isDebugPreview: Boolean = false,
    val isPendingPurchase: Boolean = false,
    val statusMessage: String? = null,
    val offers: List<BillingProductOffer> = ProPlanProduct.entries.map {
        BillingProductOffer(it, it.fallbackPrice, null, null)
    },
)

class BillingRepository(
    context: Context,
    private val preferences: SlabGaugePreferences,
) : PurchasesUpdatedListener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val appContext = context.applicationContext

    private val internalBillingState = MutableStateFlow(EntitlementState())
    private var hasActiveSubsPurchase = false
    private var hasActiveInAppPurchase = false

    val entitlementState: StateFlow<EntitlementState> = combine(
        internalBillingState,
        preferences.stateFlow,
    ) { billing, prefs ->
        val billingActive = billing.isProFromBilling || prefs.billingProActive
        billing.copy(
            isPro = billingActive || prefs.debugProPreviewEnabled,
            isProFromBilling = billingActive,
            isDebugPreview = prefs.debugProPreviewEnabled,
        )
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = EntitlementState(),
    )

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build(),
        )
        .build()

    fun startConnection() {
        if (billingClient.isReady) {
            refreshAll()
            return
        }
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(result: BillingResult) {
                        if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                            refreshAll()
                        }
                    }

                    override fun onBillingServiceDisconnected() = Unit
                },
            )
        }
    }

    fun refreshPurchases() {
        if (billingClient.isReady) {
            queryActivePurchases()
        } else {
            startConnection()
        }
    }

    fun restorePurchases() {
        internalBillingState.update { it.copy(statusMessage = null) }
        refreshPurchases()
    }

    fun setDebugProPreview(enabled: Boolean) {
        scope.launch {
            preferences.setDebugProPreview(enabled)
        }
    }

    fun launchPurchaseFlow(
        activity: Activity,
        plan: ProPlanProduct,
    ): Boolean {
        val currentOffer = internalBillingState.value.offers.firstOrNull { it.plan == plan }
        val details = currentOffer?.productDetails
        if (!billingClient.isReady || details == null) {
            internalBillingState.update {
                it.copy(statusMessage = "Store catalog unavailable offline. Use Debug Pro Preview in Settings to test.")
            }
            return false
        }
        val productDetailsParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (plan.productType == BillingClient.ProductType.SUBS) {
            val token = currentOffer.offerToken ?: return false
            productDetailsParamsBuilder.setOfferToken(token)
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productDetailsParamsBuilder.build()))
            .build()
        val result = billingClient.launchBillingFlow(activity, flowParams)
        return result.responseCode == BillingClient.BillingResponseCode.OK
    }

    override fun onPurchasesUpdated(
        result: BillingResult,
        purchases: MutableList<Purchase>?,
    ) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                purchases?.let { handlePurchases(it, isSubs = null) }
                queryActivePurchases()
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                internalBillingState.update { it.copy(statusMessage = null) }
            }
            else -> {
                internalBillingState.update {
                    val msg = result.debugMessage.ifBlank {
                        "Purchase update code ${result.responseCode}"
                    }
                    it.copy(statusMessage = msg)
                }
            }
        }
    }

    private fun refreshAll() {
        queryCatalog()
        queryActivePurchases()
    }

    private fun queryCatalog() {
        val subProducts = ProPlanProduct.entries
            .filter { it.productType == BillingClient.ProductType.SUBS }
            .map {
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(it.productId)
                    .setProductType(BillingClient.ProductType.SUBS)
                    .build()
            }
        val inAppProducts = ProPlanProduct.entries
            .filter { it.productType == BillingClient.ProductType.INAPP }
            .map {
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(it.productId)
                    .setProductType(BillingClient.ProductType.INAPP)
                    .build()
            }

        if (subProducts.isNotEmpty()) {
            val subParams = QueryProductDetailsParams.newBuilder().setProductList(subProducts).build()
            billingClient.queryProductDetailsAsync(subParams) { result, detailsResult ->
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    mergeProductDetails(detailsResult.productDetailsList)
                }
            }
        }
        if (inAppProducts.isNotEmpty()) {
            val inAppParams = QueryProductDetailsParams.newBuilder().setProductList(inAppProducts).build()
            billingClient.queryProductDetailsAsync(inAppParams) { result, detailsResult ->
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    mergeProductDetails(detailsResult.productDetailsList)
                }
            }
        }
    }

    private fun mergeProductDetails(detailsList: List<ProductDetails>) {
        if (detailsList.isEmpty()) return
        internalBillingState.update { state ->
            val updatedOffers = state.offers.map { existing ->
                val match = detailsList.firstOrNull { it.productId == existing.plan.productId }
                if (match == null) {
                    existing
                } else {
                    val subOffer = match.subscriptionOfferDetails?.firstOrNull()
                    val formatted = subOffer?.pricingPhases?.pricingPhaseList?.firstOrNull()?.formattedPrice
                        ?: match.oneTimePurchaseOfferDetails?.formattedPrice
                        ?: existing.formattedPrice
                    existing.copy(
                        formattedPrice = formatted,
                        productDetails = match,
                        offerToken = subOffer?.offerToken,
                    )
                }
            }
            state.copy(offers = updatedOffers)
        }
    }

    private fun queryActivePurchases() {
        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        billingClient.queryPurchasesAsync(subsParams) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                handlePurchases(purchases, isSubs = true)
            }
        }

        val inAppParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        billingClient.queryPurchasesAsync(inAppParams) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                handlePurchases(purchases, isSubs = false)
            }
        }
    }

    private fun handlePurchases(
        purchases: List<Purchase>,
        isSubs: Boolean?,
    ) {
        val proIds = ProPlanProduct.entries.map { it.productId }.toSet()
        var foundPurchased = false
        var foundPending = false
        for (purchase in purchases) {
            val matches = purchase.products.any { it in proIds }
            if (!matches) continue
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    foundPurchased = true
                    if (!purchase.isAcknowledged) {
                        val ackParams = AcknowledgePurchaseParams.newBuilder()
                            .setPurchaseToken(purchase.purchaseToken)
                            .build()
                        billingClient.acknowledgePurchase(ackParams) {}
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    foundPending = true
                }
                else -> Unit
            }
        }

        if (isSubs == true) {
            hasActiveSubsPurchase = foundPurchased
        } else if (isSubs == false) {
            hasActiveInAppPurchase = foundPurchased
        } else if (foundPurchased) {
            hasActiveSubsPurchase = true
        }

        val anyPro = hasActiveSubsPurchase || hasActiveInAppPurchase
        internalBillingState.update {
            it.copy(
                isProFromBilling = anyPro,
                isPendingPurchase = foundPending,
            )
        }
        scope.launch {
            preferences.setBillingProActive(anyPro)
        }
    }

    fun release() {
        runCatching { billingClient.endConnection() }
    }
}
