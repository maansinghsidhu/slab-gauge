package com.northfield.slabgauge.data.cloud

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.slabgauge.BuildConfig
import com.northfield.slabgauge.data.local.CardEntryEntity
import com.northfield.slabgauge.data.local.SlabGaugeDao
import com.northfield.slabgauge.data.prefs.SlabGaugePreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudAccountState(
    val isFirebaseConfigured: Boolean = false,
    val userId: String? = null,
    val email: String? = null,
    val displayName: String? = null,
    val isSyncing: Boolean = false,
    val statusMessage: String? = null,
)

class CloudSyncManager(
    context: Context,
    private val dao: SlabGaugeDao,
    private val preferences: SlabGaugePreferences,
) {
    private val appContext = context.applicationContext
    private val mutableAccountState = MutableStateFlow(CloudAccountState())
    val accountState: StateFlow<CloudAccountState> = mutableAccountState.asStateFlow()

    private fun isFirebaseReady(): Boolean = runCatching {
        FirebaseApp.getApps(appContext).isNotEmpty()
    }.getOrDefault(false)

    private fun tenantAuth(): FirebaseAuth? {
        if (!isFirebaseReady()) return null
        return runCatching {
            FirebaseAuth.getInstance().apply {
                tenantId = BuildConfig.FIREBASE_TENANT_ID
            }
        }.getOrNull()
    }

    private fun namedFirestore(): FirebaseFirestore? {
        if (!isFirebaseReady()) return null
        return runCatching {
            FirebaseFirestore.getInstance(
                FirebaseApp.getInstance(),
                BuildConfig.FIRESTORE_DATABASE_ID,
            )
        }.getOrNull()
    }

    fun refreshAccountState() {
        val configured = isFirebaseReady()
        val user = tenantAuth()?.currentUser
        mutableAccountState.update {
            it.copy(
                isFirebaseConfigured = configured,
                userId = user?.uid,
                email = user?.email,
                displayName = user?.displayName,
            )
        }
    }

    suspend fun signInWithGoogle(activity: Activity): Result<Unit> = withContext(Dispatchers.IO) {
        val auth = tenantAuth()
            ?: return@withContext Result.failure(IllegalStateException("Cloud sync is not provisioned in this build."))

        val webClientResId = appContext.resources.getIdentifier(
            "default_web_client_id",
            "string",
            appContext.packageName,
        )
        if (webClientResId == 0) {
            return@withContext Result.failure(IllegalStateException("OAuth web client ID is missing."))
        }
        val webClientId = appContext.getString(webClientResId)
        if (webClientId.isBlank()) {
            return@withContext Result.failure(IllegalStateException("OAuth web client ID is empty."))
        }

        runCatching {
            val credentialManager = CredentialManager.create(activity)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(false)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val response = credentialManager.getCredential(activity, request)
            val cred = response.credential
            if (cred is CustomCredential && cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleToken = GoogleIdTokenCredential.createFrom(cred.data)
                val firebaseCred = GoogleAuthProvider.getCredential(googleToken.idToken, null)
                auth.signInWithCredential(firebaseCred).await()
                refreshAccountState()
            } else {
                error("Unexpected credential type.")
            }
        }.onFailure { err ->
            mutableAccountState.update { it.copy(statusMessage = err.localizedMessage) }
        }
    }

    fun signOut() {
        tenantAuth()?.signOut()
        mutableAccountState.update {
            it.copy(userId = null, email = null, displayName = null, statusMessage = null)
        }
    }

    suspend fun syncBindersNow(): Result<Int> = withContext(Dispatchers.IO) {
        val auth = tenantAuth()
        val firestore = namedFirestore()
        val uid = auth?.currentUser?.uid
        if (auth == null || firestore == null || uid.isNullOrBlank()) {
            return@withContext Result.failure(
                IllegalStateException("Sign in with Google first to sync binders to cloud."),
            )
        }

        mutableAccountState.update { it.copy(isSyncing = true, statusMessage = null) }
        return@withContext runCatching {
            val localCards = dao.getAllCardsOnce()
            val collectionRef = firestore.collection("users")
                .document(uid)
                .collection("records")
                .document("card_entries")
                .collection("items")

            for (card in localCards) {
                val payload = mapOf(
                    "localId" to card.id,
                    "cardName" to card.cardName,
                    "setAndParallel" to card.setAndParallel,
                    "binderName" to card.binderName,
                    "targetCompany" to card.targetCompany,
                    "leftPct" to card.leftPct,
                    "rightPct" to card.rightPct,
                    "topPct" to card.topPct,
                    "bottomPct" to card.bottomPct,
                    "projectedGrade" to card.projectedGrade,
                    "cornersSubgrade" to card.cornersSubgrade,
                    "surfaceSubgrade" to card.surfaceSubgrade,
                    "edgesSubgrade" to card.edgesSubgrade,
                    "declaredValueUsd" to card.declaredValueUsd,
                    "queuedForSubmission" to card.queuedForSubmission,
                    "notes" to card.notes,
                    "aiTriageSummary" to card.aiTriageSummary,
                    "updatedAtEpochMs" to card.updatedAtEpochMs,
                )
                collectionRef.document("card_${card.id}").set(payload, SetOptions.merge()).await()
            }

            val snapshot = collectionRef.get().await()
            val existingById = localCards.associateBy { it.id }
            val mergedFromCloud = mutableListOf<CardEntryEntity>()
            for (doc in snapshot.documents) {
                val remoteId = doc.getLong("localId") ?: continue
                val remoteUpdated = doc.getLong("updatedAtEpochMs") ?: 0L
                val localMatch = existingById[remoteId]
                if (localMatch == null || remoteUpdated > localMatch.updatedAtEpochMs) {
                    mergedFromCloud.add(
                        CardEntryEntity(
                            id = if (localMatch != null) localMatch.id else 0L,
                            cardName = doc.getString("cardName").orEmpty(),
                            setAndParallel = doc.getString("setAndParallel").orEmpty(),
                            binderName = doc.getString("binderName") ?: "Main Binder",
                            targetCompany = doc.getString("targetCompany") ?: "PSA",
                            leftPct = doc.getDouble("leftPct") ?: 50.0,
                            rightPct = doc.getDouble("rightPct") ?: 50.0,
                            topPct = doc.getDouble("topPct") ?: 50.0,
                            bottomPct = doc.getDouble("bottomPct") ?: 50.0,
                            projectedGrade = doc.getDouble("projectedGrade") ?: 9.0,
                            cornersSubgrade = doc.getDouble("cornersSubgrade") ?: 9.5,
                            surfaceSubgrade = doc.getDouble("surfaceSubgrade") ?: 9.5,
                            edgesSubgrade = doc.getDouble("edgesSubgrade") ?: 9.5,
                            declaredValueUsd = doc.getDouble("declaredValueUsd") ?: 0.0,
                            queuedForSubmission = doc.getBoolean("queuedForSubmission") ?: false,
                            notes = doc.getString("notes").orEmpty(),
                            aiTriageSummary = doc.getString("aiTriageSummary").orEmpty(),
                            photoUri = localMatch?.photoUri,
                            updatedAtEpochMs = remoteUpdated,
                        ),
                    )
                }
            }
            if (mergedFromCloud.isNotEmpty()) {
                dao.upsertCards(mergedFromCloud)
            }

            val prefsSnapshot = preferences.getSnapshot()
            firestore.collection("users")
                .document(uid)
                .collection("preferences")
                .document("app_settings")
                .set(
                    mapOf(
                        "defaultCompany" to prefsSnapshot.defaultCompany.name,
                        "dynamicColorEnabled" to prefsSnapshot.dynamicColorEnabled,
                        "updatedAtEpochMs" to System.currentTimeMillis(),
                    ),
                    SetOptions.merge(),
                ).await()

            preferences.setLastSyncEpoch(System.currentTimeMillis())
            localCards.size
        }.also { result ->
            mutableAccountState.update { state ->
                state.copy(
                    isSyncing = false,
                    statusMessage = result.exceptionOrNull()?.localizedMessage,
                )
            }
        }
    }
}
