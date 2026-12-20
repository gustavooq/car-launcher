package com.carlauncher.minimal.ui.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carlauncher.minimal.ui.theme.LocalLauncherTheme
import com.carlauncher.minimal.viewmodel.PermissionsStatus

@Composable
fun OnboardingScreen(
    permissions: PermissionsStatus,
    onRequestNotificationAccess: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onRequestDefaultLauncher: () -> Unit,
    onFinish: () -> Unit
) {
    val theme = LocalLauncherTheme.current
    val cfg = theme.config

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cfg.backgroundColor)
            .padding(horizontal = 36.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Bem-vindo ao Launcher",
                    color = cfg.textPrimary,
                    fontFamily = theme.uiFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = (32 * theme.scaleFactor).sp
                )
                TextButton(onClick = onFinish) {
                    Text(
                        text = "Pular",
                        color = cfg.textSecondary,
                        fontFamily = theme.uiFont,
                        fontSize = (18 * theme.scaleFactor).sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Configure as permissões essenciais para navegação, música e velocímetro.",
                color = cfg.textSecondary,
                fontFamily = theme.uiFont,
                fontSize = (16 * theme.scaleFactor).sp
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            OnboardingPermissionCard(
                icon = Icons.Outlined.Notifications,
                title = "Acesso a Notificações",
                description = "Exibe rotas do Maps/Waze e controla sua música.",
                isGranted = permissions.hasNotificationAccess,
                actionLabel = "Permitir",
                isPrimary = true,
                onClick = onRequestNotificationAccess,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )

            OnboardingPermissionCard(
                icon = Icons.Outlined.LocationOn,
                title = "Localização (GPS)",
                description = "Ativa o velocímetro em tempo real ao dirigir.",
                isGranted = permissions.hasLocationPermission,
                actionLabel = "Permitir",
                isPrimary = true,
                onClick = onRequestLocationPermission,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )

            OnboardingPermissionCard(
                icon = Icons.Outlined.Home,
                title = "Launcher Padrão",
                description = "Abre este painel automaticamente ao iniciar.",
                isGranted = permissions.isDefaultLauncher,
                actionLabel = "Definir",
                isPrimary = false,
                onClick = onRequestDefaultLauncher,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Button(
                onClick = onFinish,
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = theme.accent,
                    contentColor = Color.White
                ),
                modifier = Modifier.height(54.dp)
            ) {
                Text(
                    text = "Continuar",
                    fontFamily = theme.uiFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = (16 * theme.scaleFactor).sp,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }
    }
}

@Composable
private fun OnboardingPermissionCard(
    icon: ImageVector,
    title: String,
    description: String,
    isGranted: Boolean,
    actionLabel: String,
    isPrimary: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalLauncherTheme.current
    val cfg = theme.config
    val green = Color(0xFF10B981)

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cfg.cardCornerRadius),
        color = cfg.surfaceColor,
        border = BorderStroke(cfg.cardBorderWidth, cfg.borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = cfg.textPrimary,
                modifier = Modifier.size(54.dp)
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = title,
                    color = cfg.textPrimary,
                    fontFamily = theme.uiFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = (20 * theme.scaleFactor).sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = description,
                    color = cfg.textSecondary,
                    fontFamily = theme.uiFont,
                    fontSize = (15 * theme.scaleFactor).sp,
                    textAlign = TextAlign.Center
                )
            }

            if (isGranted) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = green.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, green.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "Permitido ✓",
                        color = green,
                        fontFamily = theme.uiFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = (15 * theme.scaleFactor).sp,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                    )
                }
            } else if (isPrimary) {
                Button(
                    onClick = onClick,
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = theme.accent,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(
                        text = actionLabel,
                        fontFamily = theme.uiFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = (15 * theme.scaleFactor).sp
                    )
                }
            } else {
                OutlinedButton(
                    onClick = onClick,
                    shape = RoundedCornerShape(26.dp),
                    border = BorderStroke(1.dp, cfg.borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(
                        text = actionLabel,
                        color = cfg.textPrimary,
                        fontFamily = theme.uiFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = (15 * theme.scaleFactor).sp
                    )
                }
            }
        }
    }
}
