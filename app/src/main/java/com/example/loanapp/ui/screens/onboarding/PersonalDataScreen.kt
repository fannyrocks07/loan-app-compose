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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.loanapp.data.model.PersonalData
import com.example.loanapp.ui.components.BackButton
import com.example.loanapp.ui.components.Eyebrow
import com.example.loanapp.ui.components.ListDivider
import com.example.loanapp.ui.components.PrimaryButton
import com.example.loanapp.ui.theme.Ink
import com.example.loanapp.ui.theme.Surface1
import com.example.loanapp.ui.theme.TextMuted
import com.example.loanapp.ui.theme.Yellow
import com.example.loanapp.ui.theme.YellowBorder
import com.example.loanapp.ui.theme.YellowSoft
import com.example.loanapp.viewmodel.ONBOARDING_STEPS
import com.example.loanapp.viewmodel.OnboardingViewModel

@Composable
fun PersonalDataScreen(
    viewModel: OnboardingViewModel,
    onCompleted: (phone: String, data: PersonalData) -> Unit,
    onBack: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    val d = state.personalData

    LaunchedEffect(state.onboardingComplete) {
        if (state.onboardingComplete) onCompleted(state.phone, state.personalData)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Ink)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BackButton(onClick = onBack)
            Eyebrow("Paso 5 de $ONBOARDING_STEPS")
        }

        Text("Confirma tus datos", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 24.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(YellowSoft)
                .border(1.dp, YellowBorder, RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = Yellow, modifier = Modifier.size(18.dp))
            Text("Extraídos de tu INE y verificados con tu rostro", style = MaterialTheme.typography.titleSmall)
        }

        Eyebrow("Datos personales", modifier = Modifier.padding(top = 20.dp))
        Group {
            EditableRow("Nombre(s)", d.firstName) { v -> viewModel.onPersonalDataChange { it.copy(firstName = v) } }
            ListDivider()
            EditableRow("Apellido paterno", d.lastName) { v -> viewModel.onPersonalDataChange { it.copy(lastName = v) } }
            ListDivider()
            EditableRow("Apellido materno", d.secondLastName) { v -> viewModel.onPersonalDataChange { it.copy(secondLastName = v) } }
            ListDivider()
            EditableRow("CURP", d.curp, mono = true) { v -> viewModel.onPersonalDataChange { it.copy(curp = v.uppercase().take(18)) } }
            ListDivider()
            EditableRow("Fecha de nacimiento", d.birthDate) { v -> viewModel.onPersonalDataChange { it.copy(birthDate = v.take(10)) } }
        }

        Eyebrow("Domicilio", modifier = Modifier.padding(top = 20.dp))
        Group {
            EditableRow("Calle y número", d.street) { v -> viewModel.onPersonalDataChange { it.copy(street = v) } }
            ListDivider()
            EditableRow("Colonia", d.neighborhood) { v -> viewModel.onPersonalDataChange { it.copy(neighborhood = v) } }
            ListDivider()
            EditableRow("Código postal", d.postalCode) { v -> viewModel.onPersonalDataChange { it.copy(postalCode = v.filter { c -> c.isDigit() }.take(5)) } }
            ListDivider()
            EditableRow("Municipio / Alcaldía", d.city) { v -> viewModel.onPersonalDataChange { it.copy(city = v) } }
            ListDivider()
            EditableRow("Estado", d.state) { v -> viewModel.onPersonalDataChange { it.copy(state = v) } }
        }

        state.errorMessage?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 10.dp))
        }

        Spacer(Modifier.height(28.dp))
        PrimaryButton(
            text = "Confirmar y continuar",
            loading = state.isSavingData,
            enabled = d.isComplete,
            onClick = viewModel::savePersonalData
        )
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun Group(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Surface1)
            .padding(horizontal = 16.dp)
    ) { content() }
}

/** Fila etiqueta/valor con lápiz; al tocar el lápiz el valor se vuelve editable en línea. */
@Composable
private fun EditableRow(label: String, value: String, mono: Boolean = false, onChange: (String) -> Unit) {
    var editing by remember { mutableStateOf(false) }
    val valueStyle = if (mono) MaterialTheme.typography.titleMedium.copy(letterSpacing = 1.sp) else MaterialTheme.typography.titleMedium

    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = TextMuted)
            if (editing) {
                BasicTextField(
                    value = value,
                    onValueChange = onChange,
                    singleLine = true,
                    textStyle = valueStyle.copy(color = MaterialTheme.colorScheme.onSurface),
                    cursorBrush = SolidColor(Yellow),
                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp)
                )
            } else {
                Text(value.ifBlank { "—" }, style = valueStyle, modifier = Modifier.padding(top = 2.dp))
            }
        }
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable { editing = !editing },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (editing) Icons.Filled.Check else Icons.Outlined.Edit,
                contentDescription = if (editing) "Listo" else "Editar $label",
                tint = if (editing) Yellow else TextMuted,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
