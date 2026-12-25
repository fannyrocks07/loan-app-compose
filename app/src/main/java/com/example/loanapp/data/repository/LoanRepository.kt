package com.example.loanapp.data.repository

import com.example.loanapp.data.model.Loan
import com.example.loanapp.data.model.LoanStatus
import com.example.loanapp.data.model.User
import com.example.loanapp.data.model.calculateMonthlyPayment
import kotlinx.coroutines.delay
import java.time.LocalDate

/**
 * Repositorio "falso" que simula llamadas a un backend con delays,
 * para que la UI se sienta real (loaders, estados, etc.) sin necesidad
 * de un servidor de verdad.
 */
class LoanRepository {

    private val fakeUser = User(
        id = "u-001",
        fullName = "Usuario Demo",
        email = "demo@example.com",
        creditLimit = 50000.0
    )

    private val fakeActiveLoan = Loan(
        id = "loan-001",
        amount = 15000.0,
        termMonths = 12,
        interestRate = 0.32,
        monthlyPayment = calculateMonthlyPayment(15000.0, 0.32, 12),
        status = LoanStatus.ACTIVE,
        nextPaymentDate = LocalDate.now().plusDays(9),
        amountPaid = calculateMonthlyPayment(15000.0, 0.32, 12) * 4
    )

    suspend fun getCurrentUser(): User {
        delay(400)
        return fakeUser
    }

    suspend fun getActiveLoan(): Loan? {
        delay(600)
        return fakeActiveLoan
    }

    /**
     * Simula el envío de una solicitud de préstamo. Aprueba aleatoriamente
     * para que se puedan ver los distintos estados en la UI.
     */
    suspend fun submitLoanApplication(amount: Double, termMonths: Int): Loan {
        delay(1500)
        val approved = (0..10).random() > 2 // ~70% aprobación
        return Loan(
            id = "loan-${(1000..9999).random()}",
            amount = amount,
            termMonths = termMonths,
            interestRate = 0.30,
            monthlyPayment = calculateMonthlyPayment(amount, 0.30, termMonths),
            status = if (approved) LoanStatus.APPROVED else LoanStatus.REJECTED,
            nextPaymentDate = if (approved) LocalDate.now().plusDays(30) else null
        )
    }
}
