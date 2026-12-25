package com.example.loanapp.ui.screens.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.NoPhotography
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.loanapp.ui.components.BackButton
import com.example.loanapp.ui.components.Eyebrow
import com.example.loanapp.ui.components.InfoBand
import com.example.loanapp.ui.components.PrimaryButton
import com.example.loanapp.ui.theme.DangerSoft
import com.example.loanapp.ui.theme.Ink
import com.example.loanapp.ui.theme.Line
import com.example.loanapp.ui.theme.MoneyMedium
import com.example.loanapp.ui.theme.TextDisabled
import com.example.loanapp.ui.theme.TextMuted
import com.example.loanapp.ui.theme.TextSecondary
import com.example.loanapp.ui.theme.Yellow
import com.example.loanapp.ui.theme.YellowBorder
import com.example.loanapp.ui.theme.YellowSoft
import com.example.loanapp.viewmodel.BiometricPhase
import com.example.loanapp.viewmodel.LivenessPrompt
import com.example.loanapp.viewmodel.ONBOARDING_STEPS
import com.example.loanapp.viewmodel.OnboardingViewModel

@Composable
fun BiometricScreen(
    viewModel: OnboardingViewModel,
    onVerified: () -> Unit,
    onBack: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Ink)
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BackButton(onClick = onBack)
            Eyebrow("Paso 4 de $ONBOARDING_STEPS")
        }

        Spacer(Modifier.height(28.dp))

        AnimatedContent(targetState = state.biometricPhase, label = "phase") { phase ->
            when (phase) {
                BiometricPhase.INTRO -> Intro(onStart = viewModel::startLiveness)
                BiometricPhase.LIVENESS -> Liveness(prompt = state.livenessPrompt, progress = state.livenessProgress)
                BiometricPhase.MATCHING -> Matching()
                BiometricPhase.SUCCESS -> Result(success = true, score = state.matchScore, onPrimary = onVerified)
                BiometricPhase.FAILED -> Result(success = false, score = state.matchScore, onPrimary = viewModel::retryBiometric)
            }
        }
    }
}

@Composable
private fun Intro(onStart: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Reconocimiento facial", style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Text(
            "Vamos a tomarte una selfie y compararla con la foto de tu INE.",
            style = MaterialTheme.typography.bodyMedium, color = TextSecondary,
            textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp)
        )

        Box(
            modifier = Modifier.padding(top = 36.dp).size(140.dp).clip(CircleShape).background(YellowSoft).border(1.dp, YellowBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Outlined.Face, contentDescription = null, tint = Yellow, modifier = Modifier.size(72.dp)) }

        Spacer(Modifier.height(32.dp))

        Column(modifier = Modifier.fillMaxWidth()) {
            Text("Para una buena lectura:", style = MaterialTheme.typography.titleMedium)
            Tip(Icons.Outlined.Lightbulb, "Busca un lugar bien iluminado")
            Tip(Icons.Outlined.NoPhotography, "Quítate lentes oscuros, gorra o cubrebocas")
            Tip(Icons.Outlined.Visibility, "Mira directo a la cámara frontal")
        }

        Spacer(Modifier.weight(1f))
        PrimaryButton(text = "Comenzar", onClick = onStart)
        Text(
            "Mockup: la cámara no se abre, la prueba de vida se simula.",
            style = MaterialTheme.typography.bodySmall, color = TextDisabled,
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}

@Composable
private fun Tip(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 12.dp)) {
        Icon(icon, contentDescription = null, tint = Yellow, modifier = Modifier.size(20.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(start = 12.dp))
    }
}

@Composable
private fun Liveness(prompt: LivenessPrompt, progress: Float) {
    val animated by animateFloatAsState(progress, tween(120), label = "progress")
    val prompts = LivenessPrompt.values()
    val currentIndex = prompts.indexOf(prompt)

    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Prueba de vida", style = MaterialTheme.typography.headlineSmall)
        Text("Mantén tu rostro dentro del círculo", style = MaterialTheme.typography.bodyMedium, color = TextSecondary, modifier = Modifier.padding(top = 6.dp))

        Box(modifier = Modifier.padding(top = 36.dp).size(280.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 10.dp.toPx()
                val inset = stroke / 2
                val arc = Size(size.width - stroke, size.height - stroke)
                drawArc(Line, -90f, 360f, false, Offset(inset, inset), arc, style = Stroke(stroke, cap = StrokeCap.Round))
                drawArc(Yellow, -90f, 360f * animated, false, Offset(inset, inset), arc, style = Stroke(stroke, cap = StrokeCap.Round))
            }
            Box(
                modifier = Modifier.size(232.dp).clip(CircleShape).background(Color(0xFF1A1A1D)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.Face, contentDescription = null, tint = Color.White.copy(alpha = 0.18f), modifier = Modifier.size(150.dp))
                Corner(Alignment.TopStart); Corner(Alignment.TopEnd); Corner(Alignment.BottomStart); Corner(Alignment.BottomEnd)
            }
        }

        Spacer(Modifier.height(32.dp))

        AnimatedContent(targetState = prompt.instruction, label = "instruction") { text ->
            Text(
                text, style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
            )
        }
        Text("${(animated * 100).toInt()}%", style = MaterialTheme.typography.titleMedium, color = Yellow, modifier = Modifier.padding(top = 8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 24.dp)) {
            prompts.forEachIndexed { i, _ ->
                Box(modifier = Modifier.width(32.dp).height(6.dp).clip(RoundedCornerShape(3.dp)).background(if (i <= currentIndex) Yellow else Line))
            }
        }

        Spacer(Modifier.weight(1f))
        InfoBand(Icons.Outlined.Videocam, "Después compararemos tu rostro con la foto de tu INE.")
    }
}

/** Esquinas amarillas del visor, dentro del círculo. */
@Composable
private fun androidx.compose.foundation.layout.BoxScope.Corner(alignment: Alignment) {
    val c = Yellow
    Box(
        modifier = Modifier
            .align(alignment)
            .padding(16.dp)
            .size(22.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = 3.dp.toPx()
            val top = alignment == Alignment.TopStart || alignment == Alignment.TopEnd
            val left = alignment == Alignment.TopStart || alignment == Alignment.BottomStart
            val y = if (top) w / 2 else size.height - w / 2
            val x = if (left) w / 2 else size.width - w / 2
            drawLine(c, Offset(0f, y), Offset(size.width, y), w, StrokeCap.Round)
            drawLine(c, Offset(x, 0f), Offset(x, size.height), w, StrokeCap.Round)
        }
    }
}

@Composable
private fun Matching() {
    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(80.dp))
        CircularProgressIndicator(modifier = Modifier.size(56.dp), strokeWidth = 4.dp, color = Yellow, trackColor = Line)
        Text(
            "Comparando tu rostro con la foto de tu INE…",
            style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 24.dp)
        )
        Text("Esto puede tardar unos segundos.", style = MaterialTheme.typography.bodyMedium, color = TextMuted, modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
private fun Result(success: Boolean, score: Int, onPrimary: () -> Unit) {
    val accent = if (success) Yellow else MaterialTheme.colorScheme.error
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(if (success) YellowSoft else DangerSoft)
                .border(1.dp, if (success) YellowBorder else MaterialTheme.colorScheme.error.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                if (success) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
                contentDescription = null, tint = accent, modifier = Modifier.size(64.dp)
            )
            Text(
                if (success) "¡Identidad confirmada!" else "Verificación no superada",
                style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 12.dp)
            )
            Text("Coincidencia: $score%", style = MoneyMedium, color = accent, modifier = Modifier.padding(top = 4.dp))
            Text(
                if (success) "Tu selfie coincide con la fotografía de tu INE."
                else "Revisa la iluminación y que tu rostro esté descubierto. Puedes volver a intentarlo.",
                style = MaterialTheme.typography.bodyMedium, color = TextSecondary,
                textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp)
            )
        }
        Spacer(Modifier.weight(1f))
        PrimaryButton(text = if (success) "Continuar" else "Intentar de nuevo", onClick = onPrimary)
    }
}
