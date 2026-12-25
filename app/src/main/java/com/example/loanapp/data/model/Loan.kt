package com.example.loanapp.data.model

import java.time.LocalDate
import kotlin.math.floor
import kotlin.math.pow

enum class LoanStatus {
    PENDING,
    APPROVED,
    REJECTED,
    ACTIVE,
    PAID
}

data class Loan(
    val id: String,
    val amount: Double,
    val termMonths: Int,
    val interestRate: Double, // tasa anual, ej. 0.28 = 28%
    val monthlyPayment: Double,
    val status: LoanStatus,
    val nextPaymentDate: LocalDate?,
    val amountPaid: Double = 0.0
) {
    val totalToPay: Double
        get() = monthlyPayment * termMonths

    val progress: Float
        get() = if (totalToPay == 0.0) 0f else (amountPaid / totalToPay).toFloat()

    /**
     * Cuotas completas ya cubiertas. La tolerancia evita que el redondeo de los
     * Double deje fuera una cuota que sí se pagó completa.
     */
    val paidInstallments: Int
        get() = if (monthlyPayment <= 0.0) 0
        else floor(amountPaid / monthlyPayment + ROUNDING_TOLERANCE).toInt().coerceIn(0, termMonths)

    val isPaidOff: Boolean
        get() = termMonths > 0 && paidInstallments >= termMonths
}

private const val ROUNDING_TOLERANCE = 1e-6

data class User(
    val id: String,
    val fullName: String,
    val email: String,
    val creditLimit: Double
)

/**
 * Calcula la cuota mensual usando el sistema de amortización francés (cuota fija).
 */
fun calculateMonthlyPayment(amount: Double, annualRate: Double, months: Int): Double {
    if (months <= 0) return 0.0
    val monthlyRate = annualRate / 12
    if (monthlyRate == 0.0) return amount / months
    val factor = (1 + monthlyRate).pow(months)
    return amount * (monthlyRate * factor) / (factor - 1)
}

/**
 * Tasa anual efectiva con capitalización mensual. Equivale al CAT solo cuando
 * no hay comisiones ni otros cargos, como en este demo.
 */
fun effectiveAnnualRate(annualRate: Double): Double = (1 + annualRate / 12).pow(12) - 1

data class AmortizationRow(
    val installmentNumber: Int,
    val date: LocalDate,
    val payment: Double,
    val interest: Double,
    val principal: Double,
    val remainingBalance: Double,
    val isPaid: Boolean
)

/**
 * Genera la tabla de amortización completa de un préstamo, sistema francés (cuota fija).
 * Marca como "pagadas" las cuotas ya cubiertas según loan.paidInstallments.
 * Por defecto, la siguiente cuota pendiente cae en loan.nextPaymentDate.
 */
fun generateAmortizationSchedule(
    loan: Loan,
    startDate: LocalDate = (loan.nextPaymentDate ?: LocalDate.now().plusMonths(1))
        .minusMonths(loan.paidInstallments + 1L)
): List<AmortizationRow> {
    val monthlyRate = loan.interestRate / 12
    var balance = loan.amount
    val rows = mutableListOf<AmortizationRow>()

    for (i in 1..loan.termMonths) {
        val interest = balance * monthlyRate
        val principal = (loan.monthlyPayment - interest).coerceAtMost(balance)
        balance = (balance - principal).coerceAtLeast(0.0)

        rows.add(
            AmortizationRow(
                installmentNumber = i,
                date = startDate.plusMonths(i.toLong()),
                payment = loan.monthlyPayment,
                interest = interest,
                principal = principal,
                remainingBalance = balance,
                isPaid = i <= loan.paidInstallments
            )
        )
    }
    return rows
}
