package com.smartservicehub.provider.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.smartservicehub.data.models.Transaction
import com.smartservicehub.data.models.Withdrawal
import com.smartservicehub.data.models.WithdrawalStatus
import com.smartservicehub.data.repository.EarningsRepository
import com.smartservicehub.data.repository.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class EarningsUiState(
        val isLoading: Boolean = false,
        val totalEarnings: Double = 0.0,
        val availableBalance: Double = 0.0,
        val pendingEarnings: Double = 0.0,
        val totalWithdrawn: Double = 0.0,
        val todayEarnings: Double = 0.0,
        val weekEarnings: Double = 0.0,
        val monthEarnings: Double = 0.0,
        val monthlyEarnings: List<Pair<String, Double>> = emptyList(),
        val recentTransactions: List<Transaction> = emptyList(),
        val withdrawalHistory: List<Withdrawal> = emptyList(),
        val errorMessage: String? = null
)

@HiltViewModel
class EarningsViewModel
@Inject
constructor(
        private val auth: FirebaseAuth,
        private val orderRepository: OrderRepository,
        private val earningsRepository: EarningsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EarningsUiState())
    val uiState: StateFlow<EarningsUiState> = _uiState.asStateFlow()

    init {
        loadEarningsData()
    }

    fun loadEarningsData() {
        val userId = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            try {
                // Load earnings data
                combine(
                                earningsRepository.getProviderEarningsFlow(userId),
                                earningsRepository.getProviderTransactionsFlow(userId),
                                earningsRepository.getProviderWithdrawalsFlow(userId)
                        ) { earnings, transactions, withdrawals ->
                    // Map or use earnings directly
                    _uiState.value.copy(
                            totalEarnings = earnings.totalEarnings,
                            availableBalance =
                                    earnings.totalEarnings - earnings.withdrawn, // Basic logic
                            pendingEarnings = earnings.pending,
                            totalWithdrawn = earnings.withdrawn,
                            todayEarnings = earnings.today,
                            weekEarnings = earnings.thisWeek,
                            monthEarnings = earnings.thisMonth,
                            // monthlyEarnings mapping removed for simplicity as it requires complex
                            // map
                            recentTransactions = transactions,
                            withdrawalHistory = withdrawals,
                            isLoading = false
                    )
                }
                        .collect { newState -> _uiState.value = newState }
            } catch (e: Exception) {
                _uiState.value =
                        _uiState.value.copy(
                                isLoading = false,
                                errorMessage = "Failed to load earnings data: ${e.message}"
                        )
            }
        }
    }

    fun requestWithdrawal(amount: Double, method: String) {
        val userId = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)

                val withdrawal =
                        Withdrawal(
                                payoutId = "",
                                providerId = userId,
                                amount = amount,
                                status = WithdrawalStatus.PENDING.name, // Using String as per model
                                requestedAt = System.currentTimeMillis()
                        )

                val result = earningsRepository.requestWithdrawal(userId, withdrawal)
                if (result.isFailure) {
                    _uiState.value =
                            _uiState.value.copy(
                                    errorMessage =
                                            "Failed to request withdrawal: ${result.exceptionOrNull()?.message}"
                            )
                }

                _uiState.value = _uiState.value.copy(isLoading = false)
            } catch (e: Exception) {
                _uiState.value =
                        _uiState.value.copy(
                                isLoading = false,
                                errorMessage = "Failed to request withdrawal: ${e.message}"
                        )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
