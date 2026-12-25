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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.CenterFocusWeak
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.unit.dp
import com.example.loanapp.ui.components.BackButton
import com.example.loanapp.ui.components.InfoBand
import com.example.loanapp.ui.components.OnboardingHeader
import com.example.loanapp.ui.components.PrimaryButton
import com.example.loanapp.ui.components.YellowIconBadge
import com.example.loanapp.ui.theme.Ink
import com.example.loanapp.ui.theme.Line
import com.example.loanapp.ui.theme.Surface1
import com.example.loanapp.ui.theme.Surface2
import com.example.loanapp.ui.theme.TextMuted
import com.example.loanapp.ui.theme.Yellow
import com.example.loanapp.viewmodel.IneSide
import com.example.loanapp.viewmodel.ONBOARDING_STEPS
import com.example.loanapp.viewmodel.OnboardingViewModel

@Composable
fun IneCaptureScreen(
    viewModel: OnboardingViewModel,
    onProcessed: () -> Unit,
    onBack: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.ineProcessed) {
        if (state.ineProcessed) {
            viewModel.consumeIneProcessed()
            onProcessed()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Ink)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        BackButton(onClick = onBack)
        Spacer(Modifier.height(28.dp))

        OnboardingHeader(
            currentStep = 3,
            totalSteps = ONBOARDING_STEPS,
            title = "Verifica tu\nidentidad",
            subtitle = "Toma una foto del frente y reverso de tu INE."
        )

        Spacer(Modifier.height(28.dp))

        IneSlot(
            label = "Frente",
            hint = "Donde aparece tu foto",
            captured = state.frontCaptured,
            capturing = state.isCapturing == IneSide.FRONT,
            onCapture = { viewModel.captureIne(IneSide.FRONT) },
            onRetake = { viewModel.retakeIne(IneSide.FRONT) }
        )

        Spacer(Modifier.height(22.dp))

        IneSlot(
            label = "Reverso",
            hint = "Donde aparece el código de barras",
            captured = state.backCaptured,
            capturing = state.isCapturing == IneSide.BACK,
            onCapture = { viewModel.captureIne(IneSide.BACK) },
            onRetake = { viewModel.retakeIne(IneSide.BACK) }
        )

        Spacer(Modifier.height(28.dp))

        InfoBand(
            icon = Icons.Filled.Lock,
            text = "Tus documentos se cifran y solo se usan para validar tu identidad."
        )

        Spacer(Modifier.height(14.dp))

        PrimaryButton(
            text = "Continuar",
            enabled = state.frontCaptured && state.backCaptured && state.isCapturing == null,
            loading = state.isProcessingIne,
            onClick = viewModel::processIne
        )
        Spacer(Modifier.height(12.dp))
    }

    if (state.isProcessingIne) {
        AlertDialog(
            onDismissRequest = { },
            confirmButton = { },
            containerColor = Surface1,
            title = { Text("Leyendo tu INE…", style = MaterialTheme.typography.titleLarge) },
            text = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp, color = Yellow)
                    Text(
                        "Estamos extrayendo tus datos de forma segura.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }
            }
        )
    }
}

@Composable
private fun IneSlot(
    label: String,
    hint: String,
    captured: Boolean,
    capturing: Boolean,
    onCapture: () -> Unit,
    onRetake: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(label, style = MaterialTheme.typography.titleMedium)
                Text(hint, style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
            if (captured) {
                Text(
                    "Repetir",
                    style = MaterialTheme.typography.labelMedium,
                    color = Yellow,
                    modifier = Modifier.clickable(onClick = onRetake).padding(8.dp)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        val shape = RoundedCornerShape(18.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(shape)
                .background(Surface1)
                .border(1.5.dp, if (captured) Yellow else Line, shape)
                .clickable(enabled = !captured && !capturing, onClick = onCapture)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                capturing -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Yellow)
                    Text("Capturando…", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 12.dp))
                }
                captured -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    // "Credencial" esquemática
                    Box(
                        modifier = Modifier.width(56.dp).height(72.dp).clip(RoundedCornerShape(8.dp)).background(Surface2),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Outlined.Person, contentDescription = null, tint = TextMuted, modifier = Modifier.size(28.dp)) }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                        SkeletonLine(0.7f); SkeletonLine(0.9f); SkeletonLine(0.55f)
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                            Icon(Icons.Filled.Check, contentDescription = null, tint = Yellow, modifier = Modifier.size(16.dp))
                            Text("Foto capturada", style = MaterialTheme.typography.labelMedium, color = Yellow, modifier = Modifier.padding(start = 6.dp))
                        }
                    }
                }
                else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    YellowIconBadge(Icons.Outlined.CenterFocusWeak, size = 48)
                    Text("Toca para tomar foto", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 10.dp))
                }
            }
        }
    }
}

@Composable
private fun SkeletonLine(fraction: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth(fraction)
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Surface2)
    )
}
