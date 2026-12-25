package com.example.loanapp.ui.screens.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.loanapp.ui.components.BackButton
import com.example.loanapp.ui.components.OnboardingHeader
import com.example.loanapp.ui.theme.Ink
import com.example.loanapp.ui.theme.Line
import com.example.loanapp.ui.theme.Surface1
import com.example.loanapp.ui.theme.TextDisabled
import com.example.loanapp.ui.theme.TextMuted
import com.example.loanapp.ui.theme.Yellow
import com.example.loanapp.viewmodel.MOCK_OTP
import com.example.loanapp.viewmodel.ONBOARDING_STEPS
import com.example.loanapp.viewmodel.OnboardingViewModel

@Composable
fun OtpScreen(
    viewModel: OnboardingViewModel,
    onVerified: () -> Unit,
    onBack: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.otpVerified) {
        if (state.otpVerified) {
            viewModel.consumeOtpVerified()
            onVerified()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Ink)
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        BackButton(onClick = onBack)
        Spacer(Modifier.height(28.dp))

        OnboardingHeader(
            currentStep = 2,
            totalSteps = ONBOARDING_STEPS,
            title = "Ingresa el\ncódigo",
            subtitle = "Lo enviamos al +52 ${formatPhone(state.phone)}"
        )

        Spacer(Modifier.height(40.dp))

        // Seis cuadros; el "activo" lleva borde amarillo y cursor
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            repeat(6) { index ->
                val char = state.otp.getOrNull(index)?.toString() ?: ""
                val active = index == state.otp.length && !state.isVerifyingOtp
                val borderColor = when {
                    state.errorMessage != null -> MaterialTheme.colorScheme.error
                    active -> Yellow
                    else -> Line
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(64.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Surface1)
                        .border(if (active) 2.dp else 1.5.dp, borderColor, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (char.isNotEmpty()) {
                        Text(char, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    } else if (active) {
                        Box(modifier = Modifier.width(2.dp).height(28.dp).background(Yellow))
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        Box(modifier = Modifier.fillMaxWidth().height(24.dp), contentAlignment = Alignment.Center) {
            when {
                state.isVerifyingOtp -> Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Yellow)
                    Text("Verificando…", style = MaterialTheme.typography.bodyMedium, color = TextMuted, modifier = Modifier.padding(start = 8.dp))
                }
                state.errorMessage != null -> Text(
                    state.errorMessage!!,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
                else -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("¿No recibiste el código?", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                    val canResend = state.resendSeconds == 0 && !state.isSendingCode
                    Text(
                        text = if (canResend) "Reenviar" else "Reenviar en 0:${state.resendSeconds.toString().padStart(2, '0')}",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (canResend) Yellow else TextDisabled,
                        modifier = Modifier
                            .padding(start = 6.dp)
                            .clickable(enabled = canResend, onClick = viewModel::resendCode)
                    )
                }
            }
        }

        Spacer(Modifier.weight(1f))

        // Teclado numérico propio
        NumPad(
            onDigit = { d -> if (state.otp.length < 6) viewModel.onOtpChange(state.otp + d) },
            onDelete = { if (state.otp.isNotEmpty()) viewModel.onOtpChange(state.otp.dropLast(1)) },
            enabled = !state.isVerifyingOtp
        )

        Text(
            text = "Mockup: el código de prueba es $MOCK_OTP",
            style = MaterialTheme.typography.bodySmall,
            color = TextDisabled,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
        )
    }
}

@Composable
private fun NumPad(onDigit: (String) -> Unit, onDelete: () -> Unit, enabled: Boolean) {
    val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("", "0", "⌫"))
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                row.forEach { key ->
                    if (key.isEmpty()) {
                        Spacer(Modifier.weight(1f))
                    } else {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Surface1)
                                .clickable(enabled = enabled) { if (key == "⌫") onDelete() else onDigit(key) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (key == "⌫") {
                                Icon(Icons.AutoMirrored.Outlined.Backspace, contentDescription = "Borrar", modifier = Modifier.size(22.dp))
                            } else {
                                Text(key, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatPhone(phone: String): String =
    if (phone.length == 10) "${phone.substring(0, 2)} ${phone.substring(2, 6)} ${phone.substring(6)}" else phone
