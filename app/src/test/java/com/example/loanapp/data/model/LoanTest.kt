package com.example.loanapp.data.model

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LoanTest {

    private val nextPayment = LocalDate.of(2026, 5, 10)

    private fun loan(amount: Double = 15_000.0, rate: Double = 0.32, months: Int = 12) = Loan(
        id = "test",
        amount = amount,
        termMonths = months,
        interestRate = rate,
        monthlyPayment = calculateMonthlyPayment(amount, rate, months),
        status = LoanStatus.ACTIVE,
        nextPaymentDate = nextPayment
    )

    private fun Loan.pay(times: Int): Loan = (1..times).fold(this) { current, _ ->
        current.copy(
            amountPaid = (current.amountPaid + current.monthlyPayment).coerceAtMost(current.totalToPay)
        )
    }

    @Test
    fun `monthly payment matches a known value`() {
        assertEquals(1066.19, calculateMonthlyPayment(12_000.0, 0.12, 12), 0.01)
    }

    @Test
    fun `zero interest splits the amount evenly`() {
        assertEquals(1_000.0, calculateMonthlyPayment(12_000.0, 0.0, 12), 0.0)
    }

    @Test
    fun `invalid term returns zero`() {
        assertEquals(0.0, calculateMonthlyPayment(12_000.0, 0.30, 0), 0.0)
    }

    @Test
    fun `effective annual rate compounds monthly`() {
        assertEquals(0.3449, effectiveAnnualRate(0.30), 0.0001)
    }

    @Test
    fun `principal adds up to the loan amount and balance ends at zero`() {
        val schedule = generateAmortizationSchedule(loan())

        assertEquals(12, schedule.size)
        assertEquals(15_000.0, schedule.sumOf { it.principal }, 0.01)
        assertEquals(0.0, schedule.last().remainingBalance, 0.01)
    }

    // Regression: rounding errors left the last paid installment marked as pending.
    @Test
    fun `every payment marks exactly one more installment as paid`() {
        for (amount in 1_000..100_000 step 1_000) {
            for (months in listOf(6, 12, 18, 24)) {
                val base = loan(amount = amount.toDouble(), rate = 0.30, months = months)
                for (paid in 0..months) {
                    val count = generateAmortizationSchedule(base.pay(paid)).count { it.isPaid }
                    assertEquals("amount=$amount months=$months", paid, count)
                }
            }
        }
    }

    @Test
    fun `partial payment does not complete an installment`() {
        val base = loan()

        assertEquals(0, base.copy(amountPaid = base.monthlyPayment - 0.01).paidInstallments)
    }

    @Test
    fun `loan is paid off only after the last installment`() {
        assertFalse(loan().pay(11).isPaidOff)
        assertTrue(loan().pay(12).isPaidOff)
    }

    // Regression: Home and Payments showed different dates for the next payment.
    @Test
    fun `next pending installment falls on the next payment date`() {
        val next = generateAmortizationSchedule(loan().pay(4)).first { !it.isPaid }

        assertEquals(5, next.installmentNumber)
        assertEquals(nextPayment, next.date)
    }
}
