package com.example.loanapp.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Notifications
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
import androidx.compose.ui.unit.dp
import com.example.loanapp.data.model.generateAmortizationSchedule
import com.example.loanapp.ui.components.DarkCard
import com.example.loanapp.ui.components.Eyebrow
import com.example.loanapp.ui.components.ListDivider
import com.example.loanapp.ui.components.LoanCard
import com.example.loanapp.ui.components.SquareIconButton
import com.example.loanapp.ui.components.YellowIconBadge
import com.example.loanapp.ui.theme.Ink
import com.example.loanapp.ui.theme.Line
import com.example.loanapp.ui.theme.MoneyMedium
import com.example.loanapp.ui.theme.MoneySmall
import com.example.loanapp.ui.theme.Surface1
import com.example.loanapp.ui.theme.TextMuted
import com.example.loanapp.ui.theme.Yellow
import com.example.loanapp.viewmodel.LoanViewModel
import java.text.NumberFormat
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
    viewModel: LoanViewModel,
    onNavigateToSimulator: () -> Unit,
    onNavigateToDetail: () -> Unit,
    onNavigateToPayments: () -> Unit = {}
) {
    val state by viewModel.homeState.collectAsState()
    val money = remember { NumberFormat.getCurrencyInstance(Locale("es", "MX")) }

    Box(modifier = Modifier.fillMaxSize().background(Ink)) {
        if (state.isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = Yellow)
            return@Box
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            // Saludo + campana
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(greeting(), style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                    Text(
                        state.user?.fullName?.split(" ")?.take(2)?.joinToString(" ") ?: "",
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
                Box {
                    SquareIconButton(Icons.Outlined.Notifications, "Notificaciones", onClick = { })
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .size(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Yellow)
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            state.activeLoan?.let { loan ->
                LoanCard(loan = loan, onClick = onNavigateToDetail)
            }

            // Dos stats
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 16.dp)) {
                DarkCard(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Eyebrow("Línea disponible")
                        val limit = state.user?.creditLimit ?: 0.0
                        val used = state.activeLoan?.amount ?: 0.0
                        Text(money.format(limit - used).substringBefore("."), style = MoneyMedium.copy(fontSize = MaterialTheme.typography.headlineSmall.fontSize), color = Yellow, modifier = Modifier.padding(top = 6.dp))
                        Text("de ${money.format(limit).substringBefore(".")}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                }
                DarkCard(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Eyebrow("Tu puntaje")
                        Text("742", style = MoneyMedium.copy(fontSize = MaterialTheme.typography.headlineSmall.fontSize), modifier = Modifier.padding(top = 6.dp))
                        Text("Bueno · +12 este mes", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                }
            }

            // CTA nuevo préstamo
            DarkCard(modifier = Modifier.fillMaxWidth().padding(top = 16.dp), border = Line) {
                Row(
                    modifier = Modifier.clickable(onClick = onNavigateToSimulator).padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    YellowIconBadge(Icons.Filled.Add)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Solicitar nuevo préstamo", style = MaterialTheme.typography.titleMedium)
                        Text("Respuesta en menos de 5 minutos", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextMuted)
                }
            }

            // Movimientos recientes
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text("Movimientos recientes", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Ver todos",
                    style = MaterialTheme.typography.labelMedium, color = Yellow,
                    modifier = Modifier.clickable(onClick = onNavigateToPayments)
                )
            }

            state.activeLoan?.let { loan ->
                val paid = remember(loan) { generateAmortizationSchedule(loan).filter { it.isPaid }.takeLast(2).reversed() }
                val fmt = remember { DateTimeFormatter.ofPattern("d MMM", Locale("es", "MX")) }
                Column(modifier = Modifier.padding(top = 6.dp)) {
                    paid.forEachIndexed { i, row ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(Surface1),
                                contentAlignment = Alignment.Center
                            ) { Icon(Icons.Filled.Check, contentDescription = null, tint = Yellow, modifier = Modifier.size(18.dp)) }
                            Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                                Text("Pago cuota #${row.installmentNumber}", style = MaterialTheme.typography.titleSmall)
                                Text("${row.date.format(fmt)} · SPEI", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            }
                            Text("−${money.format(row.payment)}", style = MoneySmall.copy(fontSize = MaterialTheme.typography.bodyMedium.fontSize))
                        }
                        if (i < paid.lastIndex) ListDivider()
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

private fun greeting(): String = when (LocalTime.now().hour) {
    in 5..11 -> "Buenos días"
    in 12..18 -> "Buenas tardes"
    else -> "Buenas noches"
}
