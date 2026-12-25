package com.example.loanapp.ui.screens.detail

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.loanapp.data.model.AmortizationRow
import com.example.loanapp.data.model.generateAmortizationSchedule
import com.example.loanapp.ui.components.BackButton
import com.example.loanapp.ui.components.DarkCard
import com.example.loanapp.ui.components.Eyebrow
import com.example.loanapp.ui.components.YellowChip
import com.example.loanapp.ui.theme.Ink
import com.example.loanapp.ui.theme.Line
import com.example.loanapp.ui.theme.LineSoft
import com.example.loanapp.ui.theme.MoneyMedium
import com.example.loanapp.ui.theme.MoneySmall
import com.example.loanapp.ui.theme.Surface1
import com.example.loanapp.ui.theme.TextDisabled
import com.example.loanapp.ui.theme.TextMuted
import com.example.loanapp.ui.theme.Yellow
import com.example.loanapp.ui.theme.YellowSoft
import com.example.loanapp.viewmodel.LoanViewModel
import java.text.NumberFormat
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun LoanDetailScreen(
    viewModel: LoanViewModel,
    onBack: () -> Unit = {}
) {
    val state by viewModel.homeState.collectAsState()
    val loan = state.activeLoan
    val money = remember { NumberFormat.getCurrencyInstance(Locale("es", "MX")) }
    val whole = { v: Double -> money.format(v).substringBefore(".") }

    Box(modifier = Modifier.fillMaxSize().background(Ink)) {
        if (state.isLoading || loan == null) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = Yellow)
            return@Box
        }
        val schedule = remember(loan) { generateAmortizationSchedule(loan) }
        val nextIndex = schedule.indexOfFirst { !it.isPaid }
        val pct = (loan.progress * 100).roundToInt()
        val dateFmt = remember { DateTimeFormatter.ofPattern("d MMM", Locale("es", "MX")) }
        val endFmt = remember { DateTimeFormatter.ofPattern("MMM yyyy", Locale("es", "MX")) }

        LazyColumn(
            modifier = Modifier.fillMaxSize().statusBarsPadding(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 24.dp, vertical = 20.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    BackButton(onClick = onBack)
                    Text("Detalle del préstamo", style = MaterialTheme.typography.titleLarge)
                }
            }

            item {
                DarkCard(modifier = Modifier.fillMaxWidth().padding(top = 24.dp), radius = 20) {
                    Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        Box(modifier = Modifier.size(96.dp), contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = 9.dp.toPx(); val inset = stroke / 2
                                val arc = Size(size.width - stroke, size.height - stroke)
                                drawArc(Line, -90f, 360f, false, Offset(inset, inset), arc, style = Stroke(stroke, cap = StrokeCap.Round))
                                drawArc(Yellow, -90f, 360f * loan.progress.coerceIn(0f, 1f), false, Offset(inset, inset), arc, style = Stroke(stroke, cap = StrokeCap.Round))
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$pct%", style = MaterialTheme.typography.titleLarge)
                                Text("pagado", style = MaterialTheme.typography.labelMedium, color = TextMuted)
                            }
                        }
                        Column {
                            Eyebrow("Saldo pendiente")
                            Text(money.format(loan.totalToPay - loan.amountPaid), style = MoneyMedium, modifier = Modifier.padding(top = 4.dp))
                            Text("de ${money.format(loan.totalToPay)} en total", style = MaterialTheme.typography.bodySmall, color = TextMuted, modifier = Modifier.padding(top = 6.dp))
                            YellowChip("Al corriente", icon = null, modifier = Modifier.padding(top = 10.dp))
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 12.dp)) {
                    MiniStat("Monto", whole(loan.amount), Modifier.weight(1f))
                    MiniStat("Tasa", "${(loan.interestRate * 100).roundToInt()}% anual", Modifier.weight(1f))
                    MiniStat("Vence", schedule.last().date.format(endFmt), Modifier.weight(1f))
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom
                ) {
                    Text("Tabla de amortización", style = MaterialTheme.typography.titleMedium)
                    Text("${loan.termMonths} cuotas", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)) {
                    HeaderCell("#", Modifier.width(28.dp)); HeaderCell("Fecha", Modifier.weight(1f))
                    HeaderCell("Capital", Modifier.width(78.dp), TextAlign.End); HeaderCell("Cuota", Modifier.width(78.dp), TextAlign.End)
                }
            }

            itemsIndexed(schedule) { index, row ->
                val isNext = index == nextIndex
                val shape = when (index) {
                    0 -> RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                    schedule.lastIndex -> RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
                    else -> RoundedCornerShape(0.dp)
                }
                Column(modifier = Modifier.fillMaxWidth().clip(shape).background(if (isNext) YellowSoft else Surface1)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (isNext) Box(modifier = Modifier.width(3.dp).height(20.dp).background(Yellow))
                        AmortRow(row, isNext, whole, dateFmt)
                    }
                    if (index < schedule.lastIndex) Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(LineSoft))
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.AmortRow(
    row: AmortizationRow, isNext: Boolean, whole: (Double) -> String, fmt: DateTimeFormatter
) {
    val muted = row.isPaid
    val textColor = if (muted) TextMuted else MaterialTheme.colorScheme.onSurface
    Text("${row.installmentNumber}", style = MoneySmall.copy(fontSize = MaterialTheme.typography.bodyMedium.fontSize), color = if (isNext) Yellow else textColor, modifier = Modifier.width(if (isNext) 25.dp else 28.dp))
    Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
        Text(row.date.format(fmt), style = if (isNext) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium, color = textColor)
        if (isNext) Text("PRÓXIMA", style = MaterialTheme.typography.labelSmall, color = Yellow, modifier = Modifier.padding(start = 6.dp))
    }
    Text(whole(row.principal), style = MaterialTheme.typography.bodyMedium, color = textColor, textAlign = TextAlign.End, modifier = Modifier.width(78.dp))
    Row(modifier = Modifier.width(78.dp), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
        if (row.isPaid) Icon(Icons.Filled.Check, contentDescription = "Pagada", tint = Yellow, modifier = Modifier.size(14.dp).padding(end = 2.dp))
        Text(whole(row.payment), style = if (isNext) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium, color = textColor)
    }
}

@Composable
private fun MiniStat(label: String, value: String, modifier: Modifier = Modifier) {
    DarkCard(modifier = modifier, radius = 14) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text(value, style = MoneySmall.copy(fontSize = MaterialTheme.typography.titleMedium.fontSize), modifier = Modifier.padding(top = 4.dp))
        }
    }
}

@Composable
private fun HeaderCell(text: String, modifier: Modifier, align: TextAlign = TextAlign.Start) {
    Text(text.uppercase(), style = MaterialTheme.typography.labelSmall, color = TextDisabled, textAlign = align, modifier = modifier)
}
