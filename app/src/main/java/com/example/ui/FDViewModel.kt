package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BankDetails
import com.example.data.FDCalculator
import com.example.data.FDGrowthResult
import com.example.data.LadderProjectedYear
import com.example.services.GeminiAnalystService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AIAnalysisState {
    object Idle : AIAnalysisState
    object Loading : AIAnalysisState
    data class Success(val report: String) : AIAnalysisState
    data class Error(val message: String) : AIAnalysisState
}

class FDViewModel : ViewModel() {

    // Primary State Inputs
    private val _amount = MutableStateFlow(500000.0)
    val amount: StateFlow<Double> = _amount.asStateFlow()

    private val _isSenior = MutableStateFlow(false)
    val isSenior: StateFlow<Boolean> = _isSenior.asStateFlow()

    private val _withTds = MutableStateFlow(true)
    val withTds: StateFlow<Boolean> = _withTds.asStateFlow()

    private val _selectedTab = MutableStateFlow(0) // 0 = Projections, 1 = Laddering, 2 = AI Advisory
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _selectedBankId = MutableStateFlow("sbi")
    val selectedBankId: StateFlow<String> = _selectedBankId.asStateFlow()

    // Editable banks list
    private val _banks = MutableStateFlow(FDCalculator.defaultBanks)
    val banks: StateFlow<List<BankDetails>> = _banks.asStateFlow()

    // AI advice states
    private val _aiState = MutableStateFlow<AIAnalysisState>(AIAnalysisState.Idle)
    val aiState: StateFlow<AIAnalysisState> = _aiState.asStateFlow()

    // Calculations based on states
    private val _projections = MutableStateFlow<List<FDGrowthResult>>(emptyList())
    val projections: StateFlow<List<FDGrowthResult>> = _projections.asStateFlow()

    private val _ladderSimulation = MutableStateFlow<List<LadderProjectedYear>>(emptyList())
    val ladderSimulation: StateFlow<List<LadderProjectedYear>> = _ladderSimulation.asStateFlow()

    init {
        recalculateAll()
    }

    fun setAmount(newAmount: Double) {
        _amount.value = if (newAmount < 0) 0.0 else newAmount
        recalculateAll()
    }

    fun setIsSenior(senior: Boolean) {
        _isSenior.value = senior
        recalculateAll()
    }

    fun setWithTds(tds: Boolean) {
        _withTds.value = tds
        recalculateAll()
    }

    fun setSelectedTab(tab: Int) {
        _selectedTab.value = tab
    }

    fun setSelectedBankId(bankId: String) {
        _selectedBankId.value = bankId
        recalculateAll()
    }

    fun updateBankRate(bankId: String, yearIndex: Int, newRate: Double) {
        val sanitizedRate = Math.max(0.0, Math.min(20.0, newRate)) // Bound between 0% and 20%
        _banks.value = _banks.value.map { bank ->
            if (bank.id == bankId) {
                val updatedRates = bank.regularRates.toMutableList().apply {
                    set(yearIndex, sanitizedRate)
                }
                bank.copy(regularRates = updatedRates)
            } else {
                bank
            }
        }
        recalculateAll()
    }

    fun updateBankSeniorBonus(bankId: String, newBonus: Double) {
        val sanitizedBonus = Math.max(0.0, Math.min(5.0, newBonus))
        _banks.value = _banks.value.map { bank ->
            if (bank.id == bankId) {
                bank.copy(seniorCitizenBonus = sanitizedBonus)
            } else {
                bank
            }
        }
        recalculateAll()
    }

    fun triggerAIAnalysis() {
        viewModelScope.launch {
            _aiState.value = AIAnalysisState.Loading
            try {
                val activeBankList = _banks.value
                val report = GeminiAnalystService.generateAnalysisReport(
                    principal = _amount.value,
                    isSenior = _isSenior.value,
                    withTds = _withTds.value,
                    banks = activeBankList
                )
                _aiState.value = AIAnalysisState.Success(report)
            } catch (e: Exception) {
                _aiState.value = AIAnalysisState.Error(e.localizedMessage ?: "Unknown compilation-safe parsing exception")
            }
        }
    }

    private fun recalculateAll() {
        val currentBank = _banks.value.firstOrNull { it.id == _selectedBankId.value } ?: _banks.value.first()
        
        // Single FD 5-Year Growth Projections
        _projections.value = FDCalculator.calculateSingleFDGrowth(
            principal = _amount.value,
            bank = currentBank,
            isSenior = _isSenior.value,
            withTds = _withTds.value
        )

        // Ladder Investment Simulation
        _ladderSimulation.value = FDCalculator.simulateFDLadder(
            totalAmount = _amount.value,
            bank = currentBank,
            isSenior = _isSenior.value,
            withTds = _withTds.value
        )
    }
}
