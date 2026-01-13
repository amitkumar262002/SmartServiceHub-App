package com.smartservicehub.admin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartservicehub.data.repository.EarningsRepository
import com.smartservicehub.data.repository.UserRepository
import com.smartservicehub.data.models.Provider
import com.smartservicehub.data.models.Withdrawal
import com.smartservicehub.data.models.WithdrawalStatus
import com.smartservicehub.admin.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PaymentsUiState(
    val isLoading: Boolean = false,
    val totalRevenue: Double = 0.0,
    val adminCommission: Double = 0.0,
    val providerEarnings: Double = 0.0,
    val commissionRate: Double = 10.0,
    val monthlyCommissionData: List<Pair<String, Double>> = emptyList(),
    val providerEarningsList: List<ProviderEarning> = emptyList(),
    val payouts: List<Payout> = emptyList(),
    val errorMessage: String? = null
)

@HiltViewModel
class PaymentsViewModel @Inject constructor(
    private val earningsRepository: EarningsRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PaymentsUiState())
    val uiState: StateFlow<PaymentsUiState> = _uiState.asStateFlow()

    init {
        loadPaymentsData()
    }

    fun loadPaymentsData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                // Load all withdrawals to calculate commission
                val withdrawalsResult = earningsRepository.getAllWithdrawals()
                val providersResult = userRepository.getAllProviders()
                
                withdrawalsResult.onSuccess { withdrawals ->
                    providersResult.onSuccess { providers: List<com.smartservicehub.data.models.Provider> ->
                        // Calculate totals
                        val totalRevenue = withdrawals.filter { it.status == "completed" }.sumOf { it.amount }
                        val adminCommission = totalRevenue * (_uiState.value.commissionRate / 100)
                        val providerEarnings = totalRevenue - adminCommission
                        
                        // Create provider earnings list
                        val providerEarningsList = providers.map { provider ->
                            val providerWithdrawals = withdrawals.filter { it.providerId == provider.providerId }
                            ProviderEarning(
                                providerId = provider.providerId,
                                providerName = "Provider Name", // provider.name,
                                totalOrders = provider.completedJobs,
                                totalEarnings = providerWithdrawals.sumOf { it.amount },
                                payoutStatus = providerWithdrawals.lastOrNull()?.status ?: "pending"
                            )
                        }
                        
                            // Create monthly commission data
                        val monthlyData = createMonthlyCommissionData(withdrawals)
                        
                        val payouts = withdrawals.map { withdrawal ->
                            val provider = providers.find { it.providerId == withdrawal.providerId }
                            Payout(
                                payoutId = withdrawal.payoutId,
                                providerId = withdrawal.providerId,
                                providerName = "Provider Name", // provider?.name ?: "Unknown Provider",
                                amount = withdrawal.amount,
                                status = withdrawal.status.lowercase(),
                                requestedAt = withdrawal.requestedAt,
                                processedAt = withdrawal.processedAt
                            )
                        }

                        _uiState.value = _uiState.value.copy(
                            totalRevenue = totalRevenue,
                            adminCommission = adminCommission,
                            providerEarnings = providerEarnings,
                            monthlyCommissionData = monthlyData,
                            providerEarningsList = providerEarningsList.sortedByDescending { it.totalEarnings },
                            payouts = payouts.sortedByDescending { it.requestedAt },
                            isLoading = false
                        )
                    }.onFailure { exception ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = "Failed to load providers: ${exception.message}"
                        )
                    }
                }.onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Failed to load payments data: ${exception.message}"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Failed to load payments data: ${e.message}"
                )
            }
        }
    }
    
    private fun createMonthlyCommissionData(withdrawals: List<Withdrawal>): List<Pair<String, Double>> {
        val monthlyData = mutableListOf<Pair<String, Double>>()
        val monthNames = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        
        val calendar = java.util.Calendar.getInstance()
        
        // Get last 6 months of data
        repeat(6) {
            calendar.add(java.util.Calendar.MONTH, -1)
            val year = calendar.get(java.util.Calendar.YEAR)
            val month = calendar.get(java.util.Calendar.MONTH)
            
            val startOfMonth = calendar.apply {
                set(java.util.Calendar.DAY_OF_MONTH, 1)
                set(java.util.Calendar.HOUR_OF_DAY, 0)
                set(java.util.Calendar.MINUTE, 0)
                set(java.util.Calendar.SECOND, 0)
            }.timeInMillis
            
            val endOfMonth = calendar.apply {
                set(java.util.Calendar.DAY_OF_MONTH, calendar.getActualMaximum(java.util.Calendar.DAY_OF_MONTH))
                set(java.util.Calendar.HOUR_OF_DAY, 23)
                set(java.util.Calendar.MINUTE, 59)
                set(java.util.Calendar.SECOND, 59)
            }.timeInMillis
            
            val monthlyCommission = withdrawals
                .filter { 
                    it.status == "completed" &&
                    it.requestedAt >= startOfMonth &&
                    it.requestedAt <= endOfMonth
                }
                .sumOf { it.amount * (_uiState.value.commissionRate / 100) }
            
            monthlyData.add(0, Pair(monthNames[month], monthlyCommission))
        }
        
        return monthlyData
    }

    fun updateCommissionRate(newRate: Double) {
        viewModelScope.launch {
            try {
                // This would update the commission rate in Firebase
                _uiState.value = _uiState.value.copy(commissionRate = newRate)
                
                // Recalculate commission with new rate
                loadPaymentsData()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Failed to update commission rate: ${e.message}"
                )
            }
        }
    }

    fun processPayout(payoutId: String) {
        viewModelScope.launch {
            try {
                // This would need to be implemented in EarningsRepository
                val result = earningsRepository.updateWithdrawalStatus(payoutId, WithdrawalStatus.COMPLETED)
                result.onSuccess {
                    // Reload data
                    loadPaymentsData()
                }.onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Failed to process payout: ${exception.message}"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Failed to process payout: ${e.message}"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}


