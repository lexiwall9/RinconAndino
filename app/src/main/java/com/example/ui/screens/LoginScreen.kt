package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.UserRole
import com.example.ui.theme.*
import com.example.viewmodel.LoginUiState
import com.example.viewmodel.RinconUiEvent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(    state: LoginUiState,
                    onEvent: (RinconUiEvent) -> Unit,
                    onNavigate: (UserRole) -> Unit) {
    // Launch standard navigation once isSuccess is true
    LaunchedEffect(state.isSuccess, state.activeRole) {
        if (state.isSuccess && state.activeRole != null) {
            onNavigate(state.activeRole)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkWood)
    ) {
        // Top background image with transparent brown overlay
        Image(
            painter = painterResource(id = R.drawable.img_hero_restaurant),
            contentDescription = "Restaurante",
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.40f)
                .align(Alignment.TopCenter),
            contentScale = ContentScale.Crop,
            alpha = 0.55f
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.40f)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            DarkWood.copy(alpha = 0.7f),
                            DarkWood
                        )
                    )
                )
        )

        // Main content in a Column with top spacing
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(28.dp))

            // Brand Logo Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Terrain,
                    contentDescription = "Logo",
                    tint = AndeanGold,
                    modifier = Modifier.size(34.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "RINCÓN ANDINO",
                    color = SoftBone,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
            }
            Text(
                text = "Cocina que te abraza",
                color = AndeanGold,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // Nested central card for roles
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SoftBone),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Seleccione su Rol",
                        color = TextDark,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Text(
                        text = "Elija el perfil con el que ingresará al sistema.",
                        color = TextDark.copy(alpha = 0.70f),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Role List
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        items(UserRole.values()) { role ->
                            val isSelected = state.selectedRole == role
                            val cardBg = if (isSelected) WarmSand else SoftBone.copy(alpha = 0.5f)
                            val borderThickness = if (isSelected) 2.dp else 1.dp
                            val borderColor = if (isSelected) AndeanGreen else GrayBorder
                            val iconColor = if (isSelected) AndeanGreen else TextDark.copy(alpha = 0.5f)

                            val icon = when (role) {
                                UserRole.RECEPCION -> Icons.Default.ReceiptLong
                                UserRole.ADMINISTRADOR -> Icons.Default.AdminPanelSettings
                                UserRole.REPARTIDOR -> Icons.Default.Motorcycle
                                UserRole.CLIENTE -> Icons.Default.Person
                            }

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onEvent(RinconUiEvent.SelectRole(role)) }
                                    .testTag("role_${role.name.lowercase()}"),
                                shape = RoundedCornerShape(16.dp),
                                color = cardBg,
                                border = BorderStroke(borderThickness, borderColor),
                                shadowElevation = if (isSelected) 4.dp else 0.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(14.dp)
                                        .fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Custom Icon container
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (isSelected) AndeanGreen.copy(alpha = 0.15f)
                                                else GrayBorder.copy(alpha = 0.3f)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = role.displayName,
                                            tint = iconColor,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(16.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = role.displayName,
                                            color = TextDark,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = role.description,
                                            color = TextDark.copy(alpha = 0.65f),
                                            fontSize = 11.sp,
                                            lineHeight = 14.sp
                                        )
                                    }

                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { onEvent(RinconUiEvent.SelectRole(role)) },
                                        colors = RadioButtonDefaults.colors(
                                            selectedColor = AndeanGreen,
                                            unselectedColor = TextDark.copy(alpha = 0.4f)
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Clickable Login Action
            Button(
                onClick = { onEvent(RinconUiEvent.PerformLogin) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = AndeanGreen,
                    contentColor = SoftBone
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(bottom = 4.dp)
                    .testTag("login_button"),
                enabled = !state.isLoading
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        color = SoftBone,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "INGRESAR AL SISTEMA",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = "Ingresar",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Text(
                text = "Versión Desarrollo v2.1 • Cusco, PE",
                color = SoftBone.copy(alpha = 0.45f),
                fontSize = 10.sp,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        }
    }
}
