package com.example.loanapp.ui.screens.profile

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.loanapp.ui.components.DarkCard
import com.example.loanapp.ui.components.Eyebrow
import com.example.loanapp.ui.components.InitialsAvatar
import com.example.loanapp.ui.components.LabelValue
import com.example.loanapp.ui.components.ListDivider
import com.example.loanapp.ui.components.SecondaryButton
import com.example.loanapp.ui.components.YellowChip
import com.example.loanapp.ui.theme.Ink
import com.example.loanapp.ui.theme.Surface2
import com.example.loanapp.ui.theme.TextMuted
import com.example.loanapp.ui.theme.Yellow
import com.example.loanapp.viewmodel.LoanViewModel

@Composable
fun ProfileScreen(
    onLoggedOut: () -> Unit,
    viewModel: LoanViewModel
) {
    val home by viewModel.homeState.collectAsState()
    val user = home.user
    val data = home.personalData
    val initials = user?.fullName?.split(" ")?.filter { it.isNotBlank() }?.let { parts ->
        (parts.firstOrNull()?.take(1) ?: "") + (parts.getOrNull(2) ?: parts.getOrNull(1))?.take(1).orEmpty()
    }?.uppercase() ?: "—"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Ink)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Text("Perfil", style = MaterialTheme.typography.headlineMedium)

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(top = 20.dp)) {
            InitialsAvatar(initials)
            Column {
                Text(user?.fullName ?: "—", style = MaterialTheme.typography.titleLarge)
                if (home.phone.isNotBlank()) Text("+52 ${home.phone}", style = MaterialTheme.typography.bodyMedium, color = TextMuted, modifier = Modifier.padding(top = 2.dp))
                YellowChip("Identidad verificada", modifier = Modifier.padding(top = 8.dp))
            }
        }

        if (data != null) {
            DarkCard(modifier = Modifier.fillMaxWidth().padding(top = 20.dp)) {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    LabelValue("CURP", data.curp, Modifier.padding(vertical = 12.dp), valueStyle = MaterialTheme.typography.titleSmall.copy(letterSpacing = 1.sp))
                    ListDivider()
                    LabelValue("Fecha de nacimiento", data.birthDate, Modifier.padding(vertical = 12.dp), valueStyle = MaterialTheme.typography.titleSmall)
                    ListDivider()
                    LabelValue("Domicilio", data.fullAddress, Modifier.padding(vertical = 12.dp), valueStyle = MaterialTheme.typography.titleSmall)
                }
            }
        }

        Eyebrow("Cuenta", modifier = Modifier.padding(top = 20.dp))
        DarkCard(modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) {
            Column {
                OptionRow(Icons.Outlined.CreditCard, "Métodos de pago")
                ListDivider()
                OptionRow(Icons.Outlined.Description, "Mis documentos y contrato")
                ListDivider()
                OptionRow(Icons.Outlined.Notifications, "Notificaciones", trailing = { Toggle(on = true) })
                ListDivider()
                OptionRow(Icons.Outlined.Lock, "Seguridad y biometría")
                ListDivider()
                OptionRow(Icons.Outlined.HelpOutline, "Ayuda y soporte")
            }
        }

        Spacer(Modifier.height(24.dp))
        SecondaryButton(text = "Cerrar sesión") {
            viewModel.logout()
            onLoggedOut()
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun OptionRow(icon: ImageVector, label: String, trailing: (@Composable () -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { }.padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(Surface2), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = Yellow, modifier = Modifier.size(18.dp))
        }
        Text(label, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
        if (trailing != null) trailing() else Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextMuted)
    }
}

@Composable
private fun Toggle(on: Boolean) {
    Box(
        modifier = Modifier.width(44.dp).height(26.dp).clip(RoundedCornerShape(13.dp)).background(if (on) Yellow else Surface2),
        contentAlignment = if (on) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Box(modifier = Modifier.padding(3.dp).size(20.dp).clip(RoundedCornerShape(10.dp)).background(Ink))
    }
}
