package com.example.loanapp.ui.screens.simulator

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.loanapp.data.model.LoanStatus
import com.example.loanapp.data.model.effectiveAnnualRate
import com.example.loanapp.ui.components.BackButton
import com.example.loanapp.ui.components.DarkCard
import com.example.loanapp.ui.components.Eyebrow
import com.example.loanapp.ui.components.ListDivider
import com.example.loanapp.ui.components.PrimaryButton
import com.example.loanapp.ui.theme.Ink
import com.example.loanapp.ui.theme.Line
import com.example.loanapp.ui.theme.MoneyLarge
import com.example.loanapp.ui.theme.MoneyMedium
import com.example.loanapp.ui.theme.Surface1
import com.example.loanapp.ui.theme.TextDisabled
import com.example.loanapp.ui.theme.TextMuted
import com.example.loanapp.ui.theme.Yellow
import com.example.loanapp.viewmodel.LoanViewModel
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

private val TERM_OPTIONS = listOf(6, 12, 18, 24)

@Composable
fun SimulatorScreen(
    viewModel: LoanViewModel,
    onApplicationResolved: () -> Unit,
    onBack: () -> Unit = onApplicationResolved
) {
    val state by viewModel.simulatorState.collectAsState()
    val money = remember { NumberFormat.getCurrencyInstance(Locale("es", "MX")) }
    val amountWhole = money.format(state.amount).substringBefore(".")
    val total = state.monthlyPayment * state.termMonths
    val firstPayment = remember { LocalDate.now().plusMonths(1).format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale("es", "MX"))) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Ink)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BackButton(onClick = onBack)
            Text("Simula tu préstamo", style = MaterialTheme.typography.titleLarge)
        }

        Eyebrow("¿Cuánto necesitas?", modifier = Modifier.padding(top = 28.dp))
        Text(amountWhole, style = MoneyLarge.copy(fontSize = MoneyLarge.fontSize * 1.2f), modifier = Modifier.padding(top = 6.dp))

        Slider(
            value = state.amount,
            onValueChange = { viewModel.onAmountChange((it / 1000f).roundToInt() * 1000f) },
            valueRange = 1000f..100000f,
            colors = SliderDefaults.colors(
                thumbColor = Yellow,
                activeTrackColor = Yellow,
                inactiveTrackColor = Line
            ),
            modifier = Modifier.padding(top = 8.dp)
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("$1,000", style = MaterialTheme.typography.bodySmall, color = TextDisabled)
            Text("$100,000", style = MaterialTheme.typography.bodySmall, color = TextDisabled)
        }

        Eyebrow("¿En cuántos meses?", modifier = Modifier.padding(top = 28.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
            TERM_OPTIONS.forEach { months ->
                val selected = state.termMonths == months
                Text(
                    text = "$months",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (selected) Ink else MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) Yellow else Surface1)
                        .border(1.5.dp, if (selected) Yellow else Line, RoundedCornerShape(12.dp))
                        .clickable { viewModel.onTermChange(months) }
                        .padding(vertical = 13.dp)
                )
            }
        }

        DarkCard(modifier = Modifier.fillMaxWidth().padding(top = 28.dp), radius = 20, border = Line) {
            Column(modifier = Modifier.padding(20.dp)) {
                Eyebrow("Tu cuota mensual")
                Text(money.format(state.monthlyPayment), style = MoneyMedium.copy(fontSize = MoneyLarge.fontSize * 0.9f), color = Yellow, modifier = Modifier.padding(top = 6.dp))
                ListDivider(modifier = Modifier.padding(vertical = 16.dp))
                SummaryRow("Tasa anual fija", "${(state.interestRate * 100).roundToInt()}.0%")
                SummaryRow("CAT promedio", "${String.format(Locale.US, "%.1f", effectiveAnnualRate(state.interestRate) * 100)}% sin IVA")
                SummaryRow("Total a pagar", money.format(total))
                SummaryRow("Primer pago", firstPayment)
            }
        }

        Spacer(Modifier.height(28.dp))
        PrimaryButton(
            text = "Solicitar $amountWhole",
            loading = state.isSubmitting,
            onClick = viewModel::submitApplication
        )
        Text(
            "Sin comisión por apertura · Sin penalización por pago anticipado",
            style = MaterialTheme.typography.bodySmall, color = TextDisabled,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 12.dp)
        )
    }

    state.resultLoan?.let { loan ->
        val approved = loan.status == LoanStatus.APPROVED
        AlertDialog(
            onDismissRequest = { viewModel.clearResult(); if (approved) onApplicationResolved() },
            containerColor = Surface1,
            confirmButton = {
                PrimaryButton(text = "Entendido", modifier = Modifier.padding(8.dp)) {
                    viewModel.clearResult(); if (approved) onApplicationResolved()
                }
            },
            title = { Text(if (approved) "¡Solicitud aprobada!" else "Solicitud no aprobada", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    if (approved) "Tu préstamo de ${money.format(loan.amount)} a ${loan.termMonths} meses fue aprobado."
                    else "Por ahora no podemos aprobar este monto. Intenta con uno menor o un plazo distinto.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        )
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
        Text(value, style = MaterialTheme.typography.titleSmall)
    }
}
