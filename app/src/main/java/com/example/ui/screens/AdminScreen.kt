package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.Dish
import com.example.data.RinconRepository
import com.example.ui.theme.*
import com.example.viewmodel.AdminFormUiState
import com.example.viewmodel.RinconUiEvent

enum class AdminSubScreen {
    DASHBOARD,
    RESERVAS,
    PEDIDOS_DELIVERY,
    MENU,
    USUARIOS,
    REPARTIDORES,
    REPORTES,
    CONFIGURACION,
    PERFIL
}

data class AdminUser(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val role: String, // "Administrador", "Recepción", "Repartidor"
    val status: String, // "Activo", "Inactivo"
    val registrationDate: String = "25/05/2024 08:20 AM",
    val lastAccess: String = "25/05/2024 09:10 AM"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    formState: AdminFormUiState,
    dishes: List<Dish>,
    onEvent: (RinconUiEvent) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    
    // Live collection directly from repository and sync triggers
    val reservations by RinconRepository.reservations.collectAsState()
    val orders by RinconRepository.orders.collectAsState()

    // Screen and Sub-screen route persistence
    var currentSubScreen by remember { mutableStateOf(AdminSubScreen.DASHBOARD) }

    // Navigation history for "Back" buttons
    val screenHistory = remember { mutableStateListOf<AdminSubScreen>() }
    fun navigateTo(screen: AdminSubScreen) {
        screenHistory.add(currentSubScreen)
        currentSubScreen = screen
    }
    fun navigateBack() {
        if (screenHistory.isNotEmpty()) {
            currentSubScreen = screenHistory.removeAt(screenHistory.size - 1)
        } else {
            currentSubScreen = AdminSubScreen.DASHBOARD
        }
    }

    // Interactive mutable users state, pre-seeded with values matching mockups
    val localUsers = remember {
        mutableStateListOf(
            AdminUser("1", "Juan Carlos Pérez", "admin@rinconandino.com", "987 654 321", "Administrador", "Activo"),
            AdminUser("2", "María López", "recepcion@rinconandino.com", "968 123 456", "Recepción", "Activo"),
            AdminUser("3", "Juan Carlos Pérez", "repartidor1@rinconandino.com", "987 654 321", "Repartidor", "Activo"),
            AdminUser("4", "Pedro Ramírez", "repartidor2@rinconandino.com", "977 555 666", "Repartidor", "Activo"),
            AdminUser("5", "Luis Hernández", "repartidor3@rinconandino.com", "987 654 321", "Repartidor", "Activo"),
            AdminUser("6", "Miguel Ángel", "repartidor4@rinconandino.com", "912 345 678", "Repartidor", "Inactivo")
        )
    }

    // Reservation filter selections
    var reservationFilter by remember { mutableStateOf("Todas") } // "Todas", "Hoy", "Mañana", "Esta semana"
    var selectedResToAssignTable by remember { mutableStateOf<com.example.data.Reservation?>(null) }
    var tableToAssignInput by remember { mutableStateOf("") }

    // Delivery filter selections
    var deliveryFilter by remember { mutableStateOf("Todos") } // "Todos", "Nuevos", "En preparación"

    // Menu category selections
    var menuCategoryFilter by remember { mutableStateOf("Platos principales") } // "Platos principales" (Sopas/Segundos), "Entradas", "Bebidas", "Postres"
    var isAddingDishExpanded by remember { mutableStateOf(false) }

    // User management search and detail selection
    var userSearchQuery by remember { mutableStateOf("") }
    var selectedUserIdForDetail by remember { mutableStateOf<String?>(null) }
    var isCreatingUser by remember { mutableStateOf(false) }
    var editingUserObj by remember { mutableStateOf<AdminUser?>(null) }

    // User entry sheet form inputs
    var inputUserName by remember { mutableStateOf("") }
    var inputUserEmail by remember { mutableStateOf("") }
    var inputUserPhone by remember { mutableStateOf("") }
    var inputUserRole by remember { mutableStateOf("Repartidor") }
    var inputUserPassword by remember { mutableStateOf("") }
    var inputUserStatus by remember { mutableStateOf("Activo") }
    var isRoleMenuExpanded by remember { mutableStateOf(false) }
    var isStatusMenuExpanded by remember { mutableStateOf(false) }

    // Dish Editing Dialog selection
    var editingDishObj by remember { mutableStateOf<Dish?>(null) }
    var editDishName by remember { mutableStateOf("") }
    var editDishDesc by remember { mutableStateOf("") }
    var editDishPrice by remember { mutableStateOf("") }
    var editDishCategory by remember { mutableStateOf("") }
    var editDishIsPromo by remember { mutableStateOf(false) }
    var editDishPromoDiscount by remember { mutableStateOf("") }
    var isEditCategoryExpanded by remember { mutableStateOf(false) }

    // System Settings properties
    var settingRestName by remember { mutableStateOf("Rincón Andino") }
    var settingBluetoothPrinter by remember { mutableStateOf("Impresora Termica BT-58") }
    var settingAutoConfirm by remember { mutableStateOf(true) }
    var settingNotifyOrders by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = AndeanGold,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = DarkWood,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "RINCÓN ANDINO • ADMIN",
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                color = Color.White
                            )
                            Text(
                                text = "Panel de gestón del restaurante",
                                fontSize = 11.sp,
                                color = AndeanGold.copy(alpha = 0.9f)
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { navigateTo(AdminSubScreen.PERFIL) },
                        modifier = Modifier.testTag("admin_profile_top_nav")
                    ) {
                        Icon(imageVector = Icons.Default.Person, contentDescription = "Perfil", tint = Color.White)
                    }
                    IconButton(
                        onClick = onLogout,
                        modifier = Modifier.testTag("admin_logout_button")
                    ) {
                        Icon(imageVector = Icons.Default.ExitToApp, contentDescription = "Salir", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkWood)
            )
        },
        bottomBar = {
            if (currentSubScreen != AdminSubScreen.DASHBOARD) {
                NavigationBar(
                    containerColor = DarkWood,
                    contentColor = Color.White,
                    tonalElevation = 8.dp,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    NavigationBarItem(
                        selected = false,
                        onClick = { 
                            screenHistory.clear()
                            currentSubScreen = AdminSubScreen.DASHBOARD 
                        },
                        icon = { Icon(Icons.Default.Dashboard, contentDescription = null, tint = AndeanGold) },
                        label = { Text("Panel", color = Color.White, fontSize = 10.sp) }
                    )
                    NavigationBarItem(
                        selected = currentSubScreen == AdminSubScreen.RESERVAS,
                        onClick = { navigateTo(AdminSubScreen.RESERVAS) },
                        icon = { Icon(Icons.Default.CalendarToday, contentDescription = null, tint = if (currentSubScreen == AdminSubScreen.RESERVAS) AndeanGold else Color.White.copy(alpha = 0.7f)) },
                        label = { Text("Reservas", color = Color.White, fontSize = 10.sp) }
                    )
                    NavigationBarItem(
                        selected = currentSubScreen == AdminSubScreen.PEDIDOS_DELIVERY,
                        onClick = { navigateTo(AdminSubScreen.PEDIDOS_DELIVERY) },
                        icon = { Icon(Icons.Default.LocalShipping, contentDescription = null, tint = if (currentSubScreen == AdminSubScreen.PEDIDOS_DELIVERY) AndeanGold else Color.White.copy(alpha = 0.7f)) },
                        label = { Text("Pedidos", color = Color.White, fontSize = 10.sp) }
                    )
                    NavigationBarItem(
                        selected = currentSubScreen == AdminSubScreen.MENU,
                        onClick = { navigateTo(AdminSubScreen.MENU) },
                        icon = { Icon(Icons.Default.Restaurant, contentDescription = null, tint = if (currentSubScreen == AdminSubScreen.MENU) AndeanGold else Color.White.copy(alpha = 0.7f)) },
                        label = { Text("Menú", color = Color.White, fontSize = 10.sp) }
                    )
                    NavigationBarItem(
                        selected = currentSubScreen == AdminSubScreen.USUARIOS || currentSubScreen == AdminSubScreen.REPARTIDORES,
                        onClick = { navigateTo(AdminSubScreen.USUARIOS) },
                        icon = { Icon(Icons.Default.People, contentDescription = null, tint = if (currentSubScreen == AdminSubScreen.USUARIOS) AndeanGold else Color.White.copy(alpha = 0.7f)) },
                        label = { Text("Usuarios", color = Color.White, fontSize = 10.sp) }
                    )
                }
            }
        },
        containerColor = ParchmentBg
    ) { innerPadding ->

        AnimatedContent(
            targetState = currentSubScreen,
            transitionSpec = {
                fadeIn() togetherWith fadeOut()
            },
            label = "admin_workspace_flow",
            modifier = Modifier.padding(innerPadding)
        ) { activeScreen ->
            when (activeScreen) {
                AdminSubScreen.DASHBOARD -> {
                    DashboardScreenView(
                        dishes = dishes,
                        reservations = reservations,
                        orders = orders,
                        usersCount = localUsers.size,
                        couriersCount = localUsers.count { it.role == "Repartidor" },
                        onNavigate = { navigateTo(it) }
                    )
                }
                AdminSubScreen.RESERVAS -> {
                    ReservasScreenView(
                        reservations = reservations,
                        activeFilter = reservationFilter,
                        onFilterChanged = { reservationFilter = it },
                        onApproveClick = { res -> selectedResToAssignTable = res },
                        onRejectClick = { res ->
                            onEvent(RinconUiEvent.RejectReservation(res.id))
                            Toast.makeText(context, "Reserva rechazada hoy", Toast.LENGTH_SHORT).show()
                        },
                        onBack = { navigateBack() }
                    )
                }
                AdminSubScreen.PEDIDOS_DELIVERY -> {
                    PedidosDeliveryScreenView(
                        orders = orders,
                        activeFilter = deliveryFilter,
                        onFilterChanged = { deliveryFilter = it },
                        onStatusChanged = { id, status ->
                            onEvent(RinconUiEvent.UpdateOrderDeliveryStatus(id, status))
                            Toast.makeText(context, "Pedido #$id actualizado a $status", Toast.LENGTH_SHORT).show()
                        },
                        onBack = { navigateBack() }
                    )
                }
                AdminSubScreen.MENU -> {
                    MenuScreenView(
                        dishes = dishes,
                        activeFilter = menuCategoryFilter,
                        onFilterChanged = { menuCategoryFilter = it },
                        onAddNewClick = { isAddingDishExpanded = true },
                        onToggleAvailabilityClick = { dish ->
                            onEvent(RinconUiEvent.ToggleDishAvailability(dish.id))
                            Toast.makeText(context, "Disponibilidad cambiada: ${dish.name}", Toast.LENGTH_SHORT).show()
                        },
                        onEditClick = { dish ->
                            editingDishObj = dish
                            editDishName = dish.name
                            editDishDesc = dish.description
                            editDishPrice = dish.price.toString()
                            editDishCategory = dish.category
                            editDishIsPromo = dish.isPromo
                            editDishPromoDiscount = dish.promoDiscount.toString()
                        },
                        onDeleteClick = { dish ->
                            onEvent(RinconUiEvent.DeleteDish(dish.id))
                            Toast.makeText(context, "Plato ${dish.name} eliminado del menú", Toast.LENGTH_SHORT).show()
                        },
                        formState = formState,
                        onEvent = onEvent,
                        onBack = { navigateBack() }
                    )
                }
                AdminSubScreen.USUARIOS -> {
                    if (selectedUserIdForDetail != null) {
                        val usr = localUsers.find { it.id == selectedUserIdForDetail }
                        if (usr != null) {
                            DetalleUsuarioView(
                                user = usr,
                                onEditClick = {
                                    editingUserObj = usr
                                    inputUserName = usr.name
                                    inputUserEmail = usr.email
                                    inputUserPhone = usr.phone
                                    inputUserRole = usr.role
                                    inputUserStatus = usr.status
                                    inputUserPassword = "•••••••••"
                                    navigateTo(AdminSubScreen.USUARIOS) // Trigger redraw with edit popup active
                                },
                                onEliminarClick = {
                                    localUsers.remove(usr)
                                    selectedUserIdForDetail = null
                                    Toast.makeText(context, "Usuario eliminado correctamente", Toast.LENGTH_SHORT).show()
                                },
                                onBack = { selectedUserIdForDetail = null }
                            )
                        } else {
                            selectedUserIdForDetail = null
                        }
                    } else if (isCreatingUser) {
                        AñadirNuevoUsuarioView(
                            name = inputUserName,
                            onNameChange = { inputUserName = it },
                            email = inputUserEmail,
                            onEmailChange = { inputUserEmail = it },
                            phone = inputUserPhone,
                            onPhoneChange = { inputUserPhone = it },
                            role = inputUserRole,
                            onRoleChange = { inputUserRole = it },
                            password = inputUserPassword,
                            onPasswordChange = { inputUserPassword = it },
                            isRoleMenuExpanded = isRoleMenuExpanded,
                            onToggleRoleMenu = { isRoleMenuExpanded = it },
                            onSave = {
                                if (inputUserName.isBlank() || inputUserEmail.isBlank()) {
                                    Toast.makeText(context, "Nombre y Correo obligatorio", Toast.LENGTH_SHORT).show()
                                } else {
                                    val nextId = (localUsers.map { it.id.toIntOrNull() ?: 0 }.maxOrNull() ?: 0) + 1
                                    localUsers.add(
                                        AdminUser(
                                            nextId.toString(),
                                            inputUserName,
                                            inputUserEmail,
                                            inputUserPhone,
                                            inputUserRole,
                                            "Activo"
                                        )
                                    )
                                    isCreatingUser = false
                                    // Clear form inputs
                                    inputUserName = ""
                                    inputUserEmail = ""
                                    inputUserPhone = ""
                                    inputUserPassword = ""
                                    Toast.makeText(context, "Usuario guardado exitosamente!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onCancel = { isCreatingUser = false }
                        )
                    } else if (editingUserObj != null) {
                        val target = editingUserObj!!
                        EditarUsuarioView(
                            originUser = target,
                            name = inputUserName,
                            onNameChange = { inputUserName = it },
                            email = inputUserEmail,
                            onEmailChange = { inputUserEmail = it },
                            phone = inputUserPhone,
                            onPhoneChange = { inputUserPhone = it },
                            role = inputUserRole,
                            onRoleChange = { inputUserRole = it },
                            status = inputUserStatus,
                            onStatusChange = { inputUserStatus = it },
                            isRoleMenuExpanded = isRoleMenuExpanded,
                            onToggleRoleMenu = { isRoleMenuExpanded = it },
                            isStatusMenuExpanded = isStatusMenuExpanded,
                            onToggleStatusMenu = { isStatusMenuExpanded = it },
                            onSave = {
                                val index = localUsers.indexOfFirst { it.id == target.id }
                                if (index != -1) {
                                    localUsers[index] = target.copy(
                                        name = inputUserName,
                                        email = inputUserEmail,
                                        phone = inputUserPhone,
                                        role = inputUserRole,
                                        status = inputUserStatus
                                    )
                                }
                                editingUserObj = null
                                selectedUserIdForDetail = target.id // Return to detail visualizer
                                Toast.makeText(context, "Cambios de usuario guardados", Toast.LENGTH_SHORT).show()
                            },
                            onCancel = { editingUserObj = null },
                            onDelete = {
                                localUsers.remove(target)
                                editingUserObj = null
                                selectedUserIdForDetail = null
                                Toast.makeText(context, "Usuario eliminado", Toast.LENGTH_SHORT).show()
                            }
                        )
                    } else {
                        UsuariosScreenView(
                            users = localUsers,
                            searchQuery = userSearchQuery,
                            onSearchQueryChange = { userSearchQuery = it },
                            onUserClick = { selectedUserIdForDetail = it.id },
                            onAddNewClick = {
                                inputUserName = ""
                                inputUserEmail = ""
                                inputUserPhone = ""
                                inputUserRole = "Repartidor"
                                inputUserPassword = ""
                                isCreatingUser = true
                            },
                            onBack = { navigateBack() }
                        )
                    }
                }
                AdminSubScreen.REPARTIDORES -> {
                    RepartidoresScreenView(
                        users = localUsers,
                        searchQuery = userSearchQuery,
                        onSearchQueryChange = { userSearchQuery = it },
                        onUserClick = { selectedUserIdForDetail = it.id },
                        onAddNewClick = {
                            inputUserName = ""
                            inputUserEmail = ""
                            inputUserPhone = ""
                            inputUserRole = "Repartidor"
                            inputUserPassword = ""
                            isCreatingUser = true
                            navigateTo(AdminSubScreen.USUARIOS)
                        },
                        onBack = { navigateBack() }
                    )
                }
                AdminSubScreen.REPORTES -> {
                    ReportesScreenView(
                        dishes = dishes,
                        orders = orders,
                        reservations = reservations,
                        onBack = { navigateBack() }
                    )
                }
                AdminSubScreen.CONFIGURACION -> {
                    ConfiguracionScreenView(
                        restaurantName = settingRestName,
                        onRestaurantNameChange = { settingRestName = it },
                        bluetoothPrinter = settingBluetoothPrinter,
                        onBluetoothPrinterChange = { settingBluetoothPrinter = it },
                        autoConfirm = settingAutoConfirm,
                        onAutoConfirmChange = { settingAutoConfirm = it },
                        notifyOrders = settingNotifyOrders,
                        onNotifyOrdersChange = { settingNotifyOrders = it },
                        onBack = { navigateBack() }
                    )
                }
                AdminSubScreen.PERFIL -> {
                    PerfilScreenView(
                        onLogout = onLogout,
                        onBack = { navigateBack() }
                    )
                }
            }
        }
    }

    // Reservation Table Assignment Dialog
    if (selectedResToAssignTable != null) {
        val res = selectedResToAssignTable!!
        Dialog(onDismissRequest = { selectedResToAssignTable = null }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SoftBone,
                border = BorderStroke(1.dp, GrayBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Asignar Mesa a Reserva",
                        fontWeight = FontWeight.Bold,
                        color = TextDark,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Cliente: ${res.clientName} (${res.guests} personas)",
                        fontSize = 13.sp,
                        color = TextDark.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Escriba el número de mesa asignada:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = tableToAssignInput,
                        onValueChange = { tableToAssignInput = it },
                        placeholder = { Text("Ej: Mesa 5") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AndeanGreen, focusedLabelColor = AndeanGreen),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Ó asigne una mesa rápida directamente:", fontSize = 12.sp, color = TextDark)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Mesa 1", "Mesa 2", "Mesa 4", "Mesa 6").forEach { m ->
                            Button(
                                onClick = { tableToAssignInput = m },
                                colors = ButtonDefaults.buttonColors(containerColor = WarmSand, contentColor = TextDark),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(2.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(m, fontSize = 11.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { selectedResToAssignTable = null },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancelar", color = TextDark)
                        }
                        Button(
                            onClick = {
                                val tNum = if (tableToAssignInput.isBlank()) "Mesa General" else tableToAssignInput
                                onEvent(RinconUiEvent.ApproveReservation(res.id, tNum))
                                Toast.makeText(context, "Reserva confirmada en $tNum", Toast.LENGTH_SHORT).show()
                                selectedResToAssignTable = null
                                tableToAssignInput = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Confirmar")
                        }
                    }
                }
            }
        }
    }

    // Dish Adding Overlay Sheet Model
    if (isAddingDishExpanded) {
        Dialog(onDismissRequest = { isAddingDishExpanded = false }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SoftBone,
                border = BorderStroke(1.dp, GrayBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Añadir Nuevo Plato",
                            fontWeight = FontWeight.Bold,
                            color = TextDark,
                            fontSize = 18.sp
                        )
                        IconButton(onClick = { isAddingDishExpanded = false }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Cerrar", tint = TextDark)
                        }
                    }
                    Divider(color = GrayBorder, modifier = Modifier.padding(vertical = 8.dp))

                    // Embedded creation form
                    if (formState.success != null) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = AndeanGreen.copy(alpha = 0.12f)),
                            modifier = Modifier.padding(bottom = 12.dp)
                        ) {
                            Text(formState.success, color = AndeanGreen, modifier = Modifier.padding(8.dp), fontSize = 12.sp)
                        }
                    }
                    if (formState.error != null) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                            modifier = Modifier.padding(bottom = 12.dp)
                        ) {
                            Text(formState.error, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(8.dp), fontSize = 12.sp)
                        }
                    }

                    OutlinedTextField(
                        value = formState.name,
                        onValueChange = { onEvent(RinconUiEvent.UpdateAdminDishName(it)) },
                        label = { Text("Nombre del Plato") },
                        placeholder = { Text("Ej: Costillar Ahumado") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AndeanGreen, focusedLabelColor = AndeanGreen)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = formState.description,
                        onValueChange = { onEvent(RinconUiEvent.UpdateAdminDishDesc(it)) },
                        label = { Text("Descripción / Ingredientes") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AndeanGreen, focusedLabelColor = AndeanGreen)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = formState.price,
                        onValueChange = { onEvent(RinconUiEvent.UpdateAdminDishPrice(it)) },
                        label = { Text("Precio Unitario (S/.)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AndeanGreen, focusedLabelColor = AndeanGreen)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // Category
                    Text("Categoría:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("Sopas/Segundos", "Entradas", "Bebidas", "Postres").forEach { c ->
                            OutlinedButton(
                                onClick = { onEvent(RinconUiEvent.UpdateAdminDishCategory(c)) },
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (formState.category == c) AndeanGreen else GrayBorder
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (formState.category == c) AndeanGreen.copy(alpha = 0.12f) else Color.Transparent
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(2.dp)
                            ) {
                                Text(
                                    text = if (c == "Sopas/Segundos") "Platos" else c,
                                    fontSize = 10.sp,
                                    color = if (formState.category == c) AndeanGreen else TextDark,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    // Promo Trigger Checkbox
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = formState.isPromo,
                            onCheckedChange = { onEvent(RinconUiEvent.UpdateAdminDishPromo(it, formState.promoDiscount)) },
                            colors = CheckboxDefaults.colors(checkedColor = AndeanGreen)
                        )
                        Text("¿Aplicar descuento promocional?", fontSize = 13.sp, color = TextDark)
                    }

                    if (formState.isPromo) {
                        OutlinedTextField(
                            value = formState.promoDiscount,
                            onValueChange = { onEvent(RinconUiEvent.UpdateAdminDishPromo(true, it)) },
                            label = { Text("Descuento (%)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AndeanGreen)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = {
                            onEvent(RinconUiEvent.SubmitAdminDish)
                            // If successfully saved, we'll auto close or notify
                            if (formState.name.isNotBlank()) {
                                isAddingDishExpanded = false
                                Toast.makeText(context, "Plato registrado exitosamente", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("REGISTRAR PLATO EN MENÚ", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Dish Editing Dialog Sheet Model
    if (editingDishObj != null) {
        val target = editingDishObj!!
        Dialog(onDismissRequest = { editingDishObj = null }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SoftBone,
                border = BorderStroke(1.dp, GrayBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Editar Plato del Menú",
                            fontWeight = FontWeight.Bold,
                            color = TextDark,
                            fontSize = 18.sp
                        )
                        IconButton(onClick = { editingDishObj = null }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Cerrar", tint = TextDark)
                        }
                    }
                    Divider(color = GrayBorder, modifier = Modifier.padding(vertical = 8.dp))

                    OutlinedTextField(
                        value = editDishName,
                        onValueChange = { editDishName = it },
                        label = { Text("Nombre del Plato") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AndeanGreen, focusedLabelColor = AndeanGreen)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = editDishDesc,
                        onValueChange = { editDishDesc = it },
                        label = { Text("Descripción / Ingredientes") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AndeanGreen, focusedLabelColor = AndeanGreen)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = editDishPrice,
                        onValueChange = { editDishPrice = it },
                        label = { Text("Precio Unitario (S/.)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AndeanGreen, focusedLabelColor = AndeanGreen)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Text("Categoría:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("Sopas/Segundos", "Entradas", "Bebidas", "Postres").forEach { c ->
                            OutlinedButton(
                                onClick = { editDishCategory = c },
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (editDishCategory == c) AndeanGreen else GrayBorder
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (editDishCategory == c) AndeanGreen.copy(alpha = 0.12f) else Color.Transparent
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(2.dp)
                            ) {
                                Text(
                                    text = if (c == "Sopas/Segundos") "Platos" else c,
                                    fontSize = 10.sp,
                                    color = if (editDishCategory == c) AndeanGreen else TextDark,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = editDishIsPromo,
                            onCheckedChange = { editDishIsPromo = it },
                            colors = CheckboxDefaults.colors(checkedColor = AndeanGreen)
                        )
                        Text("¿En promoción con descuento?", fontSize = 13.sp, color = TextDark)
                    }

                    if (editDishIsPromo) {
                        OutlinedTextField(
                            value = editDishPromoDiscount,
                            onValueChange = { editDishPromoDiscount = it },
                            label = { Text("Descuento (%)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AndeanGreen)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = {
                            val priceParsed = editDishPrice.toDoubleOrNull() ?: target.price
                            val discountParsed = editDishPromoDiscount.toIntOrNull() ?: target.promoDiscount
                            val updated = target.copy(
                                name = editDishName,
                                description = editDishDesc,
                                price = priceParsed,
                                category = editDishCategory,
                                isPromo = editDishIsPromo,
                                promoDiscount = discountParsed
                            )
                            onEvent(RinconUiEvent.UpdateDish(updated))
                            Toast.makeText(context, "Plato de menú actualizado exitosamente", Toast.LENGTH_SHORT).show()
                            editingDishObj = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("GUARDAR CAMBIOS", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// 1. DASHBOARD VIEW COMPOSABLE
@Composable
fun DashboardScreenView(
    dishes: List<Dish>,
    reservations: List<com.example.data.Reservation>,
    orders: List<com.example.data.DeliveryOrder>,
    usersCount: Int,
    couriersCount: Int,
    onNavigate: (AdminSubScreen) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Welcome and Brief
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = DarkWood,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "¡Bienvenido, Administrador!",
                        fontWeight = FontWeight.Bold,
                        color = AndeanGold,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Resumen general del restaurante, ventas, reservas y control de personal.",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
                Icon(
                    imageVector = Icons.Default.RestaurantMenu,
                    contentDescription = null,
                    tint = AndeanGold,
                    modifier = Modifier.size(40.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // High Level stats summary
        Text(
            text = "INDICADORES CLAVE",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark.copy(alpha = 0.6f),
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Stat 1: Total menu items
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onNavigate(AdminSubScreen.MENU) },
                colors = CardDefaults.cardColors(containerColor = WarmSand),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Icon(imageVector = Icons.Default.Restaurant, contentDescription = null, tint = AndeanGreen, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Platos del Menú", fontSize = 11.sp, color = TextDark.copy(alpha = 0.6f))
                    Text("${dishes.size} platos", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)
                }
            }

            // Stat 2: Active delivery orders
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onNavigate(AdminSubScreen.PEDIDOS_DELIVERY) },
                colors = CardDefaults.cardColors(containerColor = WarmSand),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Icon(imageVector = Icons.Default.LocalShipping, contentDescription = null, tint = AndeanTerracotta, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Pedidos Delivery", fontSize = 11.sp, color = TextDark.copy(alpha = 0.6f))
                    Text("${orders.size} órdenes", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)
                }
            }

            // Stat 3: Pending Reservations
            val pendingReservations = reservations.count { it.status == "Pendiente" }
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onNavigate(AdminSubScreen.RESERVAS) },
                colors = CardDefaults.cardColors(containerColor = WarmSand),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Icon(imageVector = Icons.Default.CalendarToday, contentDescription = null, tint = AndeanGold, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Reservas", fontSize = 11.sp, color = TextDark.copy(alpha = 0.6f))
                    Text("$pendingReservations pendientes", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Options Grid (MENÚ PRINCIPAL DE ADMINISTRACIÓN)
        Text(
            text = "MÓDULOS DE ADMINISTRACIÓN",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark.copy(alpha = 0.6f),
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        val menuItems = listOf(
            Triple(AdminSubScreen.RESERVAS, "Reservas", Pair("Ver y gestionar\nreservas", Icons.Default.CalendarMonth)),
            Triple(AdminSubScreen.PEDIDOS_DELIVERY, "Pedidos Delivery", Pair("Gestionar pedidos\ny estado", Icons.Default.LocalShipping)),
            Triple(AdminSubScreen.MENU, "Menú", Pair("Administrar platos\ny precios", Icons.Default.RestaurantMenu)),
            Triple(AdminSubScreen.USUARIOS, "Usuarios", Pair("Gestionar usuarios\ndel restaurante", Icons.Default.People)),
            Triple(AdminSubScreen.REPARTIDORES, "Repartidores", Pair("Ver y gestionar\nrepartidores", Icons.Default.DirectionsBike)),
            Triple(AdminSubScreen.REPORTES, "Reportes", Pair("Ver reportes\ny ventas", Icons.Default.BarChart)),
            Triple(AdminSubScreen.CONFIGURACION, "Configuración", Pair("Ajustes del\nsistema", Icons.Default.Settings)),
            Triple(AdminSubScreen.PERFIL, "Mi Perfil", Pair("Información del\nadministrador", Icons.Default.AccountCircle))
        )

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            for (i in menuItems.indices step 2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Left Column Item
                    val first = menuItems[i]
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(96.dp)
                            .clickable { onNavigate(first.first) },
                        colors = CardDefaults.cardColors(containerColor = SoftBone),
                        border = BorderStroke(1.dp, GrayBorder),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = AndeanGreen.copy(alpha = 0.12f),
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(imageVector = first.third.second, contentDescription = null, tint = AndeanGreen, modifier = Modifier.size(20.dp))
                                }
                            }
                            Column {
                                Text(text = first.second, fontWeight = FontWeight.Bold, color = TextDark, fontSize = 13.sp)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(text = first.third.first, fontSize = 10.sp, color = TextDark.copy(alpha = 0.6f), lineHeight = 12.sp, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }

                    // Right Column Item (if exist)
                    if (i + 1 < menuItems.size) {
                        val second = menuItems[i + 1]
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .height(96.dp)
                                .clickable { onNavigate(second.first) },
                            colors = CardDefaults.cardColors(containerColor = SoftBone),
                            border = BorderStroke(1.dp, GrayBorder),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = AndeanGreen.copy(alpha = 0.12f),
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(imageVector = second.third.second, contentDescription = null, tint = AndeanGreen, modifier = Modifier.size(20.dp))
                                    }
                                }
                                Column {
                                    Text(text = second.second, fontWeight = FontWeight.Bold, color = TextDark, fontSize = 13.sp)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(text = second.third.first, fontSize = 10.sp, color = TextDark.copy(alpha = 0.6f), lineHeight = 12.sp, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// 2. RESERVAS CONFIG COMPOSABLE
@Composable
fun ReservasScreenView(
    reservations: List<com.example.data.Reservation>,
    activeFilter: String,
    onFilterChanged: (String) -> Unit,
    onApproveClick: (com.example.data.Reservation) -> Unit,
    onRejectClick: (com.example.data.Reservation) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Back Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("res_back_btn")) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Atrás", tint = AndeanGreen)
            }
            Text("Gestión de Reservas", fontWeight = FontWeight.Bold, color = TextDark, fontSize = 20.sp)
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Filters scroll row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Todas", "Hoy", "Mañana", "Esta semana").forEach { filter ->
                Button(
                    onClick = { onFilterChanged(filter) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activeFilter == filter) AndeanGreen else WarmSand,
                        contentColor = if (activeFilter == filter) Color.White else TextDark
                    ),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(filter, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        val filteredReservations = when (activeFilter) {
            "Hoy" -> reservations.filter { it.date == "05/06/2026" }
            "Mañana" -> reservations.filter { it.date == "06/06/2026" }
            "Esta semana" -> reservations.filter { it.date.contains("2026") }
            else -> reservations
        }

        if (filteredReservations.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.EventBusy, contentDescription = null, modifier = Modifier.size(50.dp), tint = GrayBorder)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No hay reservas asociadas", color = TextDark.copy(alpha = 0.5f), fontSize = 14.sp)
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredReservations) { res ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SoftBone),
                        border = BorderStroke(1.dp, GrayBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.AccessTime, contentDescription = null, tint = AndeanGreen, modifier = Modifier.size(16.dp))
                                    Text(res.time, fontWeight = FontWeight.Bold, color = TextDark, fontSize = 14.sp)
                                    Text(res.date, fontSize = 11.sp, color = TextDark.copy(alpha = 0.5f))
                                }
                                // Status badge
                                val statusColor = when (res.status) {
                                    "Confirmada" -> AndeanGreen
                                    "Cancelada" -> AndeanTerracotta
                                    else -> AndeanGold
                                }
                                Surface(
                                    color = statusColor.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = res.status.uppercase(),
                                        color = statusColor,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(res.clientName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDark)
                            
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Text("Tel: ${res.clientPhone}", fontSize = 12.sp, color = TextDark.copy(alpha = 0.7f))
                                Text("Pers: ${res.guests}", fontSize = 12.sp, color = TextDark.copy(alpha = 0.7f))
                                if (res.tableNumber.isNotBlank()) {
                                    Text("Mesa: ${res.tableNumber}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AndeanGreen)
                                }
                            }

                            if (res.comments.isNotBlank()) {
                                Text(
                                    text = "Nota: \"${res.comments}\"",
                                    fontSize = 11.sp,
                                    color = TextDark.copy(alpha = 0.6f),
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }

                            if (res.status == "Pendiente") {
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onRejectClick(res) },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AndeanTerracotta),
                                        border = BorderStroke(1.dp, AndeanTerracotta.copy(alpha = 0.6f)),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Rechazar", fontSize = 12.sp)
                                    }
                                    Button(
                                        onClick = { onApproveClick(res) },
                                        colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen, contentColor = Color.White),
                                        modifier = Modifier.weight(1.5f)
                                    ) {
                                        Text("Confirmar y Asignar", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 3. DELIVERIES VIEW COMPOSABLE
@Composable
fun PedidosDeliveryScreenView(
    orders: List<com.example.data.DeliveryOrder>,
    activeFilter: String,
    onFilterChanged: (String) -> Unit,
    onStatusChanged: (Int, String) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Back Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("deliv_back_btn")) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Atrás", tint = AndeanGreen)
            }
            Text("Pedidos Delivery", fontWeight = FontWeight.Bold, color = TextDark, fontSize = 20.sp)
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Filters row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Todos", "Nuevos", "Preparando", "En Camino", "Entregado").forEach { filter ->
                val countText = when (filter) {
                    "Nuevos" -> " (${orders.count { it.status == "Preparando" }})"
                    "En Camino" -> " (${orders.count { it.status == "En Camino" }})"
                    else -> ""
                }
                Button(
                    onClick = { onFilterChanged(filter) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activeFilter == filter) AndeanTerracotta else WarmSand,
                        contentColor = if (activeFilter == filter) Color.White else TextDark
                    ),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "$filter$countText",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        val filteredOrders = when (activeFilter) {
            "Nuevos" -> orders.filter { it.status == "Preparando" }
            "Preparando" -> orders.filter { it.status == "Preparando" }
            "En Camino" -> orders.filter { it.status == "En Camino" }
            "Entregado" -> orders.filter { it.status == "Entregado" }
            else -> orders
        }

        if (filteredOrders.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.Inbox, contentDescription = null, modifier = Modifier.size(50.dp), tint = GrayBorder)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No hay pedidos para este filtro", color = TextDark.copy(alpha = 0.5f), fontSize = 14.sp)
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredOrders) { ord ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SoftBone),
                        border = BorderStroke(1.dp, GrayBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("#ARA-${ord.id}", fontWeight = FontWeight.Bold, color = AndeanGreen, fontSize = 15.sp)
                                
                                val badgeColor = when (ord.status) {
                                    "Preparando" -> AndeanGold
                                    "En Camino" -> AndeanTerracotta
                                    else -> AndeanGreen
                                }
                                Surface(
                                    color = badgeColor.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = ord.status.uppercase(),
                                        color = badgeColor,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(ord.clientName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
                            Text("Dir: ${ord.address}", fontSize = 12.sp, color = TextDark.copy(alpha = 0.7f))
                            Text("Items: ${ord.items}", fontSize = 12.sp, color = TextDark.copy(alpha = 0.7f))
                            
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Total: S/ ${String.format("%.2f", ord.total)}",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 15.sp,
                                    color = TextDark
                                )
                                Text("Hora: ${ord.orderTime}", fontSize = 11.sp, color = TextDark.copy(alpha = 0.5f))
                            }

                            // Interactive status change buttons row
                            Spacer(modifier = Modifier.height(12.dp))
                            Divider(color = GrayBorder, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("AVANZAR ESTADO:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextDark.copy(alpha = 0.5f))
                            Spacer(modifier = Modifier.height(6.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onStatusChanged(ord.id, "Preparando") },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (ord.status == "Preparando") AndeanGold else WarmSand,
                                        contentColor = if (ord.status == "Preparando") Color.White else TextDark
                                    ),
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(2.dp)
                                ) {
                                    Text("Preparando", fontSize = 10.sp)
                                }
                                Button(
                                    onClick = { onStatusChanged(ord.id, "En Camino") },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (ord.status == "En Camino") AndeanTerracotta else WarmSand,
                                        contentColor = if (ord.status == "En Camino") Color.White else TextDark
                                    ),
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(2.dp)
                                ) {
                                    Text("En Camino", fontSize = 10.sp)
                                }
                                Button(
                                    onClick = { onStatusChanged(ord.id, "Entregado") },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (ord.status == "Entregado") AndeanGreen else WarmSand,
                                        contentColor = if (ord.status == "Entregado") Color.White else TextDark
                                    ),
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(2.dp)
                                ) {
                                    Text("Entregado", fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 4. MENU SCREEN VIEW COMPOSABLE
@Composable
fun MenuScreenView(
    dishes: List<Dish>,
    activeFilter: String,
    onFilterChanged: (String) -> Unit,
    onAddNewClick: () -> Unit,
    onToggleAvailabilityClick: (Dish) -> Unit,
    onEditClick: (Dish) -> Unit,
    onDeleteClick: (Dish) -> Unit,
    formState: AdminFormUiState,
    onEvent: (RinconUiEvent) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Back Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("menu_back_btn")) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Atrás", tint = AndeanGreen)
                }
                Text("Gestión del Menú", fontWeight = FontWeight.Bold, color = TextDark, fontSize = 20.sp)
            }
            
            // Add custom Button (+)
            FloatingActionButton(
                onClick = onAddNewClick,
                containerColor = AndeanGreen,
                contentColor = Color.White,
                modifier = Modifier
                    .size(40.dp)
                    .testTag("admin_open_add_dish_btn")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Añadir", modifier = Modifier.size(20.dp))
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Categories Select Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("Platos principales", "Entradas", "Bebidas", "Postres").forEach { c ->
                val codeMatch = when (c) {
                    "Platos principales" -> "Sopas/Segundos"
                    else -> c
                }
                Button(
                    onClick = { onFilterChanged(c) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activeFilter == c) AndeanGreen else WarmSand,
                        contentColor = if (activeFilter == c) Color.White else TextDark
                    ),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (c == "Platos principales") "Principales" else c,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        val mappedCategory = when (activeFilter) {
            "Platos principales" -> "Sopas/Segundos"
            else -> activeFilter
        }

        val filteredDishes = dishes.filter { it.category == mappedCategory }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredDishes) { dish ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = SoftBone),
                    border = BorderStroke(1.dp, GrayBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Left placeholder / avatar icon
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = WarmSand,
                            modifier = Modifier.size(50.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = dish.name.take(1).uppercase(),
                                    fontWeight = FontWeight.Black,
                                    color = AndeanGreen,
                                    fontSize = 20.sp
                                )
                            }
                        }

                        // Text Descriptions
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = dish.name,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark,
                                    fontSize = 14.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "S/ ${String.format("%.2f", dish.price)}",
                                    fontWeight = FontWeight.Black,
                                    color = AndeanGreen,
                                    fontSize = 14.sp
                                )
                            }
                            Text(
                                text = dish.description,
                                fontSize = 11.sp,
                                color = TextDark.copy(alpha = 0.6f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Availability button switcher
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable { onToggleAvailabilityClick(dish) },
                                    color = if (dish.isAvailable) AndeanGreen.copy(alpha = 0.12f) else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.12f)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = if (dish.isAvailable) AndeanGreen else Color.Red,
                                            modifier = Modifier.size(6.dp)
                                        ) {}
                                        Text(
                                            text = if (dish.isAvailable) "Disponible" else "No disponible",
                                            fontWeight = FontWeight.Bold,
                                            color = if (dish.isAvailable) AndeanGreen else Color.Red,
                                            fontSize = 9.sp
                                        )
                                    }
                                }

                                // Interactive edit and trash bin icons
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    IconButton(
                                        onClick = { onEditClick(dish) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Editar", tint = TextDark.copy(alpha = 0.6f), modifier = Modifier.size(16.dp))
                                    }
                                    IconButton(
                                        onClick = { onDeleteClick(dish) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Eliminar", tint = AndeanTerracotta, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 5. USUARIOS TABLE VIEW COMPOSABLE
@Composable
fun UsuariosScreenView(
    users: List<AdminUser>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onUserClick: (AdminUser) -> Unit,
    onAddNewClick: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Back Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Atrás", tint = AndeanGreen)
                }
                Text("Gestión de Usuarios", fontWeight = FontWeight.Bold, color = TextDark, fontSize = 20.sp)
            }
            
            FloatingActionButton(
                onClick = onAddNewClick,
                containerColor = AndeanGreen,
                contentColor = Color.White,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Añadir")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Search Bar field
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Buscar usuario...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextDark.copy(alpha = 0.4f)) },
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AndeanGreen),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(14.dp))

        val filteredUsers = users.filter { 
            it.name.contains(searchQuery, ignoreCase = true) || it.email.contains(searchQuery, ignoreCase = true)
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredUsers) { usr ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onUserClick(usr) },
                    colors = CardDefaults.cardColors(containerColor = SoftBone),
                    border = BorderStroke(1.dp, GrayBorder),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // User Avatar
                        Surface(
                            shape = CircleShape,
                            color = if (usr.role == "Administrador") AndeanGold else if (usr.role == "Recepción") AndeanGreen else AndeanTerracotta,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = usr.name.take(1).uppercase(),
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 18.sp
                                )
                            }
                        }

                        // Metadata
                        Column(modifier = Modifier.weight(1f)) {
                            Text(usr.name, fontWeight = FontWeight.Bold, color = TextDark, fontSize = 14.sp)
                            Text(usr.email, fontSize = 12.sp, color = TextDark.copy(alpha = 0.6f))
                            
                            Row(
                                modifier = Modifier.padding(top = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = WarmSand,
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(usr.role, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), color = TextDark)
                                }
                                
                                val statColor = if (usr.status == "Activo") AndeanGreen else Color.Gray
                                Surface(
                                    color = statColor.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(usr.status, fontSize = 9.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), color = statColor)
                                }
                            }
                        }

                        Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = GrayBorder)
                    }
                }
            }
        }
    }
}

// 6. DETALLE USUARIO VIEW COMPOSABLE
@Composable
fun DetalleUsuarioView(
    user: AdminUser,
    onEditClick: () -> Unit,
    onEliminarClick: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Top row
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Atrás", tint = AndeanGreen)
            }
            Text("Detalle de usuario", fontWeight = FontWeight.Bold, color = TextDark, fontSize = 20.sp)
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Visual header
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SoftBone),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, GrayBorder)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = AndeanGreen,
                    modifier = Modifier.size(80.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(user.name.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Black, fontSize = 34.sp)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))

                Text(user.name, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextDark)
                Spacer(modifier = Modifier.height(2.dp))
                Surface(
                    color = AndeanGold.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(user.role, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = AndeanGold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
                Spacer(modifier = Modifier.height(4.dp))
                
                val statBrushColor = if (user.status == "Activo") AndeanGreen else Color.Gray
                Surface(
                    color = statBrushColor.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(user.status, fontWeight = FontWeight.Black, fontSize = 11.sp, color = statBrushColor, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }

                Spacer(modifier = Modifier.height(20.dp))
                Divider(color = GrayBorder)
                Spacer(modifier = Modifier.height(14.dp))

                // Metadata list
                DetailRowItem(label = "Correo electrónico", value = user.email, icon = Icons.Outlined.Email)
                DetailRowItem(label = "Teléfono de contacto", value = user.phone, icon = Icons.Outlined.Phone)
                DetailRowItem(label = "Fecha de registro", value = user.registrationDate, icon = Icons.Outlined.CalendarToday)
                DetailRowItem(label = "Último acceso", value = user.lastAccess, icon = Icons.Outlined.AccessTime)

                Spacer(modifier = Modifier.height(24.dp))

                // Action buttons
                Button(
                    onClick = onEditClick,
                    colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Editar usuario")
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onEliminarClick,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AndeanTerracotta),
                    border = BorderStroke(1.dp, AndeanTerracotta.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Eliminar usuario")
                }
            }
        }
    }
}

// Sub helper component for info rows
@Composable
fun DetailRowItem(label: String, value: String, icon: ImageVector) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = AndeanGreen, modifier = Modifier.size(18.dp))
        Column {
            Text(text = label, fontSize = 10.sp, color = TextDark.copy(alpha = 0.5f))
            Text(text = value, fontSize = 13.sp, color = TextDark, fontWeight = FontWeight.SemiBold)
        }
    }
}

// 7. AÑADIR NUEVO USUARIO FORM COMPOSABLE
@Composable
fun AñadirNuevoUsuarioView(
    name: String,
    onNameChange: (String) -> Unit,
    email: String,
    onEmailChange: (String) -> Unit,
    phone: String,
    onPhoneChange: (String) -> Unit,
    role: String,
    onRoleChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    isRoleMenuExpanded: Boolean,
    onToggleRoleMenu: (Boolean) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onCancel) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Atrás", tint = AndeanGreen)
            }
            Text("Nuevo usuario", fontWeight = FontWeight.Bold, color = TextDark, fontSize = 20.sp)
        }

        Spacer(modifier = Modifier.height(14.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = SoftBone),
            border = BorderStroke(1.dp, GrayBorder),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                
                // Name
                Text("Nombre completo", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextDark)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = onNameChange,
                    placeholder = { Text("Ej: Juan Carlos Pérez") },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AndeanGreen),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Email
                Text("Correo electrónico", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextDark)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = onEmailChange,
                    placeholder = { Text("Ej: repartidor3@rinconandino.com") },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AndeanGreen),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Phone
                Text("Teléfono", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextDark)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = onPhoneChange,
                    placeholder = { Text("Ej: 987 654 321") },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AndeanGreen),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Role Dropdown Selector
                Text("Rol", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextDark)
                Spacer(modifier = Modifier.height(4.dp))
                
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = role,
                        onValueChange = {},
                        readOnly = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AndeanGreen),
                        trailingIcon = {
                            IconButton(onClick = { onToggleRoleMenu(!isRoleMenuExpanded) }) {
                                Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleRoleMenu(!isRoleMenuExpanded) }
                    )
                    
                    DropdownMenu(
                        expanded = isRoleMenuExpanded,
                        onDismissRequest = { onToggleRoleMenu(false) },
                        modifier = Modifier.fillMaxWidth(0.85f)
                    ) {
                        listOf("Administrador", "Recepción", "Repartidor").forEach { r ->
                            DropdownMenuItem(
                                text = { Text(r) },
                                onClick = {
                                    onRoleChange(r)
                                    onToggleRoleMenu(false)
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                // Password
                Text("Contraseña", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextDark)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = onPasswordChange,
                    placeholder = { Text("Mínimo 6 caracteres") },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AndeanGreen),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onSave,
                    colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Guardar usuario", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// 8. EDITAR USUARIO COMPOSABLE
@Composable
fun EditarUsuarioView(
    originUser: AdminUser,
    name: String,
    onNameChange: (String) -> Unit,
    email: String,
    onEmailChange: (String) -> Unit,
    phone: String,
    onPhoneChange: (String) -> Unit,
    role: String,
    onRoleChange: (String) -> Unit,
    status: String,
    onStatusChange: (String) -> Unit,
    isRoleMenuExpanded: Boolean,
    onToggleRoleMenu: (Boolean) -> Unit,
    isStatusMenuExpanded: Boolean,
    onToggleStatusMenu: (Boolean) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onCancel) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Atrás", tint = AndeanGreen)
            }
            Text("Editar usuario", fontWeight = FontWeight.Bold, color = TextDark, fontSize = 20.sp)
        }

        Spacer(modifier = Modifier.height(14.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = SoftBone),
            border = BorderStroke(1.dp, GrayBorder),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                
                // Name
                Text("Nombre completo", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextDark)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = onNameChange,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AndeanGreen),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Email
                Text("Correo electrónico", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextDark)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = onEmailChange,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AndeanGreen),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Phone
                Text("Teléfono", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextDark)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = onPhoneChange,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AndeanGreen),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Role Selectors
                Text("Rol", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextDark)
                Spacer(modifier = Modifier.height(4.dp))
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = role,
                        onValueChange = {},
                        readOnly = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AndeanGreen),
                        trailingIcon = {
                            IconButton(onClick = { onToggleRoleMenu(!isRoleMenuExpanded) }) {
                                Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleRoleMenu(!isRoleMenuExpanded) }
                    )
                    
                    DropdownMenu(
                        expanded = isRoleMenuExpanded,
                        onDismissRequest = { onToggleRoleMenu(false) }
                    ) {
                        listOf("Administrador", "Recepción", "Repartidor").forEach { r ->
                            DropdownMenuItem(
                                text = { Text(r) },
                                onClick = {
                                    onRoleChange(r)
                                    onToggleRoleMenu(false)
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                // Status selectors
                Text("Estado", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextDark)
                Spacer(modifier = Modifier.height(4.dp))
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = status,
                        onValueChange = {},
                        readOnly = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AndeanGreen),
                        trailingIcon = {
                            IconButton(onClick = { onToggleStatusMenu(!isStatusMenuExpanded) }) {
                                Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleStatusMenu(!isStatusMenuExpanded) }
                    )
                    
                    DropdownMenu(
                        expanded = isStatusMenuExpanded,
                        onDismissRequest = { onToggleStatusMenu(false) }
                    ) {
                        listOf("Activo", "Inactivo").forEach { s ->
                            DropdownMenuItem(
                                text = { Text(s) },
                                onClick = {
                                    onStatusChange(s)
                                    onToggleStatusMenu(false)
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onSave,
                    colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Guardar cambios", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AndeanTerracotta),
                    border = BorderStroke(1.dp, AndeanTerracotta.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Eliminar usuario")
                }
            }
        }
    }
}

// 9. REPARTIDORES LIST COMPOSABLE
@Composable
fun RepartidoresScreenView(
    users: List<AdminUser>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onUserClick: (AdminUser) -> Unit,
    onAddNewClick: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val couriers = users.filter { it.role == "Repartidor" }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Back Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Atrás", tint = AndeanGreen)
                }
                Text("Repartidores Cobertura", fontWeight = FontWeight.Bold, color = TextDark, fontSize = 18.sp)
            }
            
            FloatingActionButton(
                onClick = onAddNewClick,
                containerColor = AndeanGreen,
                contentColor = Color.White,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Añadir")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Buscar repartidor...") },
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AndeanGreen),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextDark.copy(alpha = 0.4f)) }
        )

        Spacer(modifier = Modifier.height(14.dp))

        val filteredCouriers = couriers.filter {
            it.name.contains(searchQuery, ignoreCase = true)
        }

        if (filteredCouriers.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No hay repartidores en servicio.", color = TextDark.copy(alpha = 0.5f))
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredCouriers) { cr ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onUserClick(cr) },
                        colors = CardDefaults.cardColors(containerColor = SoftBone),
                        border = BorderStroke(1.dp, GrayBorder),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = AndeanTerracotta,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(imageVector = Icons.Default.DirectionsBike, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(cr.name, fontWeight = FontWeight.Bold, color = TextDark, fontSize = 14.sp)
                                Text("Cel: ${cr.phone}", fontSize = 12.sp, color = TextDark.copy(alpha = 0.6f))
                                
                                val badgeColor = if (cr.status == "Activo") AndeanGreen else Color.Gray
                                Surface(
                                    color = badgeColor.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    Text(
                                        text = cr.status,
                                        color = badgeColor,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                IconButton(onClick = {
                                    Toast.makeText(context, "Llamando al repartidor ${cr.name} al ${cr.phone}", Toast.LENGTH_SHORT).show()
                                    try {
                                        val intent = android.content.Intent(android.content.Intent.ACTION_DIAL).apply {
                                            data = android.net.Uri.parse("tel:${cr.phone}")
                                        }
                                        context.startActivity(intent)
                                    } catch (e: Exception) {}
                                }) {
                                    Icon(imageVector = Icons.Default.Phone, contentDescription = "Llamar", tint = AndeanGreen)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 10. REPORTES COMPONENT VISUALIZER
@Composable
fun ReportesScreenView(
    dishes: List<Dish>,
    orders: List<com.example.data.DeliveryOrder>,
    reservations: List<com.example.data.Reservation>,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Atrás", tint = AndeanGreen)
            }
            Text("Reportes y Estadísticas", fontWeight = FontWeight.Bold, color = TextDark, fontSize = 20.sp)
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Finance indicators row
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkWood),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("BALANCE FINANCIERO ESTIMADO (HOY)", color = AndeanGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                val totalSales = orders.sumOf { it.total } + (reservations.count { it.status == "Confirmada" } * 45.0) // Mock reservation base basket S/ 45.00
                Text("S/ " + String.format("%.2f", totalSales), fontWeight = FontWeight.Black, color = Color.White, fontSize = 28.sp)
                
                Spacer(modifier = Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Ventas por Delivery", fontSize = 10.sp, color = Color.White.copy(alpha = 0.6f))
                        Text("S/ " + String.format("%.2f", orders.sumOf { it.total }), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Column {
                        Text("Estimado de Salón", fontSize = 10.sp, color = Color.White.copy(alpha = 0.6f))
                        Text("S/ " + String.format("%.2f", reservations.count { it.status == "Confirmada" } * 45.0), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Column {
                        Text("Crecimiento", fontSize = 10.sp, color = Color.White.copy(alpha = 0.6f))
                        Text("+12.4% vs ayer", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = AndeanGold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Peak Period custom representation (horizontal bar metric)
        Text("PERÍODOS DE MÁXIMA AFLUENCIA (SALÓN Y DELIVERY)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextDark.copy(alpha = 0.5f))
        Spacer(modifier = Modifier.height(10.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = SoftBone),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, GrayBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Period 1
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Almuerzo (12:00 PM - 03:00 PM)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
                        Text("85% Afluencia", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AndeanGreen)
                    }
                    LinearProgressIndicator(progress = 0.85f, modifier = Modifier.fillMaxWidth().padding(top = 4.dp).height(8.dp).clip(RoundedCornerShape(4.dp)), color = AndeanGreen, trackColor = GrayBorder)
                }
                
                // Period 2
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Tarde Chill (04:00 PM - 06:00 PM)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
                        Text("35% Afluencia", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    }
                    LinearProgressIndicator(progress = 0.35f, modifier = Modifier.fillMaxWidth().padding(top = 4.dp).height(8.dp).clip(RoundedCornerShape(4.dp)), color = Color.Gray, trackColor = GrayBorder)
                }

                // Period 3
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Cena Temprana (07:00 PM - 10:00 PM)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
                        Text("95% Afluencia (Pico)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AndeanTerracotta)
                    }
                    LinearProgressIndicator(progress = 0.95f, modifier = Modifier.fillMaxWidth().padding(top = 4.dp).height(8.dp).clip(RoundedCornerShape(4.dp)), color = AndeanTerracotta, trackColor = GrayBorder)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Pie distribution of dishes (Simulated categories)
        Text("DISTRIBUCIÓN DE PLATOS SOLICITADOS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextDark.copy(alpha = 0.5f))
        Spacer(modifier = Modifier.height(10.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = SoftBone),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, GrayBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(
                    Triple("Platos Principales (Pachamanca, Lomo, Ají)", "45%", AndeanGreen),
                    Triple("Entradas (Sopa quinua, Ceviche trucha)", "25%", AndeanGold),
                    Triple("Bebidas (Chicha morada, Mate de coca)", "18%", AndeanTerracotta),
                    Triple("Postres (Queso helado, Pastel choclo)", "12%", DarkWood)
                ).forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(shape = CircleShape, color = item.third, modifier = Modifier.size(10.dp)) {}
                            Text(item.first, fontSize = 12.sp, color = TextDark, fontWeight = FontWeight.Medium)
                        }
                        Text(item.second, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextDark)
                    }
                    Divider(color = GrayBorder.copy(alpha = 0.4f))
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

// 11. AJUSTES DE SISTEMA COMPOSABLE
@Composable
fun ConfiguracionScreenView(
    restaurantName: String,
    onRestaurantNameChange: (String) -> Unit,
    bluetoothPrinter: String,
    onBluetoothPrinterChange: (String) -> Unit,
    autoConfirm: Boolean,
    onAutoConfirmChange: (Boolean) -> Unit,
    notifyOrders: Boolean,
    onNotifyOrdersChange: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Atrás", tint = AndeanGreen)
            }
            Text("Configuración", fontWeight = FontWeight.Bold, color = TextDark, fontSize = 20.sp)
        }

        Spacer(modifier = Modifier.height(14.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = SoftBone),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, GrayBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("AJUSTES DE LA MARCA", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextDark.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(10.dp))

                Text("Nombre comercial del restaurante:", fontSize = 12.sp, color = TextDark)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = restaurantName,
                    onValueChange = onRestaurantNameChange,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AndeanGreen)
                )

                Spacer(modifier = Modifier.height(20.dp))
                Divider(color = GrayBorder)
                Spacer(modifier = Modifier.height(20.dp))

                Text("IMPRESORA DE BOLETAS (BLUETOOTH)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextDark.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(10.dp))

                Text("Dispositivo asignado:", fontSize = 12.sp, color = TextDark)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = bluetoothPrinter,
                    onValueChange = onBluetoothPrinterChange,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AndeanGreen),
                    trailingIcon = {
                        IconButton(onClick = { Toast.makeText(context, "Buscando dispositivos térmicos...", Toast.LENGTH_SHORT).show() }) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = "Sincronizar", tint = AndeanGreen)
                        }
                    }
                )

                Spacer(modifier = Modifier.height(20.dp))
                Divider(color = GrayBorder)
                Spacer(modifier = Modifier.height(20.dp))

                Text("AUTOMATIZACIÓN & NOTIFICACIONES", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextDark.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Auto-confirmar reservas", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextDark)
                        Text("Aprobar de manera directa si la mesa está vacía.", fontSize = 11.sp, color = TextDark.copy(alpha = 0.6f))
                    }
                    Switch(checked = autoConfirm, onCheckedChange = onAutoConfirmChange, colors = SwitchDefaults.colors(checkedThumbColor = AndeanGreen, checkedTrackColor = AndeanGreen.copy(alpha = 0.5f)))
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Notificación push de pedidos", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextDark)
                        Text("Avisar al administrador al recibir órdenes nuevas.", fontSize = 11.sp, color = TextDark.copy(alpha = 0.6f))
                    }
                    Switch(checked = notifyOrders, onCheckedChange = onNotifyOrdersChange, colors = SwitchDefaults.colors(checkedThumbColor = AndeanGreen, checkedTrackColor = AndeanGreen.copy(alpha = 0.5f)))
                }

                Spacer(modifier = Modifier.height(30.dp))
                Button(
                    onClick = {
                        Toast.makeText(context, "Ajustes de sistema guardados correctamente!", Toast.LENGTH_SHORT).show()
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("GUARDAR AJUSTES DE CONFIGURACIÓN", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// 12. PERFIL ADMINISTRADOR COMPOSABLE
@Composable
fun PerfilScreenView(
    onLogout: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Atrás", tint = AndeanGreen)
            }
            Text("Mi perfil", fontWeight = FontWeight.Bold, color = TextDark, fontSize = 20.sp)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                shape = CircleShape,
                color = WarmSand,
                modifier = Modifier.size(90.dp),
                border = BorderStroke(2.dp, AndeanGold)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("A", color = AndeanGreen, fontWeight = FontWeight.Black, fontSize = 38.sp)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text("Juan Carlos Pérez", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextDark)
            Text("admin@rinconandino.com", fontSize = 12.sp, color = TextDark.copy(alpha = 0.6f))

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = SoftBone),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, GrayBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    listOf(
                        Pair("Información personal", Icons.Outlined.Person),
                        Pair("Cambiar contraseña", Icons.Outlined.Lock),
                        Pair("Notificaciones", Icons.Outlined.Notifications),
                        Pair("Configuración de cuenta", Icons.Outlined.Settings),
                    ).forEach { action ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { Toast.makeText(context, "Abriendo: ${action.first}", Toast.LENGTH_SHORT).show() }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(imageVector = action.second, contentDescription = null, tint = AndeanGreen, modifier = Modifier.size(20.dp))
                                Text(action.first, fontSize = 14.sp, color = TextDark, fontWeight = FontWeight.Medium)
                            }
                            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = GrayBorder)
                        }
                        Divider(color = GrayBorder.copy(alpha = 0.5f))
                    }

                    // Logout trigger
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onLogout() }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(imageVector = Icons.Default.ExitToApp, contentDescription = null, tint = AndeanTerracotta, modifier = Modifier.size(20.dp))
                            Text("Cerrar sesión", fontSize = 14.sp, color = AndeanTerracotta, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: androidx.compose.ui.text.TextStyle = androidx.compose.material3.LocalTextStyle.current.copy(color = Color.Black),
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    prefix: @Composable (() -> Unit)? = null,
    suffix: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    visualTransformation: androidx.compose.ui.text.input.VisualTransformation = androidx.compose.ui.text.input.VisualTransformation.None,
    keyboardOptions: androidx.compose.foundation.text.KeyboardOptions = androidx.compose.foundation.text.KeyboardOptions.Default,
    keyboardActions: androidx.compose.foundation.text.KeyboardActions = androidx.compose.foundation.text.KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    interactionSource: androidx.compose.foundation.interaction.MutableInteractionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
    shape: androidx.compose.ui.graphics.Shape = androidx.compose.material3.OutlinedTextFieldDefaults.shape,
    colors: androidx.compose.material3.TextFieldColors = androidx.compose.material3.OutlinedTextFieldDefaults.colors()
) {
    androidx.compose.material3.OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        textStyle = textStyle,
        label = label,
        placeholder = placeholder,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        prefix = prefix,
        suffix = suffix,
        supportingText = supportingText,
        isError = isError,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        interactionSource = interactionSource,
        shape = shape,
        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black,
            focusedBorderColor = AndeanGreen,
            cursorColor = Color.Black,
            focusedContainerColor = SoftBone,
            unfocusedContainerColor = SoftBone,
            unfocusedLabelColor = Color.Black.copy(alpha = 0.6f),
            unfocusedBorderColor = Color.Black.copy(alpha = 0.4f)
        )
    )
}

