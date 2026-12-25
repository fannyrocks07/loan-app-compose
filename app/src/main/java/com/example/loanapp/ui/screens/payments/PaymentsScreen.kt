package com.example.loanapp.ui.screens.payments

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.loanapp.data.model.generateAmortizationSchedule
import com.example.loanapp.ui.components.DarkCard
import com.example.loanapp.ui.components.Eyebrow
import com.example.loanapp.ui.components.ListDivider
import com.example.loanapp.ui.components.PrimaryButton
import com.example.loanapp.ui.theme.Ink
import com.example.loanapp.ui.theme.Line
import com.example.loanapp.ui.theme.MoneyLarge
import com.example.loanapp.ui.theme.MoneyMedium
import com.example.loanapp.ui.theme.MoneySmall
import com.example.loanapp.ui.theme.Surface1
import com.example.loanapp.ui.theme.Surface2
import com.example.loanapp.ui.theme.TextDisabled
import com.example.loanapp.ui.theme.TextMuted
import com.example.loanapp.ui.theme.Yellow
import com.example.loanapp.viewmodel.LoanViewModel
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

@Composable
fun PaymentsScreen(viewModel: LoanViewModel) {
    val home by viewModel.homeState.collectAsState()
    val pay by viewModel.paymentsState.collectAsState()
    val money = remember { NumberFormat.getCurrencyInstance(Locale("es", "MX")) }
    val loan = home.activeLoan

    LaunchedEffect(pay.lastPaymentSuccess) {
        if (pay.lastPaymentSuccess == true) { kotlinx.coroutines.delay(2000); viewModel.clearPaymentResult() }
    }

    Box(modifier = Modifier.fillMaxSize().background(Ink)) {
        if (home.isLoading || loan == null) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = Yellow)
            return@Box
        }
        val schedule = remember(loan) { generateAmortizationSchedule(loan) }
        val next = schedule.firstOrNull { !it.isPaid }
        val paid = schedule.filter { it.isPaid }.reversed()
        val fmtLong = remember { DateTimeFormatter.ofPattern("d MMM yyyy", Locale("es", "MX")) }
        val fmtShort = remember { DateTimeFormatter.ofPattern("d MMM", Locale("es", "MX")) }

        LazyColumn(
            modifier = Modifier.fillMaxSize().statusBarsPadding(),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 20.dp)
        ) {
            item { Text("Pagos", style = MaterialTheme.typography.headlineMedium) }

            item {
                DarkCard(modifier = Modifier.fillMaxWidth().padding(top = 20.dp), radius = 22, border = Line) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        if (next == null) {
                            Text("¡Préstamo liquidado!", style = MaterialTheme.typography.headlineSmall)
                            Text("Ya no tienes cuotas pendientes.", style = MaterialTheme.typography.bodyMedium, color = TextMuted, modifier = Modifier.padding(top = 4.dp))
                        } else {
                            val days = ChronoUnit.DAYS.between(LocalDate.now(), next.date).coerceAtLeast(0)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Eyebrow("Próxima cuota · #${next.installmentNumber} de ${loan.termMonths}")
                                    Text(money.format(next.payment), style = MoneyLarge.copy(fontSize = MoneyMedium.fontSize * 1.25f), modifier = Modifier.padding(top = 6.dp))
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Vence en", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                                    Text("$days días", style = MaterialTheme.typography.headlineSmall, color = Yellow)
                                    Text(next.date.format(fmtShort), style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                }
                            }

                            Spacer(Modifier.height(18.dp))
                            if (pay.lastPaymentSuccess == true) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().height(52.dp),
                                    horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Check, contentDescription = null, tint = Yellow)
                                    Text("¡Pago realizado con éxito!", style = MaterialTheme.typography.titleMedium, color = Yellow, modifier = Modifier.padding(start = 8.dp))
                                }
                            } else {
                                PrimaryButton(text = "Pagar ahora", loading = pay.isPaying, onClick = viewModel::payNextInstallment)
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 10.dp)) {
                                GhostButton("Adelantar cuota", Modifier.weight(1f))
                                GhostButton("Liquidar todo", Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            item {
                Eyebrow("Método de pago", modifier = Modifier.padding(top = 20.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Surface1)
                        .border(1.5.dp, Yellow, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Surface2), contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.AccountBalance, contentDescription = null, tint = Yellow, modifier = Modifier.size(20.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Transferencia SPEI", style = MaterialTheme.typography.titleSmall)
                        Text("CLABE ···· 4821 · demo", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                    Text("Cambiar", style = MaterialTheme.typography.labelMedium, color = Yellow)
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom
                ) {
                    Text("Historial", style = MaterialTheme.typography.titleMedium)
                    Text("${paid.size} pagos · ${money.format(loan.amountPaid)}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
            }

            if (paid.isEmpty()) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 16.dp)) {
                        Icon(Icons.Outlined.Schedule, contentDescription = null, tint = TextDisabled)
                        Text("Aún no has realizado pagos.", style = MaterialTheme.typography.bodyMedium, color = TextDisabled, modifier = Modifier.padding(start = 10.dp))
                    }
                }
            }

            itemsIndexed(paid) { i, row ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Surface1), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = Yellow, modifier = Modifier.size(18.dp))
                    }
                    Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                        Text("Cuota #${row.installmentNumber}", style = MaterialTheme.typography.titleSmall)
                        Text("${row.date.format(fmtLong)} · SPEI · Pagada", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                    Text(money.format(row.payment), style = MoneySmall.copy(fontSize = MaterialTheme.typography.bodyMedium.fontSize))
                }
                if (i < paid.lastIndex) ListDivider()
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun GhostButton(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        textAlign = TextAlign.Center,
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, Line, RoundedCornerShape(12.dp))
            .clickable { }
            .padding(vertical = 12.dp)
    )
}
