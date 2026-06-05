package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.DeliveryOrder
import com.example.ui.theme.*

enum class DeliveryTab {
    INICIO,
    ENTREGAS,
    MAPA,
    GANANCIAS,
    PERFIL
}

enum class DeliveryDetailSubScreen {
    NONE,
    DETALLE,
    NAVEGACION,
    LLEGADA_DESTINO,
    REPORTAR_PROBLEMA,
    COMPLETAR_FOTO,
    ENTREGA_COMPLETADA,
    SOPORTE_AYUDA
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeliveryScreen(
    orders: List<DeliveryOrder>,
    onUpdateStatus: (Int, String) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current

    // State Variables
    var activeTab by remember { mutableStateOf(DeliveryTab.INICIO) }
    var activeSubScreen by remember { mutableStateOf(DeliveryDetailSubScreen.NONE) }
    var selectedOrderForDetail by remember { mutableStateOf<DeliveryOrder?>(null) }
    var isOnline by remember { mutableStateOf(true) }

    // Navigation Stack for Subscrees
    val subScreenHistory = remember { mutableStateListOf<DeliveryDetailSubScreen>() }
    fun navigateToSubSection(sub: DeliveryDetailSubScreen) {
        subScreenHistory.add(activeSubScreen)
        activeSubScreen = sub
    }
    fun navigateBackSub() {
        if (subScreenHistory.isNotEmpty()) {
            activeSubScreen = subScreenHistory.removeAt(subScreenHistory.size - 1)
        } else {
            activeSubScreen = DeliveryDetailSubScreen.NONE
            selectedOrderForDetail = null
        }
    }

    // Interactive States for Sub-flows
    var selectedProblemProblemType by remember { mutableStateOf("Cliente no responde") }
    var problemDescriptionInput by remember { mutableStateOf("") }
    var pathProgressAnimationState by remember { mutableStateOf(0f) }
    var hasSimulatedPhotoCaptured by remember { mutableStateOf(false) }
    var customerRatingSelection by remember { mutableStateOf(5) }
    
    // Earnings history pre-seeded details
    var earningsFilterState by remember { mutableStateOf("Hoy") } // "Hoy", "Semana", "Mes"

    // Help options subview helper
    var isSoporteActiveInProfile by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            if (activeSubScreen != DeliveryDetailSubScreen.NAVEGACION) {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (isOnline) AndeanGreen else GrayBorder,
                                modifier = Modifier.size(30.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Motorcycle,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "RINCÓN ANDINO • REPARTIDOR",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = if (isOnline) "En servicio • Recibiendo pedidos" else "Fuera de servicio",
                                    fontSize = 11.sp,
                                    color = if (isOnline) AndeanGold else Color.White.copy(alpha = 0.6f)
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = onLogout,
                            modifier = Modifier.testTag("delivery_logout_top_nav")
                        ) {
                            Icon(imageVector = Icons.Default.ExitToApp, contentDescription = "Salir", tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkWood)
                )
            }
        },
        bottomBar = {
            if (activeSubScreen == DeliveryDetailSubScreen.NONE || activeSubScreen == DeliveryDetailSubScreen.ENTREGA_COMPLETADA) {
                NavigationBar(
                    containerColor = DarkWood,
                    contentColor = Color.White,
                    tonalElevation = 8.dp,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    NavigationBarItem(
                        selected = activeTab == DeliveryTab.INICIO,
                        onClick = { activeTab = DeliveryTab.INICIO },
                        icon = { Icon(Icons.Default.Home, contentDescription = null, tint = if (activeTab == DeliveryTab.INICIO) AndeanGold else Color.White.copy(alpha = 0.7f)) },
                        label = { Text("Inicio", color = Color.White, fontSize = 11.sp) }
                    )
                    NavigationBarItem(
                        selected = activeTab == DeliveryTab.ENTREGAS,
                        onClick = { activeTab = DeliveryTab.ENTREGAS },
                        icon = { Icon(Icons.Default.LocalShipping, contentDescription = null, tint = if (activeTab == DeliveryTab.ENTREGAS) AndeanGold else Color.White.copy(alpha = 0.7f)) },
                        label = { Text("Entregas", color = Color.White, fontSize = 11.sp) }
                    )
                    NavigationBarItem(
                        selected = activeTab == DeliveryTab.MAPA,
                        onClick = { activeTab = DeliveryTab.MAPA },
                        icon = { Icon(Icons.Default.Map, contentDescription = null, tint = if (activeTab == DeliveryTab.MAPA) AndeanGold else Color.White.copy(alpha = 0.7f)) },
                        label = { Text("Mapa", color = Color.White, fontSize = 11.sp) }
                    )
                    NavigationBarItem(
                        selected = activeTab == DeliveryTab.GANANCIAS,
                        onClick = { activeTab = DeliveryTab.GANANCIAS },
                        icon = { Icon(Icons.Default.Payments, contentDescription = null, tint = if (activeTab == DeliveryTab.GANANCIAS) AndeanGold else Color.White.copy(alpha = 0.7f)) },
                        label = { Text("Ganancias", color = Color.White, fontSize = 11.sp) }
                    )
                    NavigationBarItem(
                        selected = activeTab == DeliveryTab.PERFIL,
                        onClick = { activeTab = DeliveryTab.PERFIL },
                        icon = { Icon(Icons.Default.Person, contentDescription = null, tint = if (activeTab == DeliveryTab.PERFIL) AndeanGold else Color.White.copy(alpha = 0.7f)) },
                        label = { Text("Perfil", color = Color.White, fontSize = 11.sp) }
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
            AnimatedContent(
                targetState = activeSubScreen,
                transitionSpec = {
                    slideInHorizontally { width -> width } togetherWith slideOutHorizontally { width -> -width }
                },
                label = "delivery_subscreen_navigation"
            ) { subScreen ->
                if (subScreen != DeliveryDetailSubScreen.NONE) {
                    when (subScreen) {
                        DeliveryDetailSubScreen.DETALLE -> {
                            selectedOrderForDetail?.let { currentOrder ->
                                DetalleEntregaSubView(
                                    order = currentOrder,
                                    onBack = { navigateBackSub() },
                                    onStartNav = { 
                                        navigateToSubSection(DeliveryDetailSubScreen.NAVEGACION)
                                        Toast.makeText(context, "Iniciando guiado GPS...", Toast.LENGTH_SHORT).show()
                                    },
                                    onArriveClick = { navigateToSubSection(DeliveryDetailSubScreen.LLEGADA_DESTINO) }
                                )
                            }
                        }
                        DeliveryDetailSubScreen.NAVEGACION -> {
                            selectedOrderForDetail?.let { currentOrder ->
                                NavegacionGpsSubView(
                                    order = currentOrder,
                                    onBack = { navigateBackSub() },
                                    onArriveClick = { navigateToSubSection(DeliveryDetailSubScreen.LLEGADA_DESTINO) }
                                )
                            }
                        }
                        DeliveryDetailSubScreen.LLEGADA_DESTINO -> {
                            selectedOrderForDetail?.let { currentOrder ->
                                LlegadaDestinoSubView(
                                    order = currentOrder,
                                    onBack = { navigateBackSub() },
                                    onConfirmArrived = { 
                                        hasSimulatedPhotoCaptured = false
                                        navigateToSubSection(DeliveryDetailSubScreen.COMPLETAR_FOTO)
                                    },
                                    onReportProblem = { 
                                        selectedProblemProblemType = "Cliente no responde"
                                        problemDescriptionInput = ""
                                        navigateToSubSection(DeliveryDetailSubScreen.REPORTAR_PROBLEMA)
                                    }
                                )
                            }
                        }
                        DeliveryDetailSubScreen.REPORTAR_PROBLEMA -> {
                            selectedOrderForDetail?.let { currentOrder ->
                                ReportarProblemaSubView(
                                    order = currentOrder,
                                    selectedType = selectedProblemProblemType,
                                    onTypeChanged = { selectedProblemProblemType = it },
                                    description = problemDescriptionInput,
                                    onDescriptionChanged = { problemDescriptionInput = it },
                                    onBack = { navigateBackSub() },
                                    onSubmitReport = {
                                        Toast.makeText(context, "Reporte enviado exitosamente. Soporte revisará el caso.", Toast.LENGTH_LONG).show()
                                        // Reset
                                        activeSubScreen = DeliveryDetailSubScreen.NONE
                                        selectedOrderForDetail = null
                                        subScreenHistory.clear()
                                    }
                                )
                            }
                        }
                        DeliveryDetailSubScreen.COMPLETAR_FOTO -> {
                            selectedOrderForDetail?.let { currentOrder ->
                                CompletarEntregaFotoSubView(
                                    order = currentOrder,
                                    photoCaptured = hasSimulatedPhotoCaptured,
                                    onTakePhoto = { hasSimulatedPhotoCaptured = true },
                                    onBack = { navigateBackSub() },
                                    onConfirm = {
                                        // Actualizar estado del pedido a Entregado en el repositorio!
                                        onUpdateStatus(currentOrder.id, "Entregado")
                                        customerRatingSelection = 5
                                        navigateToSubSection(DeliveryDetailSubScreen.ENTREGA_COMPLETADA)
                                    }
                                )
                            }
                        }
                        DeliveryDetailSubScreen.ENTREGA_COMPLETADA -> {
                            selectedOrderForDetail?.let { currentOrder ->
                                EntregaCompletadaSubView(
                                    order = currentOrder,
                                    rating = customerRatingSelection,
                                    onRatingChanged = { customerRatingSelection = it },
                                    onContinue = {
                                        // Clear flow states
                                        activeSubScreen = DeliveryDetailSubScreen.NONE
                                        selectedOrderForDetail = null
                                        subScreenHistory.clear()
                                        activeTab = DeliveryTab.INICIO
                                    }
                                )
                            }
                        }
                        DeliveryDetailSubScreen.SOPORTE_AYUDA -> {
                            SoporteAyudaSubView(
                                onBack = { navigateBackSub() }
                            )
                        }
                        else -> {}
                    }
                } else {
                    // TAB SELECTOR VIEWS
                    when (activeTab) {
                        DeliveryTab.INICIO -> {
                            DashboardInicioTabView(
                                orders = orders,
                                isOnline = isOnline,
                                onOnlineToggle = { isOnline = it },
                                onCardClick = { order ->
                                    selectedOrderForDetail = order
                                    navigateToSubSection(DeliveryDetailSubScreen.DETALLE)
                                },
                                onVerTodasClick = {
                                    activeTab = DeliveryTab.ENTREGAS
                                }
                            )
                        }
                        DeliveryTab.ENTREGAS -> {
                            EntregasListTabView(
                                orders = orders,
                                onCardClick = { order ->
                                    selectedOrderForDetail = order
                                    navigateToSubSection(DeliveryDetailSubScreen.DETALLE)
                                }
                            )
                        }
                        DeliveryTab.MAPA -> {
                            EstadoConexionTabView(
                                isOnline = isOnline,
                                orders = orders,
                                onUpdateLocation = {
                                    Toast.makeText(context, "Ubicación GPS sincronizada correctamente", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                        DeliveryTab.GANANCIAS -> {
                            GananciasTabView(
                                orders = orders,
                                filterState = earningsFilterState,
                                onFilterChange = { earningsFilterState = it }
                            )
                        }
                        DeliveryTab.PERFIL -> {
                            if (isSoporteActiveInProfile) {
                                SoporteAyudaSubView(
                                    onBack = { isSoporteActiveInProfile = false }
                                )
                            } else {
                                PerfilRepartidorTabView(
                                    isOnline = isOnline,
                                    onOnlineToggle = { isOnline = it },
                                    onSoporteClick = { isSoporteActiveInProfile = true },
                                    onLogout = onLogout
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 1. DASHBOARD INICIO TAB VIEW
// ==========================================
@Composable
fun DashboardInicioTabView(
    orders: List<DeliveryOrder>,
    isOnline: Boolean,
    onOnlineToggle: (Boolean) -> Unit,
    onCardClick: (DeliveryOrder) -> Unit,
    onVerTodasClick: () -> Unit
) {
    val activeOrders = orders.filter { it.status != "Entregado" }
    val completedOrdersCount = orders.count { it.status == "Entregado" }
    val calculatedEarnings = completedOrdersCount * 10.00 + 6.00 // base + tip estimation

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Welcome and Status Header Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = DarkWood)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text(
                            text = "¡Buenos días, Diego! 👋",
                            fontWeight = FontWeight.Bold,
                            color = AndeanGold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = if (isOnline) "Estás en línea" else "Fuera de línea",
                            fontSize = 13.sp,
                            color = if (isOnline) AndeanGreen else Color.White.copy(alpha = 0.6f),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Switch(
                        checked = isOnline,
                        onCheckedChange = { onOnlineToggle(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = AndeanGreen,
                            checkedTrackColor = AndeanGreen.copy(alpha = 0.4f),
                            uncheckedThumbColor = Color.Gray,
                            uncheckedTrackColor = Color.LightGray
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Entregas del día Panel
        Text(
            text = "ENTREGAS DEL DÍA",
            fontWeight = FontWeight.Bold,
            color = TextDark.copy(alpha = 0.5f),
            fontSize = 11.sp,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Asignadas widget
            Card(
                colors = CardDefaults.cardColors(containerColor = WarmSand),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Asignadas", fontSize = 11.sp, color = TextDark.copy(alpha = 0.6f))
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("${activeOrders.size}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
                }
            }
            // Completadas widget
            Card(
                colors = CardDefaults.cardColors(containerColor = WarmSand),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Completadas", fontSize = 11.sp, color = TextDark.copy(alpha = 0.6f))
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("$completedOrdersCount", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AndeanGreen)
                }
            }
            // Ganancias widget
            Card(
                colors = CardDefaults.cardColors(containerColor = WarmSand),
                modifier = Modifier.weight(1.2f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Ganancias", fontSize = 11.sp, color = TextDark.copy(alpha = 0.6f))
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("S/ ${String.format("%.2f", calculatedEarnings)}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AndeanGreen)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Entregas asignadas header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ENTREGAS ASIGNADAS",
                fontWeight = FontWeight.Bold,
                color = TextDark.copy(alpha = 0.5f),
                fontSize = 11.sp,
                letterSpacing = 1.sp
            )
            Text(
                text = "Ver todas",
                color = AndeanGreen,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clickable { onVerTodasClick() }
                    .padding(4.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (activeOrders.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SoftBone),
                border = BorderStroke(1.dp, GrayBorder),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(imageVector = Icons.Default.AllInbox, contentDescription = null, modifier = Modifier.size(36.dp), tint = GrayBorder)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No registras entregas pendientes", fontSize = 13.sp, color = TextDark.copy(alpha = 0.6f))
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                activeOrders.forEach { order ->
                    EntregaSimpleRowItem(
                        order = order,
                        onClick = { onCardClick(order) }
                    )
                }
            }
        }
    }
}

@Composable
fun EntregaSimpleRowItem(
    order: DeliveryOrder,
    onClick: () -> Unit
) {
    val statusBg = when (order.status) {
        "En Camino" -> AndeanGold.copy(alpha = 0.15f)
        "Preparando" -> AndeanTerracotta.copy(alpha = 0.12f)
        else -> GrayBorder.copy(alpha = 0.2f)
    }
    val statusColor = when (order.status) {
        "En Camino" -> TextDark
        "Preparando" -> AndeanTerracotta
        else -> TextDark.copy(alpha = 0.6f)
    }
    val statusLabel = when (order.status) {
        "En Camino" -> "En camino"
        "Preparando" -> "En preparación"
        else -> "Pendiente"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("simple_delivery_item_${order.id}"),
        colors = CardDefaults.cardColors(containerColor = SoftBone),
        border = BorderStroke(1.dp, GrayBorder),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = AndeanGreen.copy(alpha = 0.12f),
                modifier = Modifier.size(35.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = Icons.Default.Bookmark, contentDescription = null, tint = AndeanGreen, modifier = Modifier.size(16.dp))
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "#P-${String.format("%04d", order.id)}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = TextDark
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(statusBg)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = statusLabel,
                            fontSize = 10.sp,
                            color = statusColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = order.clientName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = TextDark.copy(alpha = 0.8f)
                )
                Text(
                    text = order.address,
                    fontSize = 11.sp,
                    color = TextDark.copy(alpha = 0.6f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// ==========================================
// 2. ENTREGAS LIST TAB VIEW
// ==========================================
@Composable
fun EntregasListTabView(
    orders: List<DeliveryOrder>,
    onCardClick: (DeliveryOrder) -> Unit
) {
    var selectedListTypeState by remember { mutableStateOf("Activas") } // "Activas", "Completadas"
    val filteredSelection = if (selectedListTypeState == "Activas") {
        orders.filter { it.status != "Entregado" }
    } else {
        orders.filter { it.status == "Entregado" }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Asignaciones del Día",
            fontWeight = FontWeight.Bold,
            color = TextDark,
            fontSize = 18.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Subtabs selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf("Activas", "Completadas").forEach { label ->
                val isSelected = selectedListTypeState == label
                Button(
                    onClick = { selectedListTypeState = label },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) AndeanGreen else Color.Transparent,
                        contentColor = if (isSelected) Color.White else TextDark
                    ),
                    shape = RoundedCornerShape(8.dp),
                    border = if (isSelected) null else BorderStroke(1.dp, GrayBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(label, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        // Rounded badge with count
                        val countLabel = if (label == "Activas") {
                            orders.count { it.status != "Entregado" }
                        } else {
                            orders.count { it.status == "Entregado" }
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isSelected) Color.White.copy(alpha = 0.25f) else AndeanGreen.copy(alpha = 0.12f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = countLabel.toString(),
                                fontSize = 10.sp,
                                color = if (isSelected) Color.White else AndeanGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        if (filteredSelection.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.AllInbox, contentDescription = null, modifier = Modifier.size(50.dp), tint = GrayBorder)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("No registras entregas en esta sección", fontSize = 14.sp, color = TextDark.copy(alpha = 0.5f))
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredSelection.reversed()) { delivery ->
                    EntregaSimpleRowItem(
                        order = delivery,
                        onClick = { onCardClick(delivery) }
                    )
                }
            }
        }
    }
}

// ==========================================
// 3. DETALLE ENTREGA SUBVIEW
// ==========================================
@Composable
fun DetalleEntregaSubView(
    order: DeliveryOrder,
    onBack: () -> Unit,
    onStartNav: () -> Unit,
    onArriveClick: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val statusLabel = when (order.status) {
        "En Camino" -> "En camino"
        "Preparando" -> "En preparación"
        else -> "Entregado"
    }
    val statusColor = when (order.status) {
        "En Camino" -> AndeanGold
        "Preparando" -> AndeanTerracotta
        else -> AndeanGreen
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Top navig bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 14.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Volver", tint = AndeanGreen)
            }
            Text("Detalles del Pedido", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextDark)
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SoftBone),
            border = BorderStroke(1.dp, GrayBorder)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                // Header details
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pedido #P-${String.format("%04d", order.id)}",
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = TextDark
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(statusColor.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = statusLabel.uppercase(),
                            color = statusColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                Divider(color = GrayBorder, modifier = Modifier.padding(vertical = 12.dp))

                // Customer and call action
                Text("CLIENTE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextDark.copy(alpha = 0.5f), letterSpacing = 0.5.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(order.clientName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDark)
                        Text(order.clientPhone, fontSize = 13.sp, color = TextDark.copy(alpha = 0.6f))
                    }
                    IconButton(
                        onClick = {
                            try {
                                val intent = android.content.Intent(android.content.Intent.ACTION_DIAL).apply {
                                    data = android.net.Uri.parse("tel:${order.clientPhone}")
                                }
                                context.startActivity(intent)
                            } catch (e: Exception) {}
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(AndeanGreen.copy(alpha = 0.12f))
                    ) {
                        Icon(imageVector = Icons.Default.Call, contentDescription = "Llamar", tint = AndeanGreen)
                    }
                }

                Divider(color = GrayBorder, modifier = Modifier.padding(vertical = 12.dp))

                // Direction / Map button
                Text("DIRECCIÓN DE ENTREGA", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextDark.copy(alpha = 0.5f), letterSpacing = 0.5.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(order.address, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
                        Text("Dpto 201, al costado de la farmacia", fontSize = 12.sp, color = TextDark.copy(alpha = 0.6f))
                    }
                    Text(
                        text = "Ver en mapa",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AndeanGreen,
                        modifier = Modifier
                            .clickable { onStartNav() }
                            .padding(6.dp)
                    )
                }

                Divider(color = GrayBorder, modifier = Modifier.padding(vertical = 12.dp))

                // Items list and pricing
                Text("DETALLES DEL PEDIDO", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextDark.copy(alpha = 0.5f), letterSpacing = 0.5.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(order.items, fontSize = 13.sp, color = TextDark.copy(alpha = 0.8f))
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Distancia aproximada:", fontSize = 12.sp, color = TextDark.copy(alpha = 0.6f))
                    Text("1.2 km", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TextDark)
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("ETA Estimado:", fontSize = 12.sp, color = TextDark.copy(alpha = 0.6f))
                    Text("8 min", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TextDark)
                }

                Divider(color = GrayBorder, modifier = Modifier.padding(vertical = 14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TOTAL DEL PEDIDO",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = TextDark
                    )
                    Text(
                        text = "S/ ${String.format("%.2f", order.total)}",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = AndeanGreen
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Action Buttons depending on status
        if (order.status == "Preparando") {
            Button(
                onClick = onStartNav,
                colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(imageVector = Icons.Default.DirectionsRun, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("INICIAR RUTA • NAVEGACIÓN", fontWeight = FontWeight.Bold)
            }
        } else if (order.status == "En Camino") {
            Button(
                onClick = onStartNav,
                colors = ButtonDefaults.buttonColors(containerColor = AndeanGold, contentColor = TextDark),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(imageVector = Icons.Default.Navigation, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("CONTINUAR NAVEGACIÓN", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onArriveClick,
                colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(imageVector = Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("YA LLEGUÉ AL DESTINO", fontWeight = FontWeight.Bold)
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = AndeanGreen, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Esta entrega ya fue completada con éxito", fontWeight = FontWeight.Bold, color = AndeanGreen)
            }
        }
    }
}

// ==========================================
// 4. GPS NAVEGACION SUBVIEW (MAP ANIMATED RENDERING)
// ==========================================
@Composable
fun NavegacionGpsSubView(
    order: DeliveryOrder,
    onBack: () -> Unit,
    onArriveClick: () -> Unit
) {
    // Street coordinate lines logic animation on infinite loop to simulate motion
    var simulatedMovementProgress by remember { mutableStateOf(0.1f) }
    
    LaunchedEffect(Unit) {
        while(true) {
            withFrameMillis {
                simulatedMovementProgress = (simulatedMovementProgress + 0.0005f)
                if (simulatedMovementProgress > 0.95f) {
                    simulatedMovementProgress = 0.1f
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Canvas rendering elegant simulated grid coordinate and delivery path
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFE5E2D9))
        ) {
            val w = size.width
            val h = size.height

            // Render streets grid
            val strokeStreet = Stroke(width = 30f, cap = StrokeCap.Round)
            val strokeGridBackground = Color.White
            
            // Street Horizontal 1
            drawLine(strokeGridBackground, Offset(0f, h * 0.2f), Offset(w, h * 0.2f), strokeWidth = 50f)
            // Street Horizontal 2
            drawLine(strokeGridBackground, Offset(0f, h * 0.5f), Offset(w, h * 0.5f), strokeWidth = 50f)
            // Street Horizontal 3
            drawLine(strokeGridBackground, Offset(0f, h * 0.8f), Offset(w, h * 0.8f), strokeWidth = 50f)

            // Vertical 1
            drawLine(strokeGridBackground, Offset(w * 0.2f, 0f), Offset(w * 0.2f, h), strokeWidth = 50f)
            // Vertical 2
            drawLine(strokeGridBackground, Offset(w * 0.5f, 0f), Offset(w * 0.5f, h), strokeWidth = 50f)
            // Vertical 3
            drawLine(strokeGridBackground, Offset(w * 0.8f, 0f), Offset(w * 0.8f, h), strokeWidth = 50f)

            // Render delivery route path (Cyan color line)
            val routePath = Path().apply {
                moveTo(w * 0.2f, h * 0.8f) // Starting Restaurant point
                lineTo(w * 0.2f, h * 0.5f) // Turns corner
                lineTo(w * 0.8f, h * 0.5f) // Turn corner 2
                lineTo(w * 0.8f, h * 0.2f) // Destination client point
            }
            drawPath(routePath, Color(0xFF00B2FF), style = Stroke(width = 16f, cap = StrokeCap.Round))

            // Pulse center indicator values
            val pulseRad = 35f * (1f + (simulatedMovementProgress * 4000f % 100f) / 200f)

            // Start restaurant location point (AndeanGreen)
            drawCircle(AndeanGreen, radius = 18f, center = Offset(w * 0.2f, h * 0.8f))
            drawCircle(AndeanGreen.copy(alpha = 0.3f), radius = 26f, center = Offset(w * 0.2f, h * 0.8f))

            // Active rider coordinate translation on line path depending on progress
            val riderX: Float
            val riderY: Float
            if (simulatedMovementProgress < 0.33f) {
                val ratio = simulatedMovementProgress / 0.33f
                riderX = w * 0.2f
                riderY = (h * 0.8f) - (h * 0.3f * ratio)
            } else if (simulatedMovementProgress < 0.66f) {
                val ratio = (simulatedMovementProgress - 0.33f) / 0.33f
                riderX = (w * 0.2f) + (w * 0.6f * ratio)
                riderY = h * 0.5f
            } else {
                val ratio = (simulatedMovementProgress - 0.66f) / 0.34f
                riderX = w * 0.8f
                riderY = (h * 0.5f) - (h * 0.3f * ratio)
            }

            // Pulse highlight for rider
            drawCircle(Color(0xFF00B2FF).copy(alpha = 0.25f), radius = pulseRad, center = Offset(riderX, riderY))
            drawCircle(Color.White, radius = 14f, center = Offset(riderX, riderY))
            drawCircle(Color(0xFF00B2FF), radius = 10f, center = Offset(riderX, riderY))

            // Client destination marker (AndeanTerracotta)
            drawCircle(AndeanTerracotta.copy(alpha = 0.3f), radius = 30f, center = Offset(w * 0.8f, h * 0.2f))
            drawCircle(AndeanTerracotta, radius = 16f, center = Offset(w * 0.8f, h * 0.2f))
        }

        // Top Navigation direction bar
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
                .align(Alignment.TopCenter),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = AndeanGreen),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(imageVector = Icons.Default.Navigation, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "120 m • Av. Conquistadores",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Luego gira a la derecha para continuar",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Floating Action Buttons helper
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FloatingActionButton(
                onClick = { /* Simulated Voice Guidance Toggle */ },
                containerColor = Color.White,
                contentColor = TextDark
            ) {
                Icon(imageVector = Icons.Default.VolumeUp, contentDescription = "Voz")
            }
            FloatingActionButton(
                onClick = { /* Simulated Map layer center */ },
                containerColor = Color.White,
                contentColor = TextDark
            ) {
                Icon(imageVector = Icons.Default.GpsFixed, contentDescription = "Centrar")
            }
        }

        // Footer Navigation Controls
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
                .align(Alignment.BottomCenter),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Cliente: ${order.clientName}",
                            fontWeight = FontWeight.Bold,
                            color = TextDark,
                            fontSize = 14.sp
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "8 min", color = AndeanGreen, fontWeight = FontWeight.Black, fontSize = 16.sp)
                            Text(text = " • 1.2 km • 9:49 AM", color = TextDark.copy(alpha = 0.6f), fontSize = 13.sp)
                        }
                    }

                    // Done arrive trigger
                    Button(
                        onClick = onArriveClick,
                        colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Yal llegué")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Salir de GPS", color = AndeanTerracotta)
                    }
                }
            }
        }
    }
}

// ==========================================
// 5. LLEGADA DESTINO VIEW
// ==========================================
@Composable
fun LlegadaDestinoSubView(
    order: DeliveryOrder,
    onBack: () -> Unit,
    onConfirmArrived: () -> Unit,
    onReportProblem: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header back
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Atrás", tint = AndeanGreen)
            }
            Text("Llegada al Destino", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextDark)
        }

        // Illustrated Target location representation
        Surface(
            shape = CircleShape,
            color = AndeanGreen.copy(alpha = 0.12f),
            modifier = Modifier.size(100.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Place,
                    contentDescription = null,
                    tint = AndeanGreen,
                    modifier = Modifier.size(48.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Has llegado al destino",
            fontWeight = FontWeight.Black,
            fontSize = 18.sp,
            color = TextDark
        )
        Text(
            text = "Confirma tu llegada para que el cliente sepa que estás afuera.",
            fontSize = 13.sp,
            color = TextDark.copy(alpha = 0.6f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = SoftBone),
            border = BorderStroke(1.dp, GrayBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("CLIENTE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextDark.copy(alpha = 0.5f))
                        Text(order.clientName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDark)
                        Text(order.clientPhone, fontSize = 13.sp, color = TextDark.copy(alpha = 0.6f))
                    }
                    IconButton(
                        onClick = {
                            try {
                                val intent = android.content.Intent(android.content.Intent.ACTION_DIAL).apply {
                                    data = android.net.Uri.parse("tel:${order.clientPhone}")
                                }
                                context.startActivity(intent)
                            } catch (e: Exception) {}
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(AndeanGreen.copy(alpha = 0.12f))
                    ) {
                        Icon(imageVector = Icons.Default.Call, contentDescription = "Llamar", tint = AndeanGreen)
                    }
                }

                Divider(color = GrayBorder, modifier = Modifier.padding(vertical = 12.dp))

                Text("DIRECCIÓN DE ENTREGA", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextDark.copy(alpha = 0.5f))
                Text(order.address, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextDark)
                Text("Dpto 201, al costado de la farmacia", fontSize = 12.sp, color = TextDark.copy(alpha = 0.6f))
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onConfirmArrived,
            colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Confirmar llegada y continuar", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = onReportProblem,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = AndeanTerracotta),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(imageVector = Icons.Default.ReportProblem, contentDescription = null, tint = AndeanTerracotta)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Reportar problema con la entrega", fontWeight = FontWeight.SemiBold)
        }
    }
}

// ==========================================
// 6. REPORTAR PROBLEMA VIEW
// ==========================================
@Composable
fun ReportarProblemaSubView(
    order: DeliveryOrder,
    selectedType: String,
    onTypeChanged: (String) -> Unit,
    description: String,
    onDescriptionChanged: (String) -> Unit,
    onBack: () -> Unit,
    onSubmitReport: () -> Unit
) {
    val problemReasons = listOf(
        "Cliente no responde",
        "Dirección incorrecta",
        "Dificultad para acceder",
        "Cliente no se encuentra",
        "Otro problema"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Atrás", tint = AndeanGreen)
            }
            Text("Reportar Problema", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextDark)
        }

        Text(
            text = "¿Qué problema tienes con esta entrega?",
            fontWeight = FontWeight.Bold,
            color = TextDark,
            fontSize = 14.sp
        )
        Text(
            text = "Seleccione una opción para poder ayudarte a solucionar el inconveniente:",
            fontSize = 12.sp,
            color = TextDark.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        problemReasons.forEach { reason ->
            val isSelected = selectedType == reason
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onTypeChanged(reason) }
                    .padding(vertical = 8.dp)
            ) {
                RadioButton(
                    selected = isSelected,
                    onClick = { onTypeChanged(reason) },
                    colors = RadioButtonDefaults.colors(selectedColor = AndeanTerracotta)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = reason, fontSize = 14.sp, color = TextDark)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Descripción del problema (opcional):",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextDark,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        OutlinedTextField(
            value = description,
            onValueChange = onDescriptionChanged,
            placeholder = { Text("Ej: He llamado 3 veces y sale apagado...") },
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AndeanTerracotta,
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedContainerColor = SoftBone,
                unfocusedContainerColor = SoftBone,
                unfocusedBorderColor = Color.Black.copy(alpha = 0.4f),
                cursorColor = Color.Black
            )
        )

        Spacer(modifier = Modifier.height(30.dp))

        Button(
            onClick = onSubmitReport,
            colors = ButtonDefaults.buttonColors(containerColor = AndeanTerracotta),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(imageVector = Icons.Default.Send, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("ENVIAR REPORTE", fontWeight = FontWeight.Bold)
        }
    }
}

// ==========================================
// 7. COMPLETAR ENTREGA (FOTO DESCARGA)
// ==========================================
@Composable
fun CompletarEntregaFotoSubView(
    order: DeliveryOrder,
    photoCaptured: Boolean,
    onTakePhoto: () -> Unit,
    onBack: () -> Unit,
    onConfirm: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Atrás", tint = AndeanGreen)
            }
            Text("Completar Entrega", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextDark)
        }

        Text(
            text = "Toma una foto de la entrega",
            fontWeight = FontWeight.Black,
            color = TextDark,
            fontSize = 18.sp
        )
        Text(
            text = "Asegúrate de que se vea el pedido entregado al cliente.",
            fontSize = 13.sp,
            color = TextDark.copy(alpha = 0.6f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Visual picture capturing box simulation
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clickable { onTakePhoto() },
            colors = CardDefaults.cardColors(containerColor = WarmSand),
            border = BorderStroke(2.dp, if (photoCaptured) AndeanGreen else GrayBorder),
            shape = RoundedCornerShape(16.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                if (photoCaptured) {
                    // Simulating actual loaded photo coordinates representation
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(48.dp), tint = AndeanGreen)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("¡Foto capturada correctamente!", fontWeight = FontWeight.Bold, color = AndeanGreen)
                        Text("Toca de nuevo para repetir", fontSize = 11.sp, color = TextDark.copy(alpha = 0.5f))
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = onTakePhoto,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(AndeanGreen)
                        ) {
                            Icon(imageVector = Icons.Default.CameraAlt, contentDescription = "Camara", tint = Color.White)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Tomar foto\no subir desde galería",
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp,
                            color = TextDark.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                if (!photoCaptured) {
                    onTakePhoto()
                } else {
                    onConfirm()
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = if (photoCaptured) AndeanGreen else Color.Gray),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(if (photoCaptured) "Confirmar entrega" else "Capturar foto obligatoria", fontWeight = FontWeight.Bold)
        }
    }
}

// ==========================================
// 8. ENTREGA COMPLETADA EXITO REPORT VIEW
// ==========================================
@Composable
fun EntregaCompletadaSubView(
    order: DeliveryOrder,
    rating: Int,
    onRatingChanged: (Int) -> Unit,
    onContinue: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = CircleShape,
            color = AndeanGreen,
            modifier = Modifier.size(90.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(48.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "¡Entrega completada!",
            fontWeight = FontWeight.Black,
            fontSize = 22.sp,
            color = TextDark,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Pedido #P-${String.format("%04d", order.id)} ha sido marcado como entregado.",
            fontSize = 13.sp,
            color = TextDark.copy(alpha = 0.6f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 4.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Earnings report card info
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = WarmSand)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Ganancia estimada por este pedido:", fontSize = 13.sp, color = TextDark)
                Text("S/ 12.00", fontWeight = FontWeight.Black, fontSize = 16.sp, color = AndeanGreen)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Customer interactive rating section
        Text("Calificación del cliente:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            (1..5).forEach { index ->
                val active = index <= rating
                Icon(
                    imageVector = if (active) Icons.Default.Star else Icons.Default.StarBorder,
                    contentDescription = null,
                    tint = if (active) AndeanGold else Color.Gray,
                    modifier = Modifier
                        .size(32.dp)
                        .clickable { onRatingChanged(index) }
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = onContinue,
            colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Continuar", fontWeight = FontWeight.Bold)
        }
    }
}

// ==========================================
// 9. ESTADO CONEXION TAB VIEW (MAP SUMMARY)
// ==========================================
@Composable
fun EstadoConexionTabView(
    isOnline: Boolean,
    orders: List<DeliveryOrder>,
    onUpdateLocation: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Overlay Map Canvas background representation
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFE2DFD2))
        ) {
            val w = size.width
            val h = size.height

            // Streets lines general background layout representation
            val rStroke = Stroke(width = 24f, cap = StrokeCap.Round)
            val streetColor = Color.White
            drawLine(streetColor, Offset(0f, h * 0.15f), Offset(w, h * 0.15f), strokeWidth = 30f)
            drawLine(streetColor, Offset(0f, h * 0.45f), Offset(w, h * 0.45f), strokeWidth = 30f)
            drawLine(streetColor, Offset(0f, h * 0.75f), Offset(w, h * 0.75f), strokeWidth = 30f)
            
            drawLine(streetColor, Offset(w * 0.3f, 0f), Offset(w * 0.3f, h), strokeWidth = 30f)
            drawLine(streetColor, Offset(w * 0.7f, 0f), Offset(w * 0.7f, h), strokeWidth = 30f)

            // Current courier stationary pulse indicator (Center of map)
            drawCircle(AndeanGreen.copy(alpha = 0.2f), radius = 64f, center = Offset(w * 0.5f, h * 0.45f))
            drawCircle(Color.White, radius = 16f, center = Offset(w * 0.5f, h * 0.45f))
            drawCircle(AndeanGreen, radius = 10f, center = Offset(w * 0.5f, h * 0.45f))
        }

        // Connection detail banner overlay options
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
                .align(Alignment.TopCenter),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = if (isOnline) AndeanGreen else Color.Gray)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.22f),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(imageVector = Icons.Default.Wifi, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = if (isOnline) "Conexión estable" else "Conexión desconectada",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 14.sp
                    )
                    Text(
                        text = if (isOnline) "Estás conectado y recibiendo nuevos pedidos." else "Activa tu estado arriba para recibir encargos.",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Location center actions overlay controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(14.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                FloatingActionButton(
                    onClick = onUpdateLocation,
                    containerColor = Color.White,
                    contentColor = AndeanGreen
                ) {
                    Icon(imageVector = Icons.Default.MyLocation, contentDescription = "Mi Ubicación")
                }
            }

            // Quick statistics slider overlay
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.DirectionsBike, contentDescription = null, tint = AndeanGold, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Servicio Activo • Diego", fontWeight = FontWeight.Bold, color = TextDark, fontSize = 13.sp)
                    }

                    Button(
                        onClick = onUpdateLocation,
                        colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Actualizar ubicación", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

// ==========================================
// 10. GANANCIAS TAB VIEW
// ==========================================
@Composable
fun GananciasTabView(
    orders: List<DeliveryOrder>,
    filterState: String,
    onFilterChange: (String) -> Unit
) {
    val completedCount = orders.count { it.status == "Entregado" }
    val basePaySum = completedCount * 10.0
    val tipsSum = 6.00
    val dayTotal = basePaySum + tipsSum

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Mis Ganancias",
            fontWeight = FontWeight.Bold,
            color = TextDark,
            fontSize = 18.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Filter chips row
        Row(
            modifier = Modifier.padding(bottom = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("Hoy", "Semana", "Mes").forEach { option ->
                val isSelected = filterState == option
                Button(
                    onClick = { onFilterChange(option) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) AndeanGreen else Color.Transparent,
                        contentColor = if (isSelected) Color.White else TextDark
                    ),
                    shape = RoundedCornerShape(20.dp),
                    border = if (isSelected) null else BorderStroke(1.dp, GrayBorder),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(2.dp)
                ) {
                    Text(option, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
            }
        }

        // Summary financial card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SoftBone),
            border = BorderStroke(1.dp, GrayBorder)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Ganancias del período ($filterState)",
                    fontSize = 12.sp,
                    color = TextDark.copy(alpha = 0.6f)
                )
                Text(
                    text = "S/ ${String.format("%.2f", dayTotal)}",
                    fontWeight = FontWeight.Black,
                    fontSize = 32.sp,
                    color = AndeanGreen
                )

                Divider(color = GrayBorder, modifier = Modifier.padding(vertical = 12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Entregas completadas ($completedCount)", fontSize = 12.sp, color = TextDark.copy(alpha = 0.7f))
                    Text("S/ ${String.format("%.2f", basePaySum)}", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = TextDark)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Propinas directas", fontSize = 12.sp, color = TextDark.copy(alpha = 0.7f))
                    Text("S/ ${String.format("%.2f", tipsSum)}", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = TextDark)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "HISTORIAL RECIENTE",
            fontWeight = FontWeight.Bold,
            color = TextDark.copy(alpha = 0.5f),
            fontSize = 11.sp,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        val histItems = listOf(
            Triple("Hoy", "4 entregas completas", 46.00),
            Triple("Ayer", "3 entregas completas", 38.00),
            Triple("24 de mayo", "4 entregas", 42.00),
            Triple("23 de mayo", "3 entregas", 35.00)
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            histItems.forEach { (dia, desc, tot) ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SoftBone),
                    border = BorderStroke(1.dp, GrayBorder),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(dia, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextDark)
                            Text(desc, fontSize = 11.sp, color = TextDark.copy(alpha = 0.6f))
                        }
                        Text("S/ ${String.format("%.2f", tot)}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = AndeanGreen)
                    }
                }
            }
        }
    }
}

// ==========================================
// 11. PERFIL REPARTIDOR TAB VIEW
// ==========================================
@Composable
fun PerfilRepartidorTabView(
    isOnline: Boolean,
    onOnlineToggle: (Boolean) -> Unit,
    onSoporteClick: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Character header representator
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = AndeanGreen,
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(36.dp))
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = "Diego Ramírez",
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    color = TextDark
                )
                Text(
                    text = "999 888 777 • Repartidor Activo",
                    fontSize = 12.sp,
                    color = TextDark.copy(alpha = 0.6f)
                )
            }
        }

        // Online card status toggle shortcuts
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = WarmSand)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = if (isOnline) AndeanGreen else Color.Gray,
                        modifier = Modifier.size(10.dp)
                    ) {}
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isOnline) "Estás recibiendo pedidos" else "Modo desconectado",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextDark
                    )
                }
                Switch(
                    checked = isOnline,
                    onCheckedChange = { onOnlineToggle(it) },
                    colors = SwitchDefaults.colors(checkedThumbColor = AndeanGreen)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Options details rows
        Text(
            text = "CONFIGURACIÓN DE CUENTA",
            fontWeight = FontWeight.Bold,
            color = TextDark.copy(alpha = 0.5f),
            fontSize = 11.sp,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .border(1.dp, GrayBorder, RoundedCornerShape(12.dp))
        ) {
            PerfilMenuItemRow(
                icon = Icons.Default.AccountCircle,
                title = "Información personal",
                value = "Ver mis datos"
            )
            Divider(color = GrayBorder.copy(alpha = 0.5f))
            PerfilMenuItemRow(
                icon = Icons.Default.DirectionsCar,
                title = "Vehículo asignado",
                value = "Moto lineal - ABC123"
            )
            Divider(color = GrayBorder.copy(alpha = 0.5f))
            PerfilMenuItemRow(
                icon = Icons.Default.SupportAgent,
                title = "Soporte / Ayuda",
                value = "Preguntas y contacto",
                onClick = onSoporteClick
            )
            Divider(color = GrayBorder.copy(alpha = 0.5f))
            PerfilMenuItemRow(
                icon = Icons.Default.NotificationsActive,
                title = "Notificaciones",
                value = "Activadas"
            )
            Divider(color = GrayBorder.copy(alpha = 0.5f))
            PerfilMenuItemRow(
                icon = Icons.Default.ExitToApp,
                title = "Cerrar sesión",
                value = "Salir de la cuenta",
                textColor = AndeanTerracotta,
                onClick = onLogout
            )
        }
    }
}

@Composable
fun PerfilMenuItemRow(
    icon: ImageVector,
    title: String,
    value: String,
    textColor: Color = TextDark,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = if (textColor == AndeanTerracotta) AndeanTerracotta else AndeanGreen, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = textColor)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = value, fontSize = 11.sp, color = TextDark.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.width(6.dp))
            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = GrayBorder, modifier = Modifier.size(16.dp))
        }
    }
}

// ==========================================
// 12. SOPORTE / AYUDA SUBVIEW (PREGUNTAS CHECKLIST)
// ==========================================
@Composable
fun SoporteAyudaSubView(
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Atrás", tint = AndeanGreen)
            }
            Text("Soporte / Ayuda", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextDark)
        }

        Text(
            text = "¿En qué podemos ayudarte?",
            fontWeight = FontWeight.Bold,
            color = TextDark,
            fontSize = 14.sp,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        val helpQuestions = listOf(
            "No puedo encontrar la dirección",
            "Problema con el pedido",
            "Cliente no responde",
            "Reporte de incidencia",
            "Otro problema"
        )

        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .border(1.dp, GrayBorder, RoundedCornerShape(12.dp))
        ) {
            helpQuestions.forEachIndexed { idx, q ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { /* Simulated helpful alert expanding answers */ }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Outlined.HelpOutline, contentDescription = null, tint = AndeanGreen, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(text = q, fontSize = 13.sp, color = TextDark)
                    }
                    Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = GrayBorder, modifier = Modifier.size(16.dp))
                }
                if (idx < helpQuestions.size - 1) {
                    Divider(color = GrayBorder.copy(alpha = 0.5f))
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // WhatsApp direct customer service link visualizer
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFDCF8C6)), // Soft green WhatsApp backing
            border = BorderStroke(1.dp, Color(0xFF128C7E))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF128C7E),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(imageVector = Icons.Default.Chat, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "¿Necesitas más ayuda?",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF075E54),
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Contáctanos por WhatsApp directamente para soporte inmediato.",
                        color = Color(0xFF075E54).copy(alpha = 0.85f),
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}
