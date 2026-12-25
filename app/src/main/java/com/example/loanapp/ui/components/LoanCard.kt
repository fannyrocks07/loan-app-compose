package com.example.loanapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.loanapp.data.model.Loan
import com.example.loanapp.ui.theme.Ink
import com.example.loanapp.ui.theme.MoneyLarge
import com.example.loanapp.ui.theme.MoneySmall
import com.example.loanapp.ui.theme.Yellow
import java.text.NumberFormat
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Tarjeta amarilla del préstamo activo: el único bloque grande de color de la app. */
@Composable
fun LoanCard(loan: Loan, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    val money = NumberFormat.getCurrencyInstance(Locale("es", "MX"))
    val paidCount = loan.paidInstallments
    val nextDate = loan.nextPaymentDate?.format(DateTimeFormatter.ofPattern("d MMM", Locale("es", "MX"))) ?: "—"
    val ink80 = Ink.copy(alpha = 0.7f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Yellow)
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
    ) {
        // Anillo decorativo
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 40.dp, y = (-40).dp)
                .size(160.dp)
                .border(28.dp, Ink.copy(alpha = 0.08f), CircleShape)
        )

        Column(modifier = Modifier.padding(22.dp)) {
            Eyebrow("Préstamo activo", color = ink80)

            Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(top = 6.dp)) {
                val whole = money.format(loan.amount).substringBefore(".")
                Text(whole, style = MoneyLarge, color = Ink)
                Text(".00", style = MaterialTheme.typography.titleLarge, color = Ink.copy(alpha = 0.6f), modifier = Modifier.padding(bottom = 4.dp))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(24.dp), modifier = Modifier.padding(top = 18.dp)) {
                Stat("Cuota mensual", money.format(loan.monthlyPayment))
                Stat("Plazo", "${loan.termMonths} meses")
                Stat("Pagadas", "$paidCount / ${loan.termMonths}")
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Ink.copy(alpha = 0.15f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(loan.progress.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(4.dp))
                        .background(Ink)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Próximo pago · $nextDate", style = MaterialTheme.typography.labelMedium, color = ink80)
                if (onClick != null) Text("Ver detalle →", style = MaterialTheme.typography.labelMedium, color = Ink)
            }
        }
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = Ink.copy(alpha = 0.6f))
        Text(value, style = MoneySmall, color = Ink, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 2.dp))
    }
}
