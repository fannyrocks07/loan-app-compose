package com.example.loanapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.loanapp.data.model.Loan
import com.example.loanapp.data.model.PersonalData
import com.example.loanapp.data.model.User
import com.example.loanapp.data.model.calculateMonthlyPayment
import com.example.loanapp.data.repository.LoanRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = true,
    val user: User? = null,
    val activeLoan: Loan? = null,
    val phone: String = "",
    val personalData: PersonalData? = null
)

data class SimulatorUiState(
    val amount: Float = 10000f,
    val termMonths: Int = 12,
    val interestRate: Double = 0.30,
    val monthlyPayment: Double = 0.0,
    val isSubmitting: Boolean = false,
    val resultLoan: Loan? = null
)

data class PaymentsUiState(
    val isPaying: Boolean = false,
    val lastPaymentSuccess: Boolean? = null
)

class LoanViewModel(
    private val repository: LoanRepository = LoanRepository()
) : ViewModel() {

    private val _homeState = MutableStateFlow(HomeUiState())
    val homeState: StateFlow<HomeUiState> = _homeState.asStateFlow()

    private val _simulatorState = MutableStateFlow(SimulatorUiState())
    val simulatorState: StateFlow<SimulatorUiState> = _simulatorState.asStateFlow()

    private val _paymentsState = MutableStateFlow(PaymentsUiState())
    val paymentsState: StateFlow<PaymentsUiState> = _paymentsState.asStateFlow()

    init {
        recalculateSimulator()
    }

    // ---------- Sesión ----------

    /**
     * Se llama al terminar el onboarding (teléfono + INE + datos).
     * Usa los datos "extraídos de la INE" para construir el usuario de la sesión.
     */
    fun startSession(phone: String, personalData: PersonalData) {
        viewModelScope.launch {
            _homeState.update { it.copy(isLoading = true, phone = phone, personalData = personalData) }
            val baseUser = repository.getCurrentUser()
            val loan = repository.getActiveLoan()
            val user = baseUser.copy(
                fullName = personalData.fullName.ifBlank { baseUser.fullName }
            )
            _homeState.update {
                it.copy(isLoading = false, user = user, activeLoan = loan)
            }
        }
    }

    fun logout() {
        _homeState.update { HomeUiState() }
        _paymentsState.update { PaymentsUiState() }
    }

    // ---------- Simulador ----------

    fun onAmountChange(newAmount: Float) {
        _simulatorState.update { it.copy(amount = newAmount) }
        recalculateSimulator()
    }

    fun onTermChange(newTerm: Int) {
        _simulatorState.update { it.copy(termMonths = newTerm) }
        recalculateSimulator()
    }

    private fun recalculateSimulator() {
        val state = _simulatorState.value
        val payment = calculateMonthlyPayment(
            amount = state.amount.toDouble(),
            annualRate = state.interestRate,
            months = state.termMonths
        )
        _simulatorState.update { it.copy(monthlyPayment = payment) }
    }

    fun submitApplication() {
        viewModelScope.launch {
            _simulatorState.update { it.copy(isSubmitting = true) }
            val state = _simulatorState.value
            val result = repository.submitLoanApplication(
                amount = state.amount.toDouble(),
                termMonths = state.termMonths
            )
            _simulatorState.update { it.copy(isSubmitting = false, resultLoan = result) }
        }
    }

    fun clearResult() {
        _simulatorState.update { it.copy(resultLoan = null) }
    }

    // ---------- Pagos ----------

    fun payNextInstallment() {
        val loan = _homeState.value.activeLoan ?: return
        if (loan.isPaidOff || _paymentsState.value.isPaying) return

        viewModelScope.launch {
            _paymentsState.update { it.copy(isPaying = true, lastPaymentSuccess = null) }
            delay(1000)

            val updatedLoan = loan.copy(
                amountPaid = (loan.amountPaid + loan.monthlyPayment).coerceAtMost(loan.totalToPay),
                nextPaymentDate = loan.nextPaymentDate?.plusMonths(1)
            )
            _homeState.update { it.copy(activeLoan = updatedLoan) }
            _paymentsState.update { it.copy(isPaying = false, lastPaymentSuccess = true) }
        }
    }

    fun clearPaymentResult() {
        _paymentsState.update { it.copy(lastPaymentSuccess = null) }
    }
}
