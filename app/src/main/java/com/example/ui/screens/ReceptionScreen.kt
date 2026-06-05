package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.theme.*
import com.example.viewmodel.RinconUiEvent

enum class ReceptionSubScreen {
    NONE,
    TABLE_DETAIL,
    NEW_RESERVATION,
    TAKE_ORDER,
    ORDER_CONFIRMATION,
    ORDER_TRACKING,
    TABLE_BILL
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceptionScreen(
    reservations: List<Reservation>,
    tables: List<RestaurantTable>,
    dineInOrders: List<DineInOrder>,
    dishes: List<Dish>,
    onApprove: (Int, String) -> Unit,
    onReject: (Int) -> Unit,
    onLogout: () -> Unit,
    onEvent: (RinconUiEvent) -> Unit,
    deliveryOrders: List<DeliveryOrder> = emptyList()
) {
    val context = LocalContext.current

    // Bottom Navigation tab: 0: Inicio, 1: Mesas, 2: Reservas, 3: Pedidos, 4: Más
    var currentTab by remember { mutableStateOf(0) }
    
    // Sub-Screen navigation state
    var activeSubScreen by remember { mutableStateOf(ReceptionSubScreen.NONE) }
    
    // Selected Table context
    var selectedTableId by remember { mutableStateOf<Int?>(null) }
    
    // Selected Order context
    var selectedDineInOrderId by remember { mutableStateOf<String?>(null) }

    // Table zone filter: "Todas", "Interior", "Terraza"
    var selectedZoneFilter by remember { mutableStateOf("Todas") }

    // Reservation filter: "Todas", "Confirmadas", "Pendientes", "Canceladas"
    var selectedReservationFilter by remember { mutableStateOf("Todas") }

    // Pedido filter: "Todos", "En preparación", "Listos"
    var selectedOrderFilter by remember { mutableStateOf("Todos") }

    // Order Cart state (for taking new orders)
    val orderCart = remember { mutableStateMapOf<Dish, Int>() }
    var orderComments by remember { mutableStateOf("") }
    var orderWaiter by remember { mutableStateOf("María López") }

    // New Reservation State
    var newResName by remember { mutableStateOf("") }
    var newResPhone by remember { mutableStateOf("") }
    var newResDate by remember { mutableStateOf("26 de mayo de 2026") }
    var newResTime by remember { mutableStateOf("2:00 PM") }
    var newResGuests by remember { mutableStateOf("2 personas") }
    var newResTableId by remember { mutableStateOf("Mesa 3") }
    var newResComments by remember { mutableStateOf("") }

    // Dialog for Approving and Allocating Table
    var selectedReservationIdForTable by remember { mutableStateOf<Int?>(null) }
    var tableNumberInput by remember { mutableStateOf("") }

    // Dialog trigger for adding items from Table detail
    val isTableOccupied = remember(selectedTableId, tables) {
        tables.find { it.id == selectedTableId }?.status == "Ocupada"
    }

    // Reservation assign dialog
    if (selectedReservationIdForTable != null) {
        val resId = selectedReservationIdForTable!!
        AlertDialog(
            onDismissRequest = { selectedReservationIdForTable = null },
            confirmButton = {
                Button(
                    onClick = {
                        onApprove(resId, tableNumberInput)
                        // Trigger dynamic table link if matched
                        val matchedTable = tables.find { it.number.equals(tableNumberInput, ignoreCase = true) }
                        if (matchedTable != null) {
                            onEvent(RinconUiEvent.UpdateTableStatus(
                                id = matchedTable.id,
                                status = "Reservada",
                                clientName = reservations.find { it.id == resId }?.clientName ?: "Reservado"
                            ))
                        }
                        selectedReservationIdForTable = null
                        tableNumberInput = ""
                        Toast.makeText(context, "Reserva aprobada y asignada", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen)
                ) {
                    Text("Asignar y Confirmar")
                }
            },
            dismissButton = {
                TextButton(onClick = { 
                    selectedReservationIdForTable = null
                    tableNumberInput = ""
                }) {
                    Text("Cancelar", color = TextDark)
                }
            },
            title = { Text("Asignar Mesa", fontWeight = FontWeight.Bold, color = TextDark) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Ingrese el identificador o número de mesa para esta reserva.", fontSize = 13.sp, color = TextDark)
                    OutlinedTextField(
                        value = tableNumberInput,
                        onValueChange = { tableNumberInput = it },
                        label = { Text("N° de Mesa (Ej: Mesa 4)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AndeanGreen,
                            focusedLabelColor = AndeanGreen,
                            unfocusedLabelColor = Color.Black.copy(alpha = 0.6f),
                            unfocusedBorderColor = Color.Black.copy(alpha = 0.4f),
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            cursorColor = Color.Black,
                            focusedContainerColor = SoftBone,
                            unfocusedContainerColor = SoftBone
                        )
                    )
                }
            },
            containerColor = SoftBone,
            shape = RoundedCornerShape(20.dp)
        )
    }

    // SCROLL CONTAINER SHELL
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(AndeanGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.Restaurant, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("ATENCIÓN / RECEPCIÓN", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                            Text("Rincón Andino • Cocina que abraza", fontSize = 11.sp, color = AndeanGold)
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onLogout, modifier = Modifier.testTag("reception_logout_button")) {
                        Icon(imageVector = Icons.Default.ExitToApp, contentDescription = "Cerrar Sesión", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkWood)
            )
        },
        bottomBar = {
            if (activeSubScreen == ReceptionSubScreen.NONE) {
                NavigationBar(
                    containerColor = WarmSand,
                    tonalElevation = 8.dp,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    NavigationBarItem(
                        selected = currentTab == 0,
                        onClick = { currentTab = 0 },
                        icon = { Icon(imageVector = Icons.Default.Home, contentDescription = "Inicio") },
                        label = { Text("Inicio", fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AndeanGreen,
                            selectedTextColor = AndeanGreen,
                            indicatorColor = AndeanGreen.copy(alpha = 0.15f),
                            unselectedIconColor = TextDark.copy(alpha = 0.5f),
                            unselectedTextColor = TextDark.copy(alpha = 0.5f)
                        )
                    )

                    NavigationBarItem(
                        selected = currentTab == 1,
                        onClick = { currentTab = 1 },
                        icon = { Icon(imageVector = Icons.Default.GridView, contentDescription = "Mesas") }, //GridView
                        label = { Text("Mesas", fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AndeanGreen,
                            selectedTextColor = AndeanGreen,
                            indicatorColor = AndeanGreen.copy(alpha = 0.15f),
                            unselectedIconColor = TextDark.copy(alpha = 0.5f),
                            unselectedTextColor = TextDark.copy(alpha = 0.5f)
                        )
                    )

                    // Floating action center button
                    NavigationBarItem(
                        selected = false,
                        onClick = { 
                            orderCart.clear()
                            orderComments = ""
                            activeSubScreen = ReceptionSubScreen.NEW_RESERVATION
                        },
                        icon = {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(AndeanGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = Icons.Default.Add, contentDescription = "Agregar", tint = Color.White, modifier = Modifier.size(24.dp))
                            }
                        },
                        label = { Text("Nuevo", fontSize = 10.sp, color = AndeanGreen, fontWeight = FontWeight.Bold) }
                    )

                    NavigationBarItem(
                        selected = currentTab == 3,
                        onClick = { currentTab = 3 },
                        icon = { Icon(imageVector = Icons.Default.RestaurantMenu, contentDescription = "Pedidos") },
                        label = { Text("Pedidos", fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AndeanGreen,
                            selectedTextColor = AndeanGreen,
                            indicatorColor = AndeanGreen.copy(alpha = 0.15f),
                            unselectedIconColor = TextDark.copy(alpha = 0.5f),
                            unselectedTextColor = TextDark.copy(alpha = 0.5f)
                        )
                    )

                    NavigationBarItem(
                        selected = currentTab == 4,
                        onClick = { currentTab = 4 },
                        icon = { Icon(imageVector = Icons.Default.MoreHoriz, contentDescription = "Más") },
                        label = { Text("Más", fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AndeanGreen,
                            selectedTextColor = AndeanGreen,
                            indicatorColor = AndeanGreen.copy(alpha = 0.15f),
                            unselectedIconColor = TextDark.copy(alpha = 0.5f),
                            unselectedTextColor = TextDark.copy(alpha = 0.5f)
                        )
                    )
                }
            }
        },
        containerColor = ParchmentBg
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // SUBSCREEN DISPATCHER
            AnimatedContent(
                targetState = activeSubScreen,
                transitionSpec = {
                    slideInHorizontally() togetherWith slideOutHorizontally()
                },
                label = "subscreen_flow"
            ) { subScreen ->
                when (subScreen) {
                    ReceptionSubScreen.TABLE_DETAIL -> {
                        TableDetailView(
                            tableId = selectedTableId ?: 1,
                            tables = tables,
                            dineInOrders = dineInOrders,
                            onClose = { activeSubScreen = ReceptionSubScreen.NONE },
                            onOrderAdd = { tblId ->
                                selectedTableId = tblId
                                val table = tables.find { it.id == tblId }
                                orderCart.clear()
                                orderComments = ""
                                // If already occupied, load existing items first to add on top
                                if (table?.status == "Ocupada") {
                                    val order = dineInOrders.find { it.id == table.activeOrderId }
                                    order?.items?.forEach { (d, q) -> orderCart[d] = q }
                                    orderComments = order?.comments ?: ""
                                }
                                activeSubScreen = ReceptionSubScreen.TAKE_ORDER
                            },
                            onBillRequest = { tblId ->
                                selectedTableId = tblId
                                activeSubScreen = ReceptionSubScreen.TABLE_BILL
                            },
                            onEvent = onEvent
                        )
                    }
                    ReceptionSubScreen.NEW_RESERVATION -> {
                        NewReservationFormView(
                            name = newResName,
                            phone = newResPhone,
                            date = newResDate,
                            time = newResTime,
                            guests = newResGuests,
                            tableId = newResTableId,
                            comments = newResComments,
                            onNameChange = { newResName = it },
                            onPhoneChange = { newResPhone = it },
                            onDateChange = { newResDate = it },
                            onTimeChange = { newResTime = it },
                            onGuestsChange = { newResGuests = it },
                            onTableChange = { newResTableId = it },
                            onCommentsChange = { newResComments = it },
                            onBack = { activeSubScreen = ReceptionSubScreen.NONE },
                            onSave = {
                                if (newResName.isBlank()) {
                                    Toast.makeText(context, "Ingrese el nombre del cliente", Toast.LENGTH_SHORT).show()
                                } else {
                                    onEvent(RinconUiEvent.SubmitReservation)
                                    // Manually insert mock reservation to live state via Repository triggering
                                    val countGuests = newResGuests.filter { it.isDigit() }.toIntOrNull() ?: 2
                                    val res = Reservation(
                                        id = 0,
                                        clientName = newResName,
                                        clientPhone = newResPhone,
                                        date = newResDate,
                                        time = newResTime,
                                        guests = countGuests,
                                        comments = newResComments,
                                        status = "Pendiente"
                                    )
                                    RinconRepository.addReservation(res)
                                    Toast.makeText(context, "Reserva creada con éxito", Toast.LENGTH_SHORT).show()
                                    // Reset fields
                                    newResName = ""
                                    newResPhone = ""
                                    newResComments = ""
                                    currentTab = 2 // Go to Reservas
                                    activeSubScreen = ReceptionSubScreen.NONE
                                }
                            }
                        )
                    }
                    ReceptionSubScreen.TAKE_ORDER -> {
                        TakeOrderView(
                            tableId = selectedTableId ?: 1,
                            tables = tables,
                            dishes = dishes,
                            cart = orderCart,
                            onBack = { activeSubScreen = ReceptionSubScreen.TABLE_DETAIL },
                            onProceed = {
                                if (orderCart.isEmpty()) {
                                    Toast.makeText(context, "El pedido está vacío", Toast.LENGTH_SHORT).show()
                                } else {
                                    activeSubScreen = ReceptionSubScreen.ORDER_CONFIRMATION
                                }
                            }
                        )
                    }
                    ReceptionSubScreen.ORDER_CONFIRMATION -> {
                        OrderConfirmationView(
                            tableId = selectedTableId ?: 1,
                            tables = tables,
                            cart = orderCart,
                            comments = orderComments,
                            waiter = orderWaiter,
                            onCommentsChange = { orderComments = it },
                            onWaiterChange = { orderWaiter = it },
                            onBack = { activeSubScreen = ReceptionSubScreen.TAKE_ORDER },
                            onSendToKitchen = {
                                val table = tables.find { it.id == (selectedTableId ?: 1) }
                                val orderId = if (table?.activeOrderId?.isNotBlank() == true) table.activeOrderId else "P-0" + (1020 + (10..99).random())
                                
                                val dineInOrder = DineInOrder(
                                    id = orderId,
                                    tableNumber = table?.number ?: "Mesa General",
                                    items = orderCart.toMap(),
                                    status = "En preparación",
                                    minutesElapsed = 5,
                                    waiter = orderWaiter,
                                    comments = orderComments
                                )
                                onEvent(RinconUiEvent.AddDineInOrder(dineInOrder))
                                Toast.makeText(context, "Pedido enviado a la cocina", Toast.LENGTH_SHORT).show()
                                activeSubScreen = ReceptionSubScreen.NONE
                                currentTab = 1 // Go back to table map
                            }
                        )
                    }
                    ReceptionSubScreen.ORDER_TRACKING -> {
                        OrderTrackingView(
                            orderId = selectedDineInOrderId ?: "P-0025",
                            dineInOrders = dineInOrders,
                            onBack = { activeSubScreen = ReceptionSubScreen.NONE },
                            onUpdateStatus = { ordId, nextStatus ->
                                onEvent(RinconUiEvent.UpdateDineInOrderStatus(ordId, nextStatus))
                                Toast.makeText(context, "Estado actualizado a: $nextStatus", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                    ReceptionSubScreen.TABLE_BILL -> {
                        TableBillView(
                            tableId = selectedTableId ?: 1,
                            tables = tables,
                            dineInOrders = dineInOrders,
                            onBack = { activeSubScreen = ReceptionSubScreen.TABLE_DETAIL },
                            onPaidSuccess = {
                                val tbl = tables.find { it.id == selectedTableId }
                                if (tbl != null) {
                                    onEvent(RinconUiEvent.FreeTable(tbl.number))
                                }
                                Toast.makeText(context, "¡Boleta pagada! Mesa liberada", Toast.LENGTH_LONG).show()
                                activeSubScreen = ReceptionSubScreen.NONE
                                currentTab = 1 // Go to map
                            }
                        )
                    }
                    ReceptionSubScreen.NONE -> {
                        // TAB SELECTOR
                        when (currentTab) {
                            0 -> DashboardTab(
                                reservations = reservations,
                                tables = tables,
                                dineInOrders = dineInOrders,
                                onReservationsViewAll = { currentTab = 2 },
                                onOrdersViewAll = { currentTab = 3 },
                                onReservationClick = { id ->
                                    selectedReservationIdForTable = id
                                },
                                onOrderClick = { ordId ->
                                    selectedDineInOrderId = ordId
                                    activeSubScreen = ReceptionSubScreen.ORDER_TRACKING
                                }
                            )
                            1 -> TableMapTab(
                                tables = tables,
                                activeFilter = selectedZoneFilter,
                                onFilterChange = { selectedZoneFilter = it },
                                onTableClick = { tblId ->
                                    selectedTableId = tblId
                                    activeSubScreen = ReceptionSubScreen.TABLE_DETAIL
                                },
                                onQuickOrder = {
                                    selectedTableId = tables.firstOrNull { it.status == "Libre" }?.id ?: 1
                                    orderCart.clear()
                                    orderComments = ""
                                    activeSubScreen = ReceptionSubScreen.TAKE_ORDER
                                }
                            )
                            2 -> ReservationsTab(
                                reservations = reservations,
                                activeFilter = selectedReservationFilter,
                                onFilterChange = { selectedReservationFilter = it },
                                onApproveReservation = { id ->
                                    selectedReservationIdForTable = id
                                },
                                onRejectReservation = onReject,
                                onAddReservation = {
                                    activeSubScreen = ReceptionSubScreen.NEW_RESERVATION
                                }
                            )
                            3 -> ActiveOrdersTab(
                                dineInOrders = dineInOrders,
                                deliveryOrders = deliveryOrders,
                                activeFilter = selectedOrderFilter,
                                onFilterChange = { selectedOrderFilter = it },
                                onOrderClick = { id ->
                                    selectedDineInOrderId = id
                                    activeSubScreen = ReceptionSubScreen.ORDER_TRACKING
                                },
                                onEvent = onEvent
                            )
                            4 -> MoreOptionsTab(
                                onLogout = onLogout,
                                tables = tables,
                                dineInOrders = dineInOrders,
                                context = context
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// TAB 0: DASHBOARD VIEW
// ==========================================
@Composable
fun DashboardTab(
    reservations: List<Reservation>,
    tables: List<RestaurantTable>,
    dineInOrders: List<DineInOrder>,
    onReservationsViewAll: () -> Unit,
    onOrdersViewAll: () -> Unit,
    onReservationClick: (Int) -> Unit,
    onOrderClick: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome and Header
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = AndeanGreen),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "¡Hola, María! ✨", 
                        fontSize = 24.sp, 
                        fontWeight = FontWeight.Bold, 
                        color = Color.White
                    )
                    Text(
                        text = "Hoy, 26 de mayo de 2026 • Turno Almuerzo", 
                        fontSize = 13.sp, 
                        color = AndeanGold,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Summary Statistics Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val occupiedCount = tables.count { it.status == "Ocupada" }
                val bookingsCount = reservations.count { it.status == "Confirmada" || it.status == "Pendiente" }
                val activeOrdCount = dineInOrders.count { it.status != "Cobrado" }

                StatCard(
                    modifier = Modifier.weight(1f),
                    number = "$occupiedCount",
                    label = "Mesas ocupadas",
                    color = AndeanTerracotta
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    number = "$bookingsCount",
                    label = "Reservas hoy",
                    color = AndeanGold
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    number = "$activeOrdCount",
                    label = "Pedidos activos",
                    color = AndeanGreen
                )
            }
        }

        // Upcoming Reservations Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Próximas reservas", 
                    fontSize = 18.sp, 
                    fontWeight = FontWeight.Bold, 
                    color = TextDark
                )
                TextButton(onClick = onReservationsViewAll) {
                    Text("Ver todas", color = AndeanGreen, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Upcoming bookings list items (up to 3)
        val upcomingBookings = reservations.filter { it.status == "Pendiente" }.take(3)
        if (upcomingBookings.isEmpty()) {
            item {
                EmptyStateCard(
                    message = "No tienes solicitudes pendientes de reservas",
                    icon = Icons.Default.CheckCircle
                )
            }
        } else {
            items(upcomingBookings) { booking ->
                ReservationCardItem(
                    booking = booking,
                    onClick = { onReservationClick(booking.id) }
                )
            }
        }

        // Active kitchen/restaurant orders Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pedidos activos", 
                    fontSize = 18.sp, 
                    fontWeight = FontWeight.Bold, 
                    color = TextDark
                )
                TextButton(onClick = onOrdersViewAll) {
                    Text("Ver todos", color = AndeanGreen, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Active orders items (filter out those that are paid / cobrado)
        val activeKitchenOrders = dineInOrders.filter { it.status != "Cobrado" }.take(3)
        if (activeKitchenOrders.isEmpty()) {
            item {
                EmptyStateCard(
                    message = "No hay pedidos activos cocinándose o listos",
                    icon = Icons.Default.RestaurantMenu
                )
            }
        } else {
            items(activeKitchenOrders) { order ->
                DashboardOrderCardItem(
                    order = order,
                    onClick = { onOrderClick(order.id) }
                )
            }
        }
    }
}

@Composable
fun StatCard(
    modifier: Modifier,
    number: String,
    label: String,
    color: Color
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = SoftBone),
        border = BorderStroke(1.dp, GrayBorder),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = number, 
                fontSize = 28.sp, 
                fontWeight = FontWeight.Bold, 
                color = color
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label, 
                fontSize = 11.sp, 
                color = TextDark.copy(alpha = 0.6f),
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun EmptyStateCard(message: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SoftBone.copy(alpha = 0.6f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, sizeModifier = Modifier.size(36.dp), tint = GrayBorder)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message, 
                color = TextDark.copy(alpha = 0.5f), 
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

// Helper to provide size parameter fallback
@Composable
fun Icon(
    imageVector: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String?,
    sizeModifier: Modifier,
    tint: Color
) {
    Icon(
        imageVector = imageVector, 
        contentDescription = contentDescription, 
        modifier = sizeModifier, 
        tint = tint
    )
}

@Composable
fun ReservationCardItem(
    booking: Reservation,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = SoftBone),
        border = BorderStroke(1.dp, GrayBorder),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = booking.clientName, 
                        fontSize = 15.sp, 
                        fontWeight = FontWeight.Bold, 
                        color = TextDark
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(AndeanGold.copy(alpha = 0.15f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("Pendiente", color = AndeanGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${booking.time} PM • ${booking.guests} personas • ${booking.clientPhone}", 
                    fontSize = 12.sp, 
                    color = TextDark.copy(alpha = 0.6f)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                val callContext = androidx.compose.ui.platform.LocalContext.current
                IconButton(
                    onClick = {
                        try {
                            val intent = android.content.Intent(android.content.Intent.ACTION_DIAL).apply {
                                data = android.net.Uri.parse("tel:${booking.clientPhone}")
                            }
                            callContext.startActivity(intent)
                        } catch (e: Exception) {}
                    },
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(AndeanGreen.copy(alpha = 0.12f))
                ) {
                    Icon(imageVector = Icons.Default.Phone, contentDescription = "Llamar", sizeModifier = Modifier.size(16.dp), tint = AndeanGreen)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(AndeanGreen.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null, sizeModifier = Modifier.size(16.dp), tint = AndeanGreen)
                }
            }
        }
    }
}

@Composable
fun DashboardOrderCardItem(
    order: DineInOrder,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = SoftBone),
        border = BorderStroke(1.dp, GrayBorder),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = order.tableNumber, 
                        fontSize = 15.sp, 
                        fontWeight = FontWeight.Bold, 
                        color = TextDark
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = order.id, 
                        fontSize = 12.sp, 
                        fontWeight = FontWeight.Bold, 
                        color = TextDark.copy(alpha = 0.5f)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                val itemListText = order.items.entries.joinToString(", ") { "${it.value}x ${it.key.name}" }
                Text(
                    text = itemListText, 
                    fontSize = 12.sp, 
                    color = TextDark.copy(alpha = 0.6f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        if (order.status == "Listo") AndeanGreen.copy(alpha = 0.15f) 
                        else AndeanGold.copy(alpha = 0.15f)
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = order.status, 
                    color = if (order.status == "Listo") AndeanGreen else AndeanGold, 
                    fontSize = 11.sp, 
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}


// ==========================================
// TAB 1: TABLE MAP (MAPA DE MESAS)
// ==========================================
@Composable
fun TableMapTab(
    tables: List<RestaurantTable>,
    activeFilter: String,
    onFilterChange: (String) -> Unit,
    onTableClick: (Int) -> Unit,
    onQuickOrder: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Horizontal filters (Todas, Interior, Terraza)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Todas", "Interior", "Terraza").forEach { zone ->
                val isSelected = activeFilter == zone
                OutlinedButton(
                    onClick = { onFilterChange(zone) },
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isSelected) AndeanGreen else Color.Transparent,
                        contentColor = if (isSelected) Color.White else TextDark
                    ),
                    border = BorderStroke(1.dp, if (isSelected) AndeanGreen else GrayBorder),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(zone, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Ledger of statuses
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusIndicatorDot(color = AndeanGreen, text = "Libre")
            StatusIndicatorDot(color = AndeanTerracotta, text = "Ocupada")
            StatusIndicatorDot(color = AndeanGold, text = "Reservada")
            StatusIndicatorDot(color = GrayBorder, text = "Limpieza")
        }

        // Filtered tables grid
        val filteredTables = if (activeFilter == "Todas") tables else tables.filter { it.zone == activeFilter }
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(filteredTables) { table ->
                TableGridItem(table = table, onClick = { onTableClick(table.id) })
            }
        }

        // Quick add order button
        Button(
            onClick = onQuickOrder,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Agregar pedido rápido", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}

@Composable
fun StatusIndicatorDot(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = text, color = TextDark.copy(alpha = 0.7f), fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun TableGridItem(
    table: RestaurantTable,
    onClick: () -> Unit
) {
    val (bgColor, textColor, borderStroke) = when (table.status) {
        "Libre" -> Triple(AndeanGreen, Color.White, BorderStroke(1.dp, AndeanGreen))
        "Ocupada" -> Triple(AndeanTerracotta, Color.White, BorderStroke(1.dp, AndeanTerracotta))
        "Reservada" -> Triple(AndeanGold, TextDark, BorderStroke(1.dp, AndeanGold))
        else -> Triple(Color.White, TextDark.copy(alpha = 0.4f), BorderStroke(1.dp, GrayBorder)) // "Limpieza"
    }

    Card(
        modifier = Modifier
            .aspectRatio(1f)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (table.status == "Limpieza") SoftBone else bgColor
        ),
        border = borderStroke,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Capacity / Status dot
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.People, 
                        contentDescription = null, 
                        sizeModifier = Modifier.size(12.dp), 
                        tint = if (table.status == "Limpieza") TextDark.copy(alpha = 0.4f) else textColor
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        "${table.capacity}", 
                        color = if (table.status == "Limpieza") TextDark.copy(alpha = 0.4f) else textColor, 
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                if (table.status == "Ocupada") {
                    Icon(imageVector = Icons.Default.AccessTime, contentDescription = null, sizeModifier = Modifier.size(12.dp), tint = Color.White)
                }
            }

            // Table Number
            Text(
                text = table.number.substringAfter("Mesa "),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = if (table.status == "Limpieza") TextDark.copy(alpha = 0.5f) else textColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f).wrapContentHeight(Alignment.CenterVertically)
            )

            // Table status text / time elapsed
            Text(
                text = when (table.status) {
                    "Ocupada" -> "${table.minutesElapsed} min"
                    "Reservada" -> "Res. 13:30" // Mock hour
                    "Limpieza" -> "Aseo"
                    else -> "Libre"
                },
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (table.status == "Limpieza") TextDark.copy(alpha = 0.4f) else textColor.copy(alpha = 0.82f)
            )
        }
    }
}


// ==========================================
// TAB 2: RESERVATIONS TAB (RESERVAS LIST)
// ==========================================
@Composable
fun ReservationsTab(
    reservations: List<Reservation>,
    activeFilter: String,
    onFilterChange: (String) -> Unit,
    onApproveReservation: (Int) -> Unit,
    onRejectReservation: (Int) -> Unit,
    onAddReservation: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Calendar row
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SoftBone),
            border = BorderStroke(1.dp, GrayBorder),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Event, contentDescription = null, sizeModifier = Modifier.size(20.dp), tint = AndeanGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Hoy, 26 de mayo de 2026", fontWeight = FontWeight.Bold, color = TextDark, fontSize = 15.sp)
                }
                Icon(imageVector = Icons.Default.DateRange, contentDescription = "Cambiar fecha", sizeModifier = Modifier.size(20.dp), tint = AndeanGreen)
            }
        }

        // Filters list
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf("Todas", "Confirmadas", "Pendientes", "Canceladas").forEach { status ->
                val isSelected = activeFilter == status
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onFilterChange(status) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) AndeanGreen else SoftBone
                    ),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (isSelected) AndeanGreen else GrayBorder)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = status, 
                            fontSize = 10.sp, 
                            fontWeight = FontWeight.Bold, 
                            color = if (isSelected) Color.White else TextDark
                        )
                    }
                }
            }
        }

        // Reservation Items
        val filteredReservations = when (activeFilter) {
            "Todas" -> reservations
            else -> reservations.filter { it.status.equals(activeFilter.dropLast(1), ignoreCase = true) } // "Confirmadas" -> "Confirmada"
        }

        if (filteredReservations.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text("No hay reservas en este grupo.", color = TextDark.copy(alpha = 0.5f))
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredReservations.reversed()) { res ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = SoftBone),
                        border = BorderStroke(1.dp, GrayBorder),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(res.clientName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            when (res.status) {
                                                "Confirmada" -> AndeanGreen.copy(alpha = 0.15f)
                                                "Cancelada" -> MaterialTheme.colorScheme.errorContainer
                                                else -> AndeanGold.copy(alpha = 0.15f)
                                            }
                                        )
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        res.status, 
                                        color = when(res.status) {
                                            "Confirmada" -> AndeanGreen
                                            "Cancelada" -> AndeanTerracotta
                                            else -> AndeanGold
                                        }, 
                                        fontSize = 11.sp, 
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.AccessTime, contentDescription = null, sizeModifier = Modifier.size(14.dp), tint = AndeanGreen)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(res.time, fontSize = 12.sp, color = TextDark)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.People, contentDescription = null, sizeModifier = Modifier.size(14.dp), tint = AndeanGreen)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("${res.guests} personas", fontSize = 12.sp, color = TextDark)
                                }
                                if (res.tableNumber.isNotBlank()) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(imageVector = Icons.Default.Restaurant, contentDescription = null, sizeModifier = Modifier.size(14.dp), tint = AndeanGreen)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(res.tableNumber, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AndeanGreen)
                                    }
                                }
                            }

                            if (res.clientPhone.isNotBlank() || res.comments.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                if (res.clientPhone.isNotBlank()) {
                                    val callContext = androidx.compose.ui.platform.LocalContext.current
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.clickable {
                                            try {
                                                val intent = android.content.Intent(android.content.Intent.ACTION_DIAL).apply {
                                                    data = android.net.Uri.parse("tel:${res.clientPhone}")
                                                }
                                                callContext.startActivity(intent)
                                            } catch (e: Exception) {}
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Phone,
                                            contentDescription = "Llamar",
                                            sizeModifier = Modifier.size(14.dp),
                                            tint = AndeanGreen
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Teléfono: ${res.clientPhone} 📞",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AndeanGreen
                                        )
                                    }
                                }
                                if (res.comments.isNotBlank()) {
                                    Text("Notas: \"${res.comments}\"", fontStyle = FontStyle.Italic, fontSize = 11.sp, color = TextDark.copy(alpha = 0.5f))
                                }
                            }

                            // If Pending, show Action Buttons
                            if (res.status == "Pendiente") {
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = { onApproveReservation(res.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f).height(36.dp),
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Check, contentDescription = null, sizeModifier = Modifier.size(14.dp), tint = Color.White)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Confirmar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }

                                    OutlinedButton(
                                        onClick = { onRejectReservation(res.id) },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AndeanTerracotta),
                                        border = BorderStroke(1.dp, GrayBorder),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f).height(36.dp),
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Close, contentDescription = null, sizeModifier = Modifier.size(14.dp), tint = AndeanTerracotta)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Rechazar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Add booking bottom trigger
        Button(
            onClick = onAddReservation,
            colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Nueva reserva", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}


// ==========================================
// TAB 3: PEDIDOS ACTIVOS (DINE-IN ACTIVE ORDERS)
// ==========================================
@Composable
fun ActiveOrdersTab(
    dineInOrders: List<DineInOrder>,
    deliveryOrders: List<DeliveryOrder> = emptyList(),
    activeFilter: String,
    onFilterChange: (String) -> Unit,
    onOrderClick: (String) -> Unit,
    onEvent: (RinconUiEvent) -> Unit
) {
    var selectedType by remember { mutableStateOf("Salón") }
    var deliveryFilter by remember { mutableStateOf("Todos") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Type Switcher: Salón vs Delivery
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(WarmSand, shape = RoundedCornerShape(12.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf("Salón", "Delivery").forEach { type ->
                val isSelected = selectedType == type
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (isSelected) (if (type == "Salón") AndeanGreen else AndeanTerracotta) else Color.Transparent,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { selectedType = type }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (type == "Salón") Icons.Default.Restaurant else Icons.Default.LocalShipping,
                            contentDescription = null,
                            tint = if (isSelected) Color.White else TextDark.copy(alpha = 0.6f),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = type,
                            color = if (isSelected) Color.White else TextDark,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (selectedType == "Salón") {
            // Salon mode
            // Tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Todos", "En preparación", "Listos").forEach { filter ->
                    val isSelected = activeFilter == filter
                    OutlinedButton(
                        onClick = { onFilterChange(filter) },
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isSelected) AndeanGreen else Color.Transparent,
                            contentColor = if (isSelected) Color.White else TextDark
                        ),
                        border = BorderStroke(1.dp, if (isSelected) AndeanGreen else GrayBorder),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(filter, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Filter orders
            val activeOrdersList = when (activeFilter) {
                "En preparación" -> dineInOrders.filter { it.status == "En preparación" }
                "Listos" -> dineInOrders.filter { it.status == "Listo" }
                else -> dineInOrders.filter { it.status != "Cobrado" }
            }

            if (activeOrdersList.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No hay pedidos activos cocinándose en este momento.", color = TextDark.copy(alpha = 0.5f))
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(activeOrdersList) { order ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOrderClick(order.id) },
                            colors = CardDefaults.cardColors(containerColor = SoftBone),
                            border = BorderStroke(1.dp, GrayBorder),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(order.tableNumber, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(order.id, fontWeight = FontWeight.Medium, fontSize = 12.sp, color = TextDark.copy(alpha = 0.5f))
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    val textList = order.items.entries.joinToString(", ") { "${it.value}x ${it.key.name}" }
                                    Text(
                                        text = textList, 
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontSize = 12.sp, 
                                        color = TextDark.copy(alpha = 0.6f)
                                    )
                                    if (order.comments.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Nota: \"${order.comments}\"", fontStyle = FontStyle.Italic, fontSize = 11.sp, color = AndeanGreen)
                                    }
                                }
                                
                                Column(horizontalAlignment = Alignment.End) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                if (order.status == "Listo") AndeanGreen.copy(alpha = 0.15f) 
                                                else AndeanGold.copy(alpha = 0.15f)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            order.status, 
                                            color = if (order.status == "Listo") AndeanGreen else AndeanGold, 
                                            fontSize = 11.sp, 
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(imageVector = Icons.Default.AccessTime, contentDescription = null, sizeModifier = Modifier.size(13.dp), tint = TextDark.copy(alpha = 0.6f))
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text("${order.minutesElapsed} min", fontSize = 11.sp, color = TextDark.copy(alpha = 0.6f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Delivery mode
            // Filter Pills for Delivery
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("Todos", "Preparando", "En Camino", "Entregado").forEach { filter ->
                    val isSelected = deliveryFilter == filter
                    OutlinedButton(
                        onClick = { deliveryFilter = filter },
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isSelected) AndeanTerracotta else Color.Transparent,
                            contentColor = if (isSelected) Color.White else TextDark
                        ),
                        border = BorderStroke(1.dp, if (isSelected) AndeanTerracotta else GrayBorder),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1.5f),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        Text(filter, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Filter lists
            val filteredDeliveryList = when (deliveryFilter) {
                "Preparando" -> deliveryOrders.filter { it.status == "Preparando" }
                "En Camino" -> deliveryOrders.filter { it.status == "En Camino" }
                "Entregado" -> deliveryOrders.filter { it.status == "Entregado" }
                else -> deliveryOrders
            }

            if (filteredDeliveryList.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No hay pedidos de delivery en este estado.", color = TextDark.copy(alpha = 0.5f))
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(filteredDeliveryList) { order ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = SoftBone),
                            border = BorderStroke(1.dp, GrayBorder),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                // Header
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "#ARA-${order.id}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp,
                                        color = AndeanGreen
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                when (order.status) {
                                                    "Preparando" -> AndeanGold.copy(alpha = 0.15f)
                                                    "En Camino" -> AndeanTerracotta.copy(alpha = 0.15f)
                                                    else -> AndeanGreen.copy(alpha = 0.15f)
                                                }
                                            )
                                            .padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = order.status.uppercase(),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = when (order.status) {
                                                "Preparando" -> AndeanGold
                                                "En Camino" -> AndeanTerracotta
                                                else -> AndeanGreen
                                            }
                                        )
                                    }
                                }

                                // Information details
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = order.clientName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = TextDark
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Dir: ${order.address}",
                                        fontSize = 13.sp,
                                        color = TextDark.copy(alpha = 0.7f)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Items: ${order.items}",
                                        fontSize = 12.sp,
                                        color = TextDark.copy(alpha = 0.6f)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Total: S/ ${String.format("%.2f", order.total)}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = TextDark
                                        )
                                        Text(
                                            text = "Hora: ${order.orderTime}",
                                            fontSize = 12.sp,
                                            color = TextDark.copy(alpha = 0.5f)
                                        )
                                    }
                                }

                                // Divider
                                Divider(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    color = GrayBorder.copy(alpha = 0.5f),
                                    thickness = 0.5.dp
                                )

                                // Step status setter (Advance State)
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = "AVANZAR ESTADO:",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp,
                                        color = TextDark.copy(alpha = 0.4f)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        listOf("Preparando", "En Camino", "Entregado").forEach { step ->
                                            val isCurrent = order.status.equals(step, ignoreCase = true)
                                            Button(
                                                onClick = {
                                                    onEvent(RinconUiEvent.UpdateOrderDeliveryStatus(order.id, step))
                                                },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (isCurrent) AndeanTerracotta else SoftBone,
                                                    contentColor = if (isCurrent) Color.White else TextDark.copy(alpha = 0.7f)
                                                ),
                                                shape = RoundedCornerShape(18.dp),
                                                border = if (isCurrent) null else BorderStroke(1.dp, GrayBorder),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(36.dp)
                                            ) {
                                                Text(
                                                    text = step,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// TAB 4: MORE OPTIONS / MENÚ COMPLEMENTARIO
// ==========================================
@Composable
fun MoreOptionsTab(
    onLogout: () -> Unit,
    tables: List<RestaurantTable>,
    dineInOrders: List<DineInOrder>,
    context: android.content.Context
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Rich info card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SoftBone),
                border = BorderStroke(1.dp, GrayBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(AndeanGreen.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.Store, contentDescription = null, sizeModifier = Modifier.size(28.dp), tint = AndeanGreen)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Todo lo que necesitas", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark)
                        Text("Atiende de forma fluida a tus comensales andinos desde tu celular.", fontSize = 12.sp, color = TextDark.copy(alpha = 0.6f))
                    }
                }
            }
        }

        // Navigation elements
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SoftBone),
                border = BorderStroke(1.dp, GrayBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column {
                    MoreOptionRow(
                        icon = Icons.Default.History, 
                        title = "Historial de Ventas", 
                        onClick = {
                            val paidCount = dineInOrders.count { it.status == "Cobrado" }
                            Toast.makeText(context, "$paidCount pedidos cobrados hoy", Toast.LENGTH_SHORT).show()
                        }
                    )
                    Divider(color = GrayBorder.copy(alpha = 0.5f), thickness = 0.5.dp)
                    MoreOptionRow(
                        icon = Icons.Default.Notes, 
                        title = "Órdenes / Notas de Cocina", 
                        onClick = {
                            Toast.makeText(context, "Ninguna nota crítica registrada", Toast.LENGTH_SHORT).show()
                        }
                    )
                    Divider(color = GrayBorder.copy(alpha = 0.5f), thickness = 0.5.dp)
                    MoreOptionRow(
                        icon = Icons.Default.Assessment, 
                        title = "Reportes del Día", 
                        onClick = {
                            val salesCount = dineInOrders.filter { it.status == "Cobrado" }.sumOf { order ->
                                order.items.entries.sumOf { (dish, qty) -> dish.price * qty }
                            }
                            Toast.makeText(context, "Ventas de hoy acumuladas: S/ $salesCount", Toast.LENGTH_LONG).show()
                        }
                    )
                    Divider(color = GrayBorder.copy(alpha = 0.5f), thickness = 0.5.dp)
                    MoreOptionRow(
                        icon = Icons.Default.Settings, 
                        title = "Configuración de Impresora", 
                        onClick = {
                            Toast.makeText(context, "Impresora térmica conectada por Bluetooth", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }

        // Red logout button
        item {
            Button(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC84B31)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(imageVector = Icons.Default.ExitToApp, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Cerrar Sesión", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun MoreOptionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(imageVector = icon, contentDescription = null, sizeModifier = Modifier.size(20.dp), tint = AndeanGreen)
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
        }
        Icon(imageVector = Icons.Default.ArrowForward, contentDescription = null, sizeModifier = Modifier.size(16.dp), tint = GrayBorder)
    }
}


// ==========================================
// SUB-SCREEN 1: DETALLE DE MESA (DETAILED MESA)
// ==========================================
@Composable
fun TableDetailView(
    tableId: Int,
    tables: List<RestaurantTable>,
    dineInOrders: List<DineInOrder>,
    onClose: () -> Unit,
    onOrderAdd: (Int) -> Unit,
    onBillRequest: (Int) -> Unit,
    onEvent: (RinconUiEvent) -> Unit
) {
    val table = tables.find { it.id == tableId } ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Row header back
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Atrás", sizeModifier = Modifier.size(24.dp), tint = AndeanGreen)
            }
            Text("Detallando ${table.number}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
        }

        // Representative status circle card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SoftBone),
            border = BorderStroke(1.dp, GrayBorder),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val (colorState, label) = when(table.status) {
                    "Libre" -> Pair(AndeanGreen, "Disponible")
                    "Ocupada" -> Pair(AndeanTerracotta, "Ocupada")
                    "Reservada" -> Pair(AndeanGold, "Reservada")
                    else -> Pair(GrayBorder, "Limpieza")
                }

                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(colorState),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = table.number.substringAfter("Mesa "), 
                            fontSize = 32.sp, 
                            fontWeight = FontWeight.ExtraBold, 
                            color = if (table.status == "Limpieza") TextDark else Color.White
                        )
                        Text(
                            "Mes.", 
                            fontSize = 11.sp, 
                            color = if (table.status == "Limpieza") TextDark.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.8f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                
                Text(label, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = colorState)
                if (table.status == "Ocupada") {
                    Text("Tiempo transcurrido: ${table.minutesElapsed} minutos", fontSize = 12.sp, color = TextDark.copy(alpha = 0.5f))
                }
            }
        }

        // Parameters list (Mesero, Cliente, Pedido, etc)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SoftBone),
            border = BorderStroke(1.dp, GrayBorder),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DetailRowItem(label = "Clientes:", value = if (table.status == "Ocupada") table.clientName else if (table.status == "Reservada") table.clientName else "Nadie")
                DetailRowItem(label = "Capacidad:", value = "${table.capacity} personas")
                DetailRowItem(label = "Mesero:", value = if (table.status == "Ocupada") table.waiterName else "Sin asignar")
                DetailRowItem(label = "Código pedido:", value = if (table.status == "Ocupada") table.activeOrderId else "No generado")
                DetailRowItem(
                    label = "Zona de salón:", 
                    value = table.zone, 
                    badgeColor = if (table.zone == "Terraza") AndeanGold.copy(alpha = 0.2f) else AndeanGreen.copy(alpha = 0.15f)
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Interactivity Button controls depending on table status
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (table.status == "Ocupada") {
                Button(
                    onClick = { onOrderAdd(table.id) },
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Ver / Editar Pedido", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }

                Button(
                    onClick = { onBillRequest(table.id) },
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Default.Receipt, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cuenta de la mesa", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            } else if (table.status == "Limpieza") {
                Button(
                    onClick = {
                        onEvent(RinconUiEvent.UpdateTableStatus(table.id, "Libre"))
                        onClose()
                    },
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Habilitar / Marcar Libre", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            } else { // Libre or Reservada
                Button(
                    onClick = { onOrderAdd(table.id) },
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Iniciar / Agregar pedido", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }

            if (table.status != "Libre") {
                OutlinedButton(
                    onClick = {
                        onEvent(RinconUiEvent.FreeTable(table.number))
                        onClose()
                    },
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AndeanTerracotta),
                    border = BorderStroke(1.dp, AndeanTerracotta),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Default.DeleteSweep, contentDescription = null, tint = AndeanTerracotta)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Liberar mesa enseguida", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
fun DetailRowItem(
    label: String,
    value: String,
    badgeColor: Color? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark.copy(alpha = 0.6f))
        
        if (badgeColor != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(badgeColor)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(value, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextDark)
            }
        } else {
            Text(value, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextDark)
        }
    }
}


// ==========================================
// SUB-SCREEN 2: NUEVA RESERVA FORM
// ==========================================
@Composable
fun NewReservationFormView(
    name: String,
    phone: String,
    date: String,
    time: String,
    guests: String,
    tableId: String,
    comments: String,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onDateChange: (String) -> Unit,
    onTimeChange: (String) -> Unit,
    onGuestsChange: (String) -> Unit,
    onTableChange: (String) -> Unit,
    onCommentsChange: (String) -> Unit,
    onBack: () -> Unit,
    onSave: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Atrás", sizeModifier = Modifier.size(24.dp), tint = AndeanGreen)
                }
                Text("Cargar Nueva Reserva", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
            }
        }

        item {
            Text("Fecha de la Reserva", fontWeight = FontWeight.Bold, color = TextDark, fontSize = 13.sp)
            OutlinedTextField(
                value = date,
                onValueChange = onDateChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AndeanGreen,
                    cursorColor = AndeanGreen,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedContainerColor = SoftBone,
                    unfocusedContainerColor = SoftBone,
                    unfocusedBorderColor = Color.Black.copy(alpha = 0.4f)
                )
            )
        }

        item {
            Text("Hora acordada", fontWeight = FontWeight.Bold, color = TextDark, fontSize = 13.sp)
            OutlinedTextField(
                value = time,
                onValueChange = onTimeChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AndeanGreen,
                    cursorColor = AndeanGreen,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedContainerColor = SoftBone,
                    unfocusedContainerColor = SoftBone,
                    unfocusedBorderColor = Color.Black.copy(alpha = 0.4f)
                )
            )
        }

        item {
            Text("Nombre de Cliente", fontWeight = FontWeight.Bold, color = TextDark, fontSize = 13.sp)
            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                placeholder = { Text("Ejem: Valeria Apaza") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AndeanGreen,
                    cursorColor = AndeanGreen,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedContainerColor = SoftBone,
                    unfocusedContainerColor = SoftBone,
                    unfocusedBorderColor = Color.Black.copy(alpha = 0.4f)
                )
            )
        }

        item {
            Text("Teléfono del Cliente", fontWeight = FontWeight.Bold, color = TextDark, fontSize = 13.sp)
            OutlinedTextField(
                value = phone,
                onValueChange = onPhoneChange,
                placeholder = { Text("Ejem: 987 654 321") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AndeanGreen,
                    cursorColor = AndeanGreen,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedContainerColor = SoftBone,
                    unfocusedContainerColor = SoftBone,
                    unfocusedBorderColor = Color.Black.copy(alpha = 0.4f)
                )
            )
        }

        item {
            Text("Cantidad de personas", fontWeight = FontWeight.Bold, color = TextDark, fontSize = 13.sp)
            OutlinedTextField(
                value = guests,
                onValueChange = onGuestsChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AndeanGreen,
                    cursorColor = AndeanGreen,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedContainerColor = SoftBone,
                    unfocusedContainerColor = SoftBone,
                    unfocusedBorderColor = Color.Black.copy(alpha = 0.4f)
                )
            )
        }

        item {
            Text("Mesa pre-asignada (opcional)", fontWeight = FontWeight.Bold, color = TextDark, fontSize = 13.sp)
            OutlinedTextField(
                value = tableId,
                onValueChange = onTableChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AndeanGreen,
                    cursorColor = AndeanGreen,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedContainerColor = SoftBone,
                    unfocusedContainerColor = SoftBone,
                    unfocusedBorderColor = Color.Black.copy(alpha = 0.4f)
                )
            )
        }

        item {
            Text("Observaciones", fontWeight = FontWeight.Bold, color = TextDark, fontSize = 13.sp)
            OutlinedTextField(
                value = comments,
                onValueChange = onCommentsChange,
                placeholder = { Text("Ejem: Alérgica a mariscos") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AndeanGreen,
                    cursorColor = AndeanGreen,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedContainerColor = SoftBone,
                    unfocusedContainerColor = SoftBone,
                    unfocusedBorderColor = Color.Black.copy(alpha = 0.4f)
                )
            )
        }

        item {
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Guardar reserva", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}


// ==========================================
// SUB-SCREEN 3: TAKE ORDER VIEW (TOMAR ORDEN)
// ==========================================
@Composable
fun TakeOrderView(
    tableId: Int,
    tables: List<RestaurantTable>,
    dishes: List<Dish>,
    cart: MutableMap<Dish, Int>,
    onBack: () -> Unit,
    onProceed: () -> Unit
) {
    val table = tables.find { it.id == tableId }
    var selectedCategory by remember { mutableStateOf("Entradas") }

    val totalCost = remember(cart) {
        cart.entries.sumOf { (dish, qty) -> dish.price * qty }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Back header and Table reference
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Atrás", sizeModifier = Modifier.size(24.dp), tint = AndeanGreen)
                }
                Column {
                    Text(table?.number ?: "Mesa General", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
                    Text("Tomar Órden / Nuevo Pedido", fontSize = 12.sp, color = AndeanGold, fontWeight = FontWeight.SemiBold)
                }
            }
            
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(AndeanGreen.copy(alpha = 0.12f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text("En preparación", color = AndeanGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Categories selector tab row
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val categories = listOf("Entradas", "Sopas/Segundos", "Bebidas", "Postres")
            items(categories) { cat ->
                val isSelected = selectedCategory == cat
                Card(
                    modifier = Modifier.clickable { selectedCategory = cat },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) AndeanGreen else SoftBone
                    ),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (isSelected) AndeanGreen else GrayBorder)
                ) {
                    Text(
                        text = cat, 
                        fontWeight = FontWeight.Bold, 
                        fontSize = 12.sp, 
                        color = if (isSelected) Color.White else TextDark,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }

        // Filtered dishes list
        val filteredDishes = dishes.filter { it.category == selectedCategory }
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredDishes) { dish ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SoftBone),
                    border = BorderStroke(1.dp, GrayBorder),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(dish.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(dish.description, fontSize = 11.sp, color = TextDark.copy(alpha = 0.5f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("S/ ${String.format("%.2f", dish.price)}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AndeanGreen)
                        }

                        // Add decrement and increment button controls
                        val qty = cart[dish] ?: 0
                        if (qty > 0) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(AndeanGreen.copy(alpha = 0.1f))
                                        .clickable { 
                                            if (qty > 1) cart[dish] = qty - 1 else cart.remove(dish)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(imageVector = Icons.Default.Remove, contentDescription = "Menos", sizeModifier = Modifier.size(14.dp), tint = AndeanGreen)
                                }
                                Text("$qty", modifier = Modifier.padding(horizontal = 8.dp), fontWeight = FontWeight.Bold)
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(AndeanGreen)
                                        .clickable { cart[dish] = qty + 1 },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(imageVector = Icons.Default.Add, contentDescription = "Más", sizeModifier = Modifier.size(14.dp), tint = Color.White)
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(AndeanGreen)
                                    .clickable { cart[dish] = 1 },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = Icons.Default.Add, contentDescription = "Añadir", sizeModifier = Modifier.size(18.dp), tint = Color.White)
                            }
                        }
                    }
                }
            }
        }

        // Green footer showing cart state & progress trigger
        if (cart.isNotEmpty()) {
            Button(
                onClick = onProceed,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val totalQty = cart.values.sum()
                    Text("Ver pedido ($totalQty)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("S/ ${String.format("%.2f", totalCost)}", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                }
            }
        }
    }
}


// ==========================================
// SUB-SCREEN 4: ORDER CONFIRMATION / REVIEW
// ==========================================
@Composable
fun OrderConfirmationView(
    tableId: Int,
    tables: List<RestaurantTable>,
    cart: Map<Dish, Int>,
    comments: String,
    waiter: String,
    onCommentsChange: (String) -> Unit,
    onWaiterChange: (String) -> Unit,
    onBack: () -> Unit,
    onSendToKitchen: () -> Unit
) {
    val table = tables.find { it.id == tableId }

    val subtotal = remember(cart) {
        cart.entries.sumOf { (dish, qty) -> dish.price * qty }
    }
    val serviceCharge = subtotal * 0.10
    val total = subtotal + serviceCharge

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Atrás", sizeModifier = Modifier.size(24.dp), tint = AndeanGreen)
                }
                Column {
                    Text(table?.number ?: "Mesa General", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
                    Text("Revisar antes de Enviar", fontSize = 12.sp, color = TextDark.copy(alpha = 0.5f))
                }
            }
        }

        // Dish summary items
        item {
            Text("Platos Seleccionados", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
        }

        items(cart.entries.toList()) { (dish, qty) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SoftBone),
                border = BorderStroke(1.dp, GrayBorder),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .padding(12.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(AndeanGreen.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("$qty", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = AndeanGreen)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(dish.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextDark)
                    }
                    Text("S/ ${String.format("%.2f", dish.price * qty)}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextDark)
                }
            }
        }

        // Additional variables
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text("Mesero responsable", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextDark)
            OutlinedTextField(
                value = waiter,
                onValueChange = onWaiterChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AndeanGreen,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedContainerColor = SoftBone,
                    unfocusedContainerColor = SoftBone,
                    unfocusedBorderColor = Color.Black.copy(alpha = 0.4f),
                    cursorColor = Color.Black
                )
            )
        }

        item {
            Text("Observaciones particulares (Ej: Sin cebolla, picante)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextDark)
            OutlinedTextField(
                value = comments,
                onValueChange = onCommentsChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Instrucciones para envío a cocina") },
                maxLines = 3,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AndeanGreen,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedContainerColor = SoftBone,
                    unfocusedContainerColor = SoftBone,
                    unfocusedBorderColor = Color.Black.copy(alpha = 0.4f),
                    cursorColor = Color.Black
                )
            )
        }

        // Subtotal pricing breakdown card
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SoftBone),
                border = BorderStroke(1.dp, GrayBorder),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Subtotal", fontSize = 13.sp, color = TextDark.copy(alpha = 0.6f))
                        Text("S/ ${String.format("%.2f", subtotal)}", fontSize = 13.sp, color = TextDark)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Servicio (10%)", fontSize = 13.sp, color = TextDark.copy(alpha = 0.6f))
                        Text("S/ ${String.format("%.2f", serviceCharge)}", fontSize = 13.sp, color = TextDark)
                    }
                    Divider(color = GrayBorder.copy(alpha = 0.6f))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Estimado", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDark)
                        Text("S/ ${String.format("%.2f", total)}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AndeanGreen)
                    }
                }
            }
        }

        // Dispatch controls
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onSendToKitchen,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Enviar a cocina", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            
            Spacer(modifier = Modifier.height(2.dp))
            
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AndeanTerracotta),
                border = BorderStroke(1.dp, GrayBorder),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Cancelar pedido", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}


// ==========================================
// SUB-SCREEN 5: ORDER TRACKING (KITCHEN PROCESS)
// ==========================================
@Composable
fun OrderTrackingView(
    orderId: String,
    dineInOrders: List<DineInOrder>,
    onBack: () -> Unit,
    onUpdateStatus: (String, String) -> Unit
) {
    val order = dineInOrders.find { it.id == orderId } ?: return

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Atrás", sizeModifier = Modifier.size(24.dp), tint = AndeanGreen)
                }
                Column {
                    Text("Pedido ${order.id}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
                    Text(order.tableNumber, fontSize = 12.sp, color = TextDark.copy(alpha = 0.5f))
                }
            }
        }

        // Timeline trackers cards
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SoftBone),
                border = BorderStroke(1.dp, GrayBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Seguimiento de Preparación", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDark)
                    
                    val isRecibido = true
                    val isEnPrep = order.status == "En preparación" || order.status == "Listo"
                    val isListo = order.status == "Listo"

                    TimelineStep(
                        title = "Recibido",
                        subtitle = "Listo para iniciar cocción • 12:35 PM",
                        isChecked = isRecibido,
                        isLast = false
                    )
                    
                    TimelineStep(
                        title = "En preparación",
                        subtitle = "El chef está preparando sabor andino • 12:40 PM",
                        isChecked = isEnPrep,
                        isLast = false
                    )

                    TimelineStep(
                        title = "Listo",
                        subtitle = "Plato servido y en camino a la mesa",
                        isChecked = isListo,
                        isLast = true
                    )
                }
            }
        }

        // Active items recap list
        item {
            Text("Productos Solicitados", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
        }

        items(order.items.entries.toList()) { (dish, qty) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SoftBone),
                border = BorderStroke(1.dp, GrayBorder),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${qty}x ${dish.name}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextDark)
                    Text("S/ ${String.format("%.2f", dish.price * qty)}", fontSize = 13.sp, color = TextDark)
                }
            }
        }

        // Quick state action updates from reception
        item {
            Spacer(modifier = Modifier.height(10.dp))
            if (order.status == "En preparación") {
                Button(
                    onClick = { onUpdateStatus(order.id, "Listo") },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Marcar Listo para Servir", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            } else if (order.status == "Listo") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = AndeanGreen.copy(alpha = 0.12f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, sizeModifier = Modifier.size(20.dp), tint = AndeanGreen)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Este pedido ya está listo en el salon.", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AndeanGreen)
                    }
                }
            }
        }
    }
}

@Composable
fun TimelineStep(
    title: String,
    subtitle: String,
    isChecked: Boolean,
    isLast: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (isChecked) AndeanGreen else GrayBorder),
                contentAlignment = Alignment.Center
            ) {
                if (isChecked) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null, sizeModifier = Modifier.size(14.dp), tint = Color.White)
                }
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(32.dp)
                        .background(if (isChecked) AndeanGreen else GrayBorder)
                )
            }
        }

        Column(modifier = Modifier.padding(bottom = 12.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = if (isChecked) AndeanGreen else TextDark)
            Text(subtitle, fontSize = 12.sp, color = TextDark.copy(alpha = 0.5f))
        }
    }
}


// ==========================================
// SUB-SCREEN 6: TABLE BILL SHEET (BOLETA COMPLETA)
// ==========================================
@Composable
fun TableBillView(
    tableId: Int,
    tables: List<RestaurantTable>,
    dineInOrders: List<DineInOrder>,
    onBack: () -> Unit,
    onPaidSuccess: () -> Unit
) {
    val context = LocalContext.current
    val table = tables.find { it.id == tableId } ?: return
    val order = dineInOrders.find { it.id == table.activeOrderId }

    val subtotal = remember(order) {
        order?.items?.entries?.sumOf { (dish, qty) -> dish.price * qty } ?: 0.0
    }
    val serviceCharge = subtotal * 0.10
    val total = subtotal + serviceCharge

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Atrás", sizeModifier = Modifier.size(24.dp), tint = AndeanGreen)
                }
                Text("Boleta de la Mesa", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
            }
        }

        // Formal Andean Restaurant receipt logo
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SoftBone),
                border = BorderStroke(1.dp, GrayBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("RINCÓN ANDINO S.A.C", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AndeanGreen)
                    Text("Calle Triunfo 321, San Blas, Cusco", fontSize = 11.sp, color = TextDark.copy(alpha = 0.5f))
                    Text("R.U.C. N° 20485910321", fontSize = 11.sp, color = TextDark.copy(alpha = 0.5f))
                    
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("BOLETA DE VENTA", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Impresión control: ${order?.id ?: "P-Mesa"}", fontSize = 11.sp, color = TextDark.copy(alpha = 0.5f))
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    Divider(color = GrayBorder, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(8.dp))

                    DetailRowItem(label = "Atendido por:", value = order?.waiter ?: "María López")
                    DetailRowItem(label = "Comensal:", value = table.clientName)
                    DetailRowItem(label = "Lugar:", value = table.number)
                    DetailRowItem(label = "Fecha:", value = "26 de mayo de 2026")
                }
            }
        }

        // Itemised breakdown titles
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Detalle del Consumo", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
                Text("Sabor Andino", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = AndeanGreen)
            }
        }

        // Items list
        if (order != null) {
            items(order.items.entries.toList()) { (dish, qty) ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SoftBone),
                    border = BorderStroke(0.5.dp, GrayBorder),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(10.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${qty}x", fontWeight = FontWeight.Bold, color = AndeanGreen, fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(dish.name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
                        }
                        Text("S/ ${String.format("%.2f", dish.price * qty)}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            item {
                Text("Ningún plato pedido todavía para la mesa.", color = TextDark.copy(alpha = 0.5f))
            }
        }

        // Summary calculations
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SoftBone),
                border = BorderStroke(1.dp, GrayBorder),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Subtotal", fontSize = 13.sp, color = TextDark.copy(alpha = 0.6f))
                        Text("S/ ${String.format("%.2f", subtotal)}", fontSize = 13.sp, color = TextDark)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Servicio (10% sugerido)", fontSize = 13.sp, color = TextDark.copy(alpha = 0.6f))
                        Text("S/ ${String.format("%.2f", serviceCharge)}", fontSize = 13.sp, color = TextDark)
                    }
                    Divider(color = GrayBorder)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total General", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDark)
                        Text("S/ ${String.format("%.2f", total)}", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = AndeanGreen)
                    }
                }
            }
        }

        // Active control buttons (Print / Commit Checkout)
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onPaidSuccess,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(imageVector = Icons.Default.Payment, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Cobrar Cuenta (Efectivo/Tarjeta)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            
            Spacer(modifier = Modifier.height(2.dp))
            
            OutlinedButton(
                onClick = {
                    Toast.makeText(context, "Imprimiendo boleta por Bluetooth...", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AndeanGreen),
                border = BorderStroke(1.dp, AndeanGreen),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(imageVector = Icons.Default.Print, contentDescription = null, tint = AndeanGreen)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Imprimir Pre-cuenta / Boleta", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}
