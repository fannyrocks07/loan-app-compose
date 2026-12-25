package com.example.loanapp.ui.screens.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.loanapp.ui.components.Eyebrow
import com.example.loanapp.ui.components.OnboardingHeader
import com.example.loanapp.ui.components.PrimaryButton
import com.example.loanapp.ui.theme.Ink
import com.example.loanapp.ui.theme.Line
import com.example.loanapp.ui.theme.MoneySmall
import com.example.loanapp.ui.theme.Surface1
import com.example.loanapp.ui.theme.TextDisabled
import com.example.loanapp.ui.theme.TextMuted
import com.example.loanapp.ui.theme.Yellow
import com.example.loanapp.viewmodel.ONBOARDING_STEPS
import com.example.loanapp.viewmodel.OnboardingViewModel

@Composable
fun PhoneScreen(
    viewModel: OnboardingViewModel,
    onCodeSent: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.codeSent) {
        if (state.codeSent) {
            viewModel.consumeCodeSent()
            onCodeSent()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Ink)
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        // Wordmark
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).background(Yellow),
                contentAlignment = Alignment.Center
            ) {
                Box(modifier = Modifier.size(10.dp).rotate(45f).clip(RoundedCornerShape(2.dp)).background(Ink))
            }
            Text("LoanApp", style = MaterialTheme.typography.titleLarge)
        }

        Spacer(Modifier.height(40.dp))

        OnboardingHeader(
            currentStep = 1,
            totalSteps = ONBOARDING_STEPS,
            title = "¿Cuál es tu\nnúmero?",
            subtitle = "Te enviaremos un código por SMS para confirmar que eres tú."
        )

        Spacer(Modifier.height(36.dp))

        Eyebrow("Número de celular")

        val hasError = state.errorMessage != null
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp)
                .height(60.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Surface1)
                .border(1.5.dp, if (hasError) MaterialTheme.colorScheme.error else Yellow, RoundedCornerShape(16.dp))
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("+52", style = MoneySmall, color = TextMuted)
            Box(modifier = Modifier.width(1.dp).height(24.dp).background(Line))
            BasicTextField(
                value = state.phone,
                onValueChange = viewModel::onPhoneChange,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                textStyle = MaterialTheme.typography.titleLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                ),
                cursorBrush = SolidColor(Yellow),
                modifier = Modifier.weight(1f),
                decorationBox = { inner ->
                    if (state.phone.isEmpty()) {
                        Text("55 1234 5678", style = MaterialTheme.typography.titleLarge, color = TextDisabled)
                    }
                    inner()
                }
            )
        }
        Text(
            text = state.errorMessage ?: "${state.phone.length}/10 dígitos",
            style = MaterialTheme.typography.bodySmall,
            color = if (hasError) MaterialTheme.colorScheme.error else TextMuted,
            modifier = Modifier.padding(top = 8.dp)
        )

        Spacer(Modifier.weight(1f))

        Text(
            text = "Al continuar aceptas los Términos y el Aviso de privacidad.",
            style = MaterialTheme.typography.bodySmall,
            color = TextDisabled,
            modifier = Modifier.padding(bottom = 14.dp)
        )
        PrimaryButton(
            text = "Enviar código",
            loading = state.isSendingCode,
            enabled = state.phone.length == 10,
            onClick = viewModel::sendCode
        )
    }
}
