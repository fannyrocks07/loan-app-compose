package com.example.loanapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.loanapp.ui.theme.Line
import com.example.loanapp.ui.theme.LineSoft
import com.example.loanapp.ui.theme.Surface1
import com.example.loanapp.ui.theme.Surface2
import com.example.loanapp.ui.theme.TextMuted
import com.example.loanapp.ui.theme.TextSecondary
import com.example.loanapp.ui.theme.Yellow
import com.example.loanapp.ui.theme.YellowBorder
import com.example.loanapp.ui.theme.YellowSoft

/** Barra de pasos + "PASO N DE M" + título + subtítulo. */
@Composable
fun OnboardingHeader(
    currentStep: Int,
    totalSteps: Int,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        StepBar(currentStep = currentStep, totalSteps = totalSteps)
        Eyebrow("Paso $currentStep de $totalSteps", modifier = Modifier.padding(top = 12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(top = 6.dp)
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary,
            modifier = Modifier.padding(top = 10.dp)
        )
    }
}

@Composable
fun StepBar(currentStep: Int, totalSteps: Int, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(totalSteps) { index ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (index < currentStep) Yellow else Line)
            )
        }
    }
}

/** Etiqueta pequeña en mayúsculas: "PRÉSTAMO ACTIVO", "DOMICILIO"… */
@Composable
fun Eyebrow(text: String, modifier: Modifier = Modifier, color: Color = TextMuted) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = color,
        modifier = modifier
    )
}

/** Tarjeta gris estándar (Surface1, radio 16-20). */
@Composable
fun DarkCard(
    modifier: Modifier = Modifier,
    radius: Int = 18,
    border: Color? = null,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(radius.dp))
            .background(Surface1)
            .let { if (border != null) it.border(1.dp, border, RoundedCornerShape(radius.dp)) else it }
    ) { content() }
}

/** Chip amarillo tenue: "Identidad verificada", "Al corriente". */
@Composable
fun YellowChip(text: String, icon: ImageVector? = Icons.Filled.VerifiedUser, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(YellowSoft)
            .border(1.dp, YellowBorder, RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (icon != null) Icon(icon, contentDescription = null, tint = Yellow, modifier = Modifier.size(12.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, color = Yellow)
    }
}

/** Banda informativa con icono amarillo a la izquierda (candado, cámara…). */
@Composable
fun InfoBand(icon: ImageVector, text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Surface1)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Surface2),
            contentAlignment = Alignment.Center
        ) { Icon(icon, contentDescription = null, tint = Yellow, modifier = Modifier.size(18.dp)) }
        Text(text, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}

/** Fila "etiqueta chica / valor" usada en Datos, Perfil y Detalle. */
@Composable
fun LabelValue(label: String, value: String, modifier: Modifier = Modifier, valueStyle: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.titleMedium) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        Text(value, style = valueStyle, modifier = Modifier.padding(top = 2.dp))
    }
}

@Composable
fun ListDivider(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth().height(1.dp).background(LineSoft))
}

/** Avatar con iniciales en amarillo. */
@Composable
fun InitialsAvatar(initials: String, size: Int = 68, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size.dp)
            .clip(RoundedCornerShape((size / 3).dp))
            .background(Yellow),
        contentAlignment = Alignment.Center
    ) {
        Text(
            initials,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onPrimary,
            fontWeight = FontWeight.Bold
        )
    }
}

/** Círculo amarillo pequeño con icono negro (CTA "+", cámara). */
@Composable
fun YellowIconBadge(icon: ImageVector, size: Int = 44, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size.dp)
            .clip(RoundedCornerShape((size / 3).dp))
            .background(Yellow),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size((size / 2).dp))
    }
}

@Composable
fun RowScope.Spacer1() { Box(modifier = Modifier.weight(1f)) }

@Composable
fun Dot(color: Color = Yellow, size: Int = 8) {
    Box(modifier = Modifier.size(size.dp).clip(CircleShape).background(color))
}
