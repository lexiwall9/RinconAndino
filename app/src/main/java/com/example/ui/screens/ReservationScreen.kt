package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.ReservationFormUiState
import com.example.viewmodel.RinconUiEvent

@Composable
fun StepIndicator(currentStep: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        val steps = listOf("Fecha y hora", "Tus datos", "Confirmación")
        for (i in 1..3) {
            val isCompleted = i < currentStep
            val isActive = i == currentStep
            val circleColor = if (isActive || isCompleted) AndeanGreen else GrayBorder
            val textStyleColor = if (isActive) AndeanGreen else if (isCompleted) TextDark else TextDark.copy(alpha = 0.5f)

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.width(90.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(circleColor),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    } else {
                        Text(
                            text = i.toString(),
                            color = if (isActive) Color.White else TextDark,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = steps[i - 1],
                    color = textStyleColor,
                    fontSize = 11.sp,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                    textAlign = TextAlign.Center
                )
            }
            if (i < 3) {
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(2.dp)
                        .background(if (i < currentStep) AndeanGreen else GrayBorder)
                        .align(Alignment.CenterVertically)
                        .padding(bottom = 12.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReservationScreen(
    state: ReservationFormUiState,
    onEvent: (RinconUiEvent) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToSuccess: () -> Unit
) {
    // Navigate to success screen upon successful booking registration
    LaunchedEffect(state.activeReservation) {
        if (state.activeReservation != null && state.step == 3) {
            onNavigateToSuccess()
        }
    }

    // Modern exact calendar list matching 2026 June
    val availableDates = listOf("05/06/2026", "06/06/2026", "07/06/2026", "08/06/2026", "09/06/2026")
    val availableDateLabels = listOf(
        Triple("Hoy", "05", "JUN"),
        Triple("Sáb", "06", "JUN"),
        Triple("Dom", "07", "JUN"),
        Triple("Lun", "08", "JUN"),
        Triple("Mar", "09", "JUN")
    )
    
    val availableTimes = listOf(
        "12:00", "12:30", "13:00", "13:30", "14:00", "14:30",
        "19:00", "19:30", "20:00", "20:30", "21:00", "21:30"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = if (state.step == 1) "Reserva tu mesa" else "Datos de tu reserva",
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    ) 
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (state.step == 2) {
                                onEvent(RinconUiEvent.UpdateReservationStep(1))
                            } else {
                                onNavigateBack()
                            }
                        },
                        modifier = Modifier.testTag("back_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Retroceder",
                            tint = TextDark
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { onEvent(RinconUiEvent.ClearReservationForm) }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Limpiar Formulario",
                            tint = TextDark
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ParchmentBg)
            )
        },
        containerColor = ParchmentBg
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Elegant M3 Visual Step Indicator
            StepIndicator(currentStep = state.step)
            
            Spacer(modifier = Modifier.height(12.dp))

            if (state.step == 1) {
                // ---------------- STEP 1: DATE & TIME SELECTOR ----------------
                
                // Guests Select Row
                Text(
                    text = "Selecciona cantidad de personas:",
                    color = TextDark,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SoftBone)
                        .border(1.dp, GrayBorder, RoundedCornerShape(14.dp))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.People, contentDescription = null, tint = AndeanGreen)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(text = "Número de personas", color = TextDark, fontSize = 14.sp)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        IconButton(
                            onClick = { 
                                if (state.guests > 1) {
                                    onEvent(RinconUiEvent.UpdateReservationGuests(state.guests - 1))
                                }
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(WarmSand)
                                .testTag("guests_dec")
                        ) {
                            Icon(imageVector = Icons.Default.Remove, contentDescription = "Menos", tint = TextDark, modifier = Modifier.size(16.dp))
                        }

                        Text(
                            text = "${state.guests} ${if (state.guests == 1) "persona" else "personas"}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark,
                            modifier = Modifier.testTag("guests_count")
                        )

                        IconButton(
                            onClick = { 
                                if (state.guests < 20) {
                                    onEvent(RinconUiEvent.UpdateReservationGuests(state.guests + 1))
                                }
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(WarmSand)
                                .testTag("guests_inc")
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = "Más", tint = TextDark, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Date Selection Chips Flow matching column 3
                Text(
                    text = "Selecciona la fecha:",
                    color = TextDark,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(availableDates.zip(availableDateLabels)) { (dateVal, labelTriple) ->
                        val isSelected = state.date == dateVal
                        val chipBg = if (isSelected) AndeanGreen else SoftBone
                        val chipBorder = if (isSelected) AndeanGreen else GrayBorder
                        val primaryTextColor = if (isSelected) Color.White else TextDark
                        val secondaryTextColor = if (isSelected) Color.White.copy(alpha = 0.82f) else TextDark.copy(alpha = 0.6f)

                        Box(
                            modifier = Modifier
                                .width(68.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(chipBg)
                                .border(1.dp, chipBorder, RoundedCornerShape(12.dp))
                                .clickable { onEvent(RinconUiEvent.UpdateReservationDate(dateVal)) }
                                .padding(vertical = 10.dp)
                                .testTag("date_chip_$dateVal"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = labelTriple.first, // "Hoy", "Sáb"
                                    color = secondaryTextColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = labelTriple.second, // "05", "06"
                                    color = primaryTextColor,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = labelTriple.third, // "JUN"
                                    color = secondaryTextColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Time Slots matching grid column 3
                Text(
                    text = "Selecciona la hora:",
                    color = TextDark,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                // Layout our time slots grid manually or inside an elegant Row/Column layout for scroll stability
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val chunks = availableTimes.chunked(3)
                    for (row in chunks) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            for (timeVal in row) {
                                val isSelected = state.time == timeVal
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSelected) AndeanGreen else SoftBone)
                                        .border(1.dp, if (isSelected) AndeanGreen else GrayBorder, RoundedCornerShape(10.dp))
                                        .clickable { onEvent(RinconUiEvent.UpdateReservationTime(timeVal)) }
                                        .padding(vertical = 12.dp)
                                        .testTag("time_chip_$timeVal"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = timeVal,
                                        color = if (isSelected) Color.White else TextDark,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Mesas se reservan por 2 horas disclaimer card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = null,
                        tint = TextDark.copy(alpha = 0.5f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Las mesas se reservan por 2 horas.",
                        color = TextDark.copy(alpha = 0.6f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Navigation Continue
                Button(
                    onClick = {
                        if (state.date.isBlank() || state.time.isBlank()) {
                            onEvent(RinconUiEvent.UpdateReservationStep(1)) // Trigger warning or fallback
                        } else {
                            onEvent(RinconUiEvent.UpdateReservationStep(2))
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen, contentColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("btn_continue_reservation_1"),
                    enabled = state.date.isNotBlank() && state.time.isNotBlank()
                ) {
                    Text(
                        text = "Continuar",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))

            } else if (state.step == 2) {
                // ---------------- STEP 2: PERSONAL INPUT DETAILS ----------------

                // Booking Summary Card with Cambiar Link
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = WarmSand.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = null,
                                    tint = AndeanGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                val displayDate = when (state.date) {
                                    "05/06/2026" -> "Viernes, 5 de junio"
                                    "06/06/2026" -> "Sábado, 6 de junio"
                                    "07/06/2026" -> "Domingo, 7 de junio"
                                    "08/06/2026" -> "Lunes, 8 de junio"
                                    "09/06/2026" -> "Martes, 9 de junio"
                                    else -> state.date
                                }
                                Text(
                                    text = displayDate,
                                    color = TextDark,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AccessTime,
                                    contentDescription = null,
                                    tint = AndeanGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${state.time} hrs • ${state.guests} ${if (state.guests == 1) "persona" else "personas"}",
                                    color = TextDark.copy(alpha = 0.8f),
                                    fontSize = 13.sp
                                )
                            }
                        }

                        Text(
                            text = "Cambiar",
                            color = AndeanTerracotta,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            modifier = Modifier
                                .clickable { onEvent(RinconUiEvent.UpdateReservationStep(1)) }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("btn_change_reservation_step_1")
                        )
                    }
                }

                Text(
                    text = "Tus datos",
                    color = TextDark,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Personal Inputs
                OutlinedTextField(
                    value = state.clientName,
                    onValueChange = { onEvent(RinconUiEvent.UpdateReservationName(it)) },
                    label = { Text("Nombre completo") },
                    placeholder = { Text("Ingresa tu nombre") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = AndeanGreen) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .testTag("input_client_name"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AndeanGreen,
                        focusedLabelColor = AndeanGreen,
                        unfocusedContainerColor = SoftBone,
                        focusedContainerColor = SoftBone,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        cursorColor = Color.Black,
                        unfocusedLabelColor = Color.Black.copy(alpha = 0.6f),
                        unfocusedBorderColor = Color.Black.copy(alpha = 0.4f)
                    )
                )

                OutlinedTextField(
                    value = state.clientPhone,
                    onValueChange = { onEvent(RinconUiEvent.UpdateReservationPhone(it)) },
                    label = { Text("Número de teléfono") },
                    placeholder = { Text("Ingresa tu celular") },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = AndeanGreen) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .testTag("input_client_phone"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AndeanGreen,
                        focusedLabelColor = AndeanGreen,
                        unfocusedContainerColor = SoftBone,
                        focusedContainerColor = SoftBone,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        cursorColor = Color.Black,
                        unfocusedLabelColor = Color.Black.copy(alpha = 0.6f),
                        unfocusedBorderColor = Color.Black.copy(alpha = 0.4f)
                    )
                )

                OutlinedTextField(
                    value = state.clientEmail,
                    onValueChange = { onEvent(RinconUiEvent.UpdateReservationEmail(it)) },
                    label = { Text("Correo electrónico (opcional)") },
                    placeholder = { Text("ejemplo@correo.com") },
                    leadingIcon = { Icon(Icons.Default.MailOutline, contentDescription = null, tint = AndeanGreen) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .testTag("input_client_email"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AndeanGreen,
                        focusedLabelColor = AndeanGreen,
                        unfocusedContainerColor = SoftBone,
                        focusedContainerColor = SoftBone,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        cursorColor = Color.Black,
                        unfocusedLabelColor = Color.Black.copy(alpha = 0.6f),
                        unfocusedBorderColor = Color.Black.copy(alpha = 0.4f)
                    )
                )

                Text(
                    text = "Solicitudes adicionales (opcional)",
                    color = TextDark,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                OutlinedTextField(
                    value = state.comments,
                    onValueChange = { onEvent(RinconUiEvent.UpdateReservationComments(it)) },
                    label = { Text("Especificaciones") },
                    placeholder = { Text("Ej: Prefiero mesa cerca de la ventana, silla para bebé, etc.") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .padding(bottom = 16.dp)
                        .testTag("input_client_comments"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AndeanGreen,
                        focusedLabelColor = AndeanGreen,
                        unfocusedContainerColor = SoftBone,
                        focusedContainerColor = SoftBone,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        cursorColor = Color.Black,
                        unfocusedLabelColor = Color.Black.copy(alpha = 0.6f),
                        unfocusedBorderColor = Color.Black.copy(alpha = 0.4f)
                    )
                )

                // Error messages display
                if (state.error != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Error",
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = state.error,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Confirm / Continuar Button
                Button(
                    onClick = { onEvent(RinconUiEvent.SubmitReservation) },
                    colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen, contentColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("submit_booking_button"),
                    enabled = state.clientName.isNotBlank() && state.clientPhone.isNotBlank()
                ) {
                    Text(
                        text = "Continuar",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }
}
