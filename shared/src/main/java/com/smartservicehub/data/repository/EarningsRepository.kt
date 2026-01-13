package com.smartservicehub.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.smartservicehub.data.models.Withdrawal
import com.smartservicehub.data.models.WithdrawalStatus
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.tasks.await

@Singleton
class EarningsRepository @Inject constructor(private val firestore: FirebaseFirestore) {
    suspend fun getTotalEarnings(): Result<Double> {
        return try {
            val snapshot =
                    firestore.collection("orders").whereEqualTo("status", "COMPLETED").get().await()
            val total = snapshot.documents.sumOf { it.getDouble("totalPrice") ?: 0.0 }
            Result.success(total)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAllWithdrawals(): Result<List<Withdrawal>> {
        return try {
            val snapshot = firestore.collection("withdrawals").get().await()
            val withdrawals = snapshot.documents.mapNotNull { it.toObject(Withdrawal::class.java) }
            Result.success(withdrawals)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateWithdrawalStatus(payoutId: String, status: WithdrawalStatus): Result<Unit> {
        return try {
            firestore
                    .collection("withdrawals")
                    .document(payoutId)
                    .update("status", status.name)
                    .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getProviderEarningsFlow(
            providerId: String
    ): kotlinx.coroutines.flow.Flow<com.smartservicehub.data.models.ProviderEarnings> =
            kotlinx.coroutines.flow.flow {
                try {
                    val snapshot =
                            firestore.collection("providers").document(providerId).get().await()
                    val provider =
                            snapshot.toObject(com.smartservicehub.data.models.Provider::class.java)
                    emit(provider?.earnings ?: com.smartservicehub.data.models.ProviderEarnings())
                } catch (e: Exception) {
                    emit(com.smartservicehub.data.models.ProviderEarnings())
                }
            }

    fun getProviderTransactionsFlow(
            providerId: String
    ): kotlinx.coroutines.flow.Flow<List<com.smartservicehub.data.models.Transaction>> =
            kotlinx.coroutines.flow.flow {
                try {
                    val snapshot =
                            firestore
                                    .collection("transactions")
                                    .whereEqualTo("providerId", providerId)
                                    .get()
                                    .await()
                    val transactions =
                            snapshot.documents.mapNotNull {
                                it.toObject(com.smartservicehub.data.models.Transaction::class.java)
                            }
                    emit(transactions)
                } catch (e: Exception) {
                    emit(emptyList())
                }
            }

    fun getProviderWithdrawalsFlow(
            providerId: String
    ): kotlinx.coroutines.flow.Flow<List<Withdrawal>> =
            kotlinx.coroutines.flow.flow {
                try {
                    val snapshot =
                            firestore
                                    .collection("withdrawals")
                                    .whereEqualTo("providerId", providerId)
                                    .get()
                                    .await()
                    val withdrawals =
                            snapshot.documents.mapNotNull { it.toObject(Withdrawal::class.java) }
                    emit(withdrawals)
                } catch (e: Exception) {
                    emit(emptyList())
                }
            }

    suspend fun requestWithdrawal(providerId: String, withdrawal: Withdrawal): Result<Unit> {
        return try {
            val withdrawalWithId =
                    if (withdrawal.payoutId.isEmpty()) {
                        withdrawal.copy(
                                payoutId = firestore.collection("withdrawals").document().id,
                                providerId = providerId
                        )
                    } else {
                        withdrawal.copy(providerId = providerId)
                    }
            firestore
                    .collection("withdrawals")
                    .document(withdrawalWithId.payoutId)
                    .set(withdrawalWithId)
                    .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
