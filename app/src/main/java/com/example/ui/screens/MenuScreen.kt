package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DeliveryOrder
import com.example.data.Dish
import com.example.ui.theme.*
import com.example.viewmodel.DeliveryFormUiState
import com.example.viewmodel.RinconUiEvent

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(
    dishes: List<Dish>,
    cartItems: Map<Dish, Int>,
    cartTotal: Double,
    deliveryState: DeliveryFormUiState,
    onEvent: (RinconUiEvent) -> Unit,
    onAddToCart: (Dish, Boolean) -> Unit,
    onNavigateBack: () -> Unit,
    orders: List<DeliveryOrder>
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Todos") }
    val categories = listOf("Todos", "Entradas", "Platos fuertes", "Bebidas", "Postres")
    
    // Address Edit Dialog
    var showAddressDialog by remember { mutableStateOf(false) }
    var tempAddress by remember { mutableStateOf(deliveryState.deliveryAddress) }
    var showAddressMapSelectorDialog by remember { mutableStateOf(false) }

    // Dialog for WhatsApp Simulation
    var showWhatsAppDialog by remember { mutableStateOf(false) }

    // Order detail dialog
    var showOrderDetailDialog by remember { mutableStateOf(false) }

    // Filter categories mapping
    val filteredDishes = dishes.filter { dish ->
        val matchesCategory = when (selectedCategory) {
            "Todos" -> true
            "Platos fuertes" -> dish.category == "Sopas/Segundos"
            else -> dish.category == selectedCategory
        }
        val matchesSearch = dish.name.contains(searchQuery, ignoreCase = true) || 
                            dish.description.contains(searchQuery, ignoreCase = true)
        matchesCategory && matchesSearch
    }

    if (showAddressMapSelectorDialog) {
        DeliveryAddressMapSelectorDialog(
            onDismissRequest = { showAddressMapSelectorDialog = false },
            onAddressSelected = { selectedAddress, selectedRef ->
                tempAddress = selectedAddress
                onEvent(RinconUiEvent.UpdateDeliveryAddress(selectedAddress))
                if (selectedRef.isNotBlank()) {
                    onEvent(RinconUiEvent.UpdateDeliveryReference(selectedRef))
                }
                showAddressMapSelectorDialog = false
            },
            initialAddress = tempAddress
        )
    }

    if (showAddressDialog) {
        AlertDialog(
            onDismissRequest = { showAddressDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        onEvent(RinconUiEvent.UpdateDeliveryAddress(tempAddress))
                        showAddressDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen)
                ) {
                    Text("Guardar dirección")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddressDialog = false }) {
                    Text("Cancelar", color = TextDark)
                }
            },
            title = { Text("Cambiar Dirección", fontWeight = FontWeight.Bold, color = TextDark) },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = tempAddress,
                        onValueChange = { tempAddress = it },
                        label = { Text("Dirección de envío") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AndeanGreen,
                            focusedLabelColor = AndeanGreen,
                            unfocusedLabelColor = Color.Black.copy(alpha = 0.6f),
                            unfocusedBorderColor = Color.Black.copy(alpha = 0.4f),
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedContainerColor = SoftBone,
                            unfocusedContainerColor = SoftBone,
                            cursorColor = Color.Black
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("input_edit_address")
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { showAddressMapSelectorDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = AndeanTerracotta),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Map, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Seleccionar en el Mapa 📍", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                    }
                }
            },
            containerColor = SoftBone,
            shape = RoundedCornerShape(20.dp)
        )
    }

    if (showWhatsAppDialog) {
        AlertDialog(
            onDismissRequest = { showWhatsAppDialog = false },
            confirmButton = {
                Button(
                    onClick = { showWhatsAppDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen)
                ) {
                    Text("De acuerdo")
                }
            },
            title = { Text("Mensaje Enviado", fontWeight = FontWeight.Bold, color = AndeanGreen) },
            text = {
                Text(
                    text = "Te estamos redirigiendo a nuestro chat de soporte de Rincón Andino por WhatsApp para darte detalles personalizados. ¡Gracias por tu preferencia!",
                    color = TextDark
                )
            },
            containerColor = SoftBone,
            shape = RoundedCornerShape(20.dp)
        )
    }

    // Retrieve active order for Tracking (Stage 5)
    val activeOrder = orders.find { it.id == deliveryState.activeTrackedOrderId } 
        ?: orders.lastOrNull { it.clientPhone == deliveryState.clientPhone }
        // Fallback mock order if none found to avoid blank screen
        ?: DeliveryOrder(
            id = 1257,
            clientName = deliveryState.clientName.ifBlank { "Cliente" },
            clientPhone = deliveryState.clientPhone.ifBlank { "984550112" },
            address = deliveryState.deliveryAddress,
            items = "Lomo saltado x1, Chicha morada x1",
            total = 38.0,
            status = "Preparando",
            orderTime = "10:30 a. m."
        )

    if (showOrderDetailDialog) {
        AlertDialog(
            onDismissRequest = { showOrderDetailDialog = false },
            confirmButton = {
                Button(
                    onClick = { showOrderDetailDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen)
                ) {
                    Text("Cerrar")
                }
            },
            title = { Text("Detalle del Pedido #RA-${activeOrder.id}", fontWeight = FontWeight.Bold, color = TextDark) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "Fecha/Hora: Hoy", fontSize = 13.sp, color = TextDark.copy(alpha = 0.6f))
                    Divider(color = GrayBorder)
                    Text(text = "Artículos: ${activeOrder.items}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
                    Text(text = "Dirección: ${activeOrder.address}", fontSize = 13.sp, color = TextDark)
                    Divider(color = GrayBorder)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Total Pagado:", fontWeight = FontWeight.Bold, color = TextDark)
                        Text(text = "S/ ${String.format("%.2f", activeOrder.total)}", fontWeight = FontWeight.Bold, color = AndeanGreen)
                    }
                }
            },
            containerColor = SoftBone,
            shape = RoundedCornerShape(20.dp)
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = when (deliveryState.stage) {
                            1 -> "Entrega a domicilio"
                            2 -> "Tu carrito"
                            3 -> "Datos de entrega"
                            4 -> "Confirma tu pedido"
                            else -> "Seguimiento de pedido"
                        },
                        fontWeight = FontWeight.Bold, 
                        color = TextDark
                    ) 
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            when (deliveryState.stage) {
                                1 -> onNavigateBack()
                                2 -> onEvent(RinconUiEvent.UpdateDeliveryStage(1))
                                3 -> onEvent(RinconUiEvent.UpdateDeliveryStage(2))
                                4 -> onEvent(RinconUiEvent.UpdateDeliveryStage(3))
                                else -> onEvent(RinconUiEvent.UpdateDeliveryStage(1)) // Exit tracking back to catalog
                            }
                        },
                        modifier = Modifier.testTag("nav_back_button")
                    ) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Atrás", tint = TextDark)
                    }
                },
                actions = {
                    if (deliveryState.stage == 2 && cartItems.isNotEmpty()) {
                        IconButton(
                            onClick = { 
                                // Trash icon to clear cart
                                onEvent(RinconUiEvent.Logout) // Resets shopping and forms
                            },
                            modifier = Modifier.testTag("clear_cart_trash")
                        ) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Vaciar", tint = AndeanTerracotta)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ParchmentBg)
            )
        },
        containerColor = ParchmentBg,
        bottomBar = {
            // Contextual bottom bars matching mockups
            when (deliveryState.stage) {
                1 -> {
                    // Empty bottomBar since the cart is now a floating action button
                }
                2 -> {
                    // Stage 2 Bottom Bar: Checkout Continuation
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding(),
                        color = SoftBone,
                        border = BorderStroke(1.dp, GrayBorder),
                        shadowElevation = 8.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Total", color = TextDark, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Text("S/ ${String.format("%.2f", cartTotal)}", color = TextDark, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { onEvent(RinconUiEvent.UpdateDeliveryStage(3)) },
                                colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen, contentColor = Color.White),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("btn_cart_continue"),
                                enabled = cartItems.isNotEmpty()
                            ) {
                                Text("Continuar", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                3 -> {
                    // Stage 3 Bottom Bar: Delivery Details Continuation
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding(),
                        color = SoftBone,
                        border = BorderStroke(1.dp, GrayBorder),
                        shadowElevation = 8.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Button(
                                onClick = { 
                                    if (deliveryState.clientName.isNotBlank() && deliveryState.clientPhone.isNotBlank() && deliveryState.deliveryAddress.isNotBlank()) {
                                        onEvent(RinconUiEvent.UpdateDeliveryStage(4))
                                    } else {
                                        // Highlight validation fields or trigger logic implicitly
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen, contentColor = Color.White),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("btn_delivery_continue"),
                                enabled = deliveryState.clientName.isNotBlank() && 
                                          deliveryState.clientPhone.isNotBlank() && 
                                          deliveryState.deliveryAddress.isNotBlank()
                            ) {
                                Text("Continuar", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                4 -> {
                    // Stage 4 Bottom Bar: Process Final Order placement with delivery fee
                    val finalTotal = cartTotal + 6.00 // S/ 6.00 shipping fee matching Screen 9
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding(),
                        color = SoftBone,
                        border = BorderStroke(1.dp, GrayBorder),
                        shadowElevation = 8.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Button(
                                onClick = { onEvent(RinconUiEvent.SubmitDeliveryOrder) },
                                colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen, contentColor = Color.White),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("btn_realizar_pedido")
                            ) {
                                Text("Realizar pedido", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                else -> {
                    // Stage 5 Tracking Bottom Bar: Contact via WhatsApp (Screen 10)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding(),
                        color = ParchmentBg,
                        shadowElevation = 0.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Button(
                                onClick = { showWhatsAppDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, AndeanGreen),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("btn_contact_whatsapp")
                            ) {
                                Icon(imageVector = Icons.Default.Message, contentDescription = null, tint = AndeanGreen)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Contactar por WhatsApp", color = AndeanGreen, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            if (deliveryState.stage == 1 && cartItems.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = { onEvent(RinconUiEvent.UpdateDeliveryStage(2)) },
                    containerColor = AndeanTerracotta,
                    contentColor = Color.White,
                    elevation = FloatingActionButtonDefaults.elevation(8.dp),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .padding(bottom = 16.dp)
                        .testTag("floating_cart_button"),
                    icon = { Icon(imageVector = Icons.Default.ShoppingCart, contentDescription = "Ver Carrito") },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Ver carrito • ${cartItems.values.sum()} items",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(modifier = Modifier.width(1.dp).height(16.dp).background(Color.White.copy(alpha = 0.5f)))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "S/ ${String.format("%.2f", cartTotal)}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                )
            }
        },
        floatingActionButtonPosition = FabPosition.Center
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (deliveryState.stage) {
                1 -> {
                    // ==========================================
                    // STAGE 1: BROWSE DIGITAL CATALOG (Screen 6 / 2)
                    // ==========================================
                    
                    // Address Banner "Enviar a"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(WarmSand.copy(alpha = 0.4f))
                            .border(BorderStroke(1.dp, GrayBorder.copy(alpha = 0.5f)))
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Room, 
                                contentDescription = "Ubicación", 
                                tint = AndeanTerracotta, 
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Enviar a: ${deliveryState.deliveryAddress}",
                                color = TextDark,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                        
                        Text(
                            text = "Cambiar",
                            color = AndeanGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clickable { showAddressDialog = true }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    // Search field "Buscar platos..."
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Buscar platos...", fontSize = 13.sp) },
                        leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Buscar", tint = TextDark.copy(alpha = 0.5f)) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(imageVector = Icons.Default.Close, contentDescription = "Limpiar")
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .testTag("input_search_dishes"),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = SoftBone,
                            focusedBorderColor = AndeanGreen,
                            focusedContainerColor = SoftBone,
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            cursorColor = Color.Black,
                            unfocusedLabelColor = Color.Black.copy(alpha = 0.6f),
                            unfocusedBorderColor = Color.Black.copy(alpha = 0.4f)
                        )
                    )

                    // Categories LazyRow Selector
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp, start = 16.dp, end = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(categories) { category ->
                            val isSelected = selectedCategory == category
                            val pillBg = if (isSelected) AndeanGreen else SoftBone
                            val pillBorder = if (isSelected) AndeanGreen else GrayBorder
                            val textColor = if (isSelected) Color.White else TextDark

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(pillBg)
                                    .border(1.dp, pillBorder, RoundedCornerShape(12.dp))
                                    .clickable { selectedCategory = category }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                                    .testTag("category_tab_$category"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = category,
                                    color = textColor,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Dynamic dishes list
                    if (filteredDishes.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "No se encontraron platos que coincidan.", color = TextDark.copy(alpha = 0.5f))
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            items(filteredDishes) { dish ->
                                val addedQty = cartItems[dish] ?: 0
                                
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("dish_card_${dish.id}"),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = SoftBone),
                                    border = BorderStroke(1.dp, GrayBorder)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .padding(12.dp)
                                            .fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Product Image representation
                                        Box(
                                            modifier = Modifier
                                                .size(74.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(WarmSand),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Image(
                                                painter = painterResource(id = R.drawable.img_dish_traditional),
                                                contentDescription = dish.name,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(14.dp))

                                        // Dish details column
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = dish.name,
                                                    color = TextDark,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                
                                                if (dish.isPromo) {
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(4.dp))
                                                            .background(AndeanTerracotta)
                                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                                    ) {
                                                        Text(
                                                            text = "-${dish.promoDiscount}%",
                                                            color = Color.White,
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Black
                                                        )
                                                    }
                                                }
                                            }

                                            Text(
                                                text = dish.description,
                                                color = TextDark.copy(alpha = 0.65f),
                                                fontSize = 11.sp,
                                                lineHeight = 14.sp,
                                                modifier = Modifier.padding(vertical = 4.dp),
                                                maxLines = 2
                                            )

                                            // Dish price tags
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                if (dish.isPromo) {
                                                    val promoPrice = dish.price * (1 - dish.promoDiscount / 100.0)
                                                    Text(
                                                        text = "S/ ${String.format("%.2f", promoPrice)}",
                                                        color = AndeanGreen,
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = "S/ ${String.format("%.2f", dish.price)}",
                                                        color = TextDark.copy(alpha = 0.4f),
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        style = MaterialTheme.typography.bodyMedium.copy(
                                                            textDecoration = TextDecoration.LineThrough
                                                        )
                                                    )
                                                } else {
                                                    Text(
                                                        text = "S/ ${String.format("%.2f", dish.price)}",
                                                        color = TextDark,
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(6.dp))

                                        // Sleek circular green add '+' button matching wireframes
                                        if (addedQty > 0) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(AndeanGreen)
                                                    .clickable { onAddToCart(dish, true) },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "+$addedQty",
                                                    color = Color.White,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        } else {
                                            IconButton(
                                                onClick = { onAddToCart(dish, true) },
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(AndeanGreen)
                                                    .testTag("add_item_${dish.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Add, 
                                                    contentDescription = "Añadir", 
                                                    tint = Color.White,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                
                2 -> {
                    // ==========================================
                    // STAGE 2: SHOPPING CART (Screen 7)
                    // ==========================================
                    if (cartItems.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(imageVector = Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(64.dp), tint = GrayBorder)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("Tu carrito está vacío", color = TextDark.copy(alpha = 0.5f), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = { onEvent(RinconUiEvent.UpdateDeliveryStage(1)) },
                                    colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen)
                                ) {
                                    Text("Explorar Menú")
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp)
                        ) {
                            items(cartItems.keys.toList()) { dish ->
                                val qty = cartItems[dish] ?: 0
                                val basePrice = if (dish.isPromo) dish.price * (1 - dish.promoDiscount / 100.0) else dish.price
                                
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = SoftBone),
                                    border = BorderStroke(1.dp, GrayBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(10.dp)).background(WarmSand)
                                        ) {
                                            Image(
                                                painter = painterResource(id = R.drawable.img_dish_traditional),
                                                contentDescription = dish.name,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(text = dish.name, color = TextDark, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(text = "S/ ${String.format("%.2f", basePrice)} c/u", color = TextDark.copy(alpha = 0.6f), fontSize = 12.sp)
                                        }
                                        
                                        // Quantity Selectors (-) qty (+)
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            IconButton(
                                                onClick = { onAddToCart(dish, false) },
                                                modifier = Modifier.size(32.dp).clip(RoundedCornerShape(6.dp)).background(WarmSand)
                                            ) {
                                                Icon(imageVector = Icons.Default.Remove, contentDescription = "Menos", tint = TextDark, modifier = Modifier.size(14.dp))
                                            }
                                            Text(text = qty.toString(), fontWeight = FontWeight.Bold, color = TextDark, fontSize = 14.sp)
                                            IconButton(
                                                onClick = { onAddToCart(dish, true) },
                                                modifier = Modifier.size(32.dp).clip(RoundedCornerShape(6.dp)).background(AndeanGreen)
                                            ) {
                                                Icon(imageVector = Icons.Default.Add, contentDescription = "Más", tint = Color.White, modifier = Modifier.size(14.dp))
                                            }
                                        }
                                    }
                                }
                            }
                            
                            item {
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                // Reference notes input "Agregar referencia (opcional)"
                                Text(
                                    text = "Agregar referencia (opcional)",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                                OutlinedTextField(
                                    value = deliveryState.cartNotes,
                                    onValueChange = { onEvent(RinconUiEvent.UpdateDeliveryCartNotes(it)) },
                                    placeholder = { Text("Ej: Timbre 201, portón negro, dejas con el portero, etc.") },
                                    modifier = Modifier.fillMaxWidth().height(90.dp).testTag("input_cart_comments"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        unfocusedContainerColor = SoftBone,
                                        focusedBorderColor = AndeanGreen,
                                        focusedContainerColor = SoftBone,
                                        focusedTextColor = Color.Black,
                                        unfocusedTextColor = Color.Black,
                                        cursorColor = Color.Black,
                                        unfocusedLabelColor = Color.Black.copy(alpha = 0.6f),
                                        unfocusedBorderColor = Color.Black.copy(alpha = 0.4f)
                                    )
                                )
                            }
                        }
                    }
                }
                
                3 -> {
                    // ==========================================
                    // STAGE 3: DELIVERY DETAILS ENTRY FORM (Screen 8)
                    // ==========================================
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        Text(
                            text = "Datos de contacto",
                            color = TextDark,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        OutlinedTextField(
                            value = deliveryState.clientName,
                            onValueChange = { onEvent(RinconUiEvent.UpdateDeliveryName(it)) },
                            label = { Text("Nombre completo") },
                            placeholder = { Text("Ej. Juan Pérez") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = AndeanGreen) },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("input_delivery_name"),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AndeanGreen,
                                focusedLabelColor = AndeanGreen,
                                unfocusedLabelColor = Color.Black.copy(alpha = 0.6f),
                                unfocusedBorderColor = Color.Black.copy(alpha = 0.4f),
                                unfocusedContainerColor = SoftBone,
                                focusedContainerColor = SoftBone,
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                cursorColor = Color.Black
                            )
                        )

                        OutlinedTextField(
                            value = deliveryState.clientPhone,
                            onValueChange = { onEvent(RinconUiEvent.UpdateDeliveryPhone(it)) },
                            label = { Text("Número de teléfono") },
                            placeholder = { Text("Ej. 984550112") },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = AndeanGreen) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("input_delivery_phone"),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AndeanGreen,
                                focusedLabelColor = AndeanGreen,
                                unfocusedLabelColor = Color.Black.copy(alpha = 0.6f),
                                unfocusedBorderColor = Color.Black.copy(alpha = 0.4f),
                                unfocusedContainerColor = SoftBone,
                                focusedContainerColor = SoftBone,
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                cursorColor = Color.Black
                            )
                        )

                        OutlinedTextField(
                            value = deliveryState.clientEmail,
                            onValueChange = { onEvent(RinconUiEvent.UpdateDeliveryEmail(it)) },
                            label = { Text("Correo electrónico (opcional)") },
                            placeholder = { Text("ejemplo@correo.com") },
                            leadingIcon = { Icon(Icons.Default.MailOutline, contentDescription = null, tint = AndeanGreen) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp).testTag("input_delivery_email"),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AndeanGreen,
                                focusedLabelColor = AndeanGreen,
                                unfocusedLabelColor = Color.Black.copy(alpha = 0.6f),
                                unfocusedBorderColor = Color.Black.copy(alpha = 0.4f),
                                unfocusedContainerColor = SoftBone,
                                focusedContainerColor = SoftBone,
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                cursorColor = Color.Black
                            )
                        )

                        Text(
                            text = "Dirección de entrega",
                            color = TextDark,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        OutlinedTextField(
                            value = deliveryState.deliveryAddress,
                            onValueChange = { onEvent(RinconUiEvent.UpdateDeliveryAddress(it)) },
                            label = { Text("Dirección") },
                            placeholder = { Text("Av. Los Conquistadores 1234, San Isidro") },
                            leadingIcon = { Icon(Icons.Default.Room, contentDescription = null, tint = AndeanGreen) },
                            modifier = Modifier.fillMaxWidth().testTag("input_delivery_address"),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AndeanGreen,
                                focusedLabelColor = AndeanGreen,
                                unfocusedLabelColor = Color.Black.copy(alpha = 0.6f),
                                unfocusedBorderColor = Color.Black.copy(alpha = 0.4f),
                                unfocusedContainerColor = SoftBone,
                                focusedContainerColor = SoftBone,
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                cursorColor = Color.Black
                            )
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { showAddressMapSelectorDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = AndeanTerracotta),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Map, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Seleccionar en el Mapa para Mayor Precisión 📍", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                        }

                        OutlinedTextField(
                            value = deliveryState.referenceAddress,
                            onValueChange = { onEvent(RinconUiEvent.UpdateDeliveryReference(it)) },
                            label = { Text("Referencia (opcional)") },
                            placeholder = { Text("Ej: Dpto 201, al costado de la farmacia") },
                            leadingIcon = { Icon(Icons.Default.Comment, contentDescription = null, tint = AndeanGreen) },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp).testTag("input_delivery_reference"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AndeanGreen,
                                focusedLabelColor = AndeanGreen,
                                unfocusedLabelColor = Color.Black.copy(alpha = 0.6f),
                                unfocusedBorderColor = Color.Black.copy(alpha = 0.4f),
                                unfocusedContainerColor = SoftBone,
                                focusedContainerColor = SoftBone,
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                cursorColor = Color.Black
                            )
                        )
                    }
                }
                
                4 -> {
                    // ==========================================
                    // STAGE 4: ORDER CONVERT CONFIRMATION REVIEW (Screen 9)
                    // ==========================================
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        Text(
                            text = "Resumen de tu pedido",
                            color = TextDark,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )

                        Card(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = SoftBone),
                            border = BorderStroke(1.dp, GrayBorder)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                cartItems.forEach { (dish, qty) ->
                                    val basePrice = if (dish.isPromo) dish.price * (1 - dish.promoDiscount / 100.0) else dish.price
                                    val rowTotal = basePrice * qty
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${dish.name} x$qty",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = TextDark,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "S/ ${String.format("%.2f", rowTotal)}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = TextDark
                                        )
                                    }
                                }

                                Divider(color = GrayBorder, modifier = Modifier.padding(vertical = 12.dp))

                                // Shipping fee S/ 6.00 matching Screen 9
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                    Text(text = "Costo de envío", fontSize = 13.sp, color = TextDark.copy(alpha = 0.6f))
                                    Text(text = "S/ 6.00", fontSize = 13.sp, color = TextDark, fontWeight = FontWeight.Bold)
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = "Total", fontSize = 16.sp, fontWeight = FontWeight.Black, color = TextDark)
                                    val grandTotal = cartTotal + 6.00
                                    Text(
                                        text = "S/ ${String.format("%.2f", grandTotal)}",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Black,
                                        color = AndeanGreen
                                    )
                                }
                            }
                        }

                        Text(
                            text = "Dirección de entrega",
                            color = TextDark,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )

                        Card(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = SoftBone),
                            border = BorderStroke(1.dp, GrayBorder)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = deliveryState.deliveryAddress,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark,
                                    fontSize = 13.sp
                                )
                                if (deliveryState.referenceAddress.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Referencia: ${deliveryState.referenceAddress}",
                                        color = TextDark.copy(alpha = 0.7f),
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp
                                    )
                                }
                                if (deliveryState.cartNotes.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Indicaciones: ${deliveryState.cartNotes}",
                                        color = TextDark.copy(alpha = 0.7f),
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }
                    }
                }
                
                else -> {
                    // ==========================================
                    // STAGE 5: LIVE ORDER TRACKING TIMELINE (Screen 10)
                    // ==========================================
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(modifier = Modifier.height(10.dp))

                        // Header Ticket Card representing "Pedido #RA-XXXX"
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 24.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = SoftBone),
                            border = BorderStroke(1.dp, GrayBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.ShoppingBag, contentDescription = null, tint = AndeanGreen)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Pedido #RA-${activeOrder.id}",
                                        color = TextDark,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 15.sp
                                    )
                                }

                                Text(
                                    text = "Ver detalle",
                                    color = AndeanGreen,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    modifier = Modifier
                                        .clickable { showOrderDetailDialog = true }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // STATUS TRACKING STEPS TIMELINE (Screen 10)
                        val status = activeOrder.status // "Preparando", "En Camino", "Entregado"
                        
                        // Node status flags
                        val step1Complete = true // Received is always complete
                        val step2Complete = status == "Preparando" || status == "En Camino" || status == "Entregado"
                        val step3Complete = status == "En Camino" || status == "Entregado"
                        val step4Complete = status == "Entregado"

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp)
                        ) {
                            // Timeline Node 1: Pedido Recibido
                            TimelineNode(
                                title = "Pedido recibido",
                                subtitle = "Iniciamos el registro en caja",
                                timeDisplay = "10:30 a. m.",
                                isCompleted = step1Complete,
                                isLast = false,
                                activeNode = status == "Preparando" // Highlight current preparation
                            )

                            // Timeline Node 2: En preparación
                            TimelineNode(
                                title = "En preparación",
                                subtitle = "El Chef está cocinando tu platillo",
                                timeDisplay = if (step2Complete) "10:35 a. m." else "--:--",
                                isCompleted = step2Complete,
                                isLast = false,
                                activeNode = status == "Preparando"
                            )

                            // Timeline Node 3: En camino
                            TimelineNode(
                                title = "En camino",
                                subtitle = "El Repartidor lleva tu pedido caliente",
                                timeDisplay = if (step3Complete) "10:55 a. m." else "--:--",
                                isCompleted = step3Complete,
                                isLast = false,
                                activeNode = status == "En Camino"
                            )

                            // Timeline Node 4: Entregado
                            TimelineNode(
                                title = "Entregado",
                                subtitle = if (step4Complete) "¡Buen provecho andino!" else "Tiempo estimado: 25-35 min",
                                timeDisplay = if (step4Complete) "11:10 a. m." else "Est. 11:10 a. m.",
                                isCompleted = step4Complete,
                                isLast = true,
                                activeNode = status == "Entregado"
                            )
                        }

                        Spacer(modifier = Modifier.height(28.dp))

                        // Advisory Banner: Te enviaremos actualizaciones por WhatsApp
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = WarmSand.copy(alpha = 0.5f)),
                            border = BorderStroke(1.dp, GrayBorder.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(AndeanGreen),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Message, 
                                        contentDescription = "WhatsApp", 
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Te enviaremos actualizaciones por WhatsApp.",
                                    color = TextDark.copy(alpha = 0.85f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TimelineNode(
    title: String,
    subtitle: String,
    timeDisplay: String,
    isCompleted: Boolean,
    isLast: Boolean,
    activeNode: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        // Left Column: Dot and Connector line
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(40.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                        if (isCompleted) AndeanGreen 
                        else if (activeNode) AndeanGold.copy(alpha = 0.3f) 
                        else GrayBorder
                    )
                    .border(
                        if (activeNode) BorderStroke(2.dp, AndeanGold) 
                        else BorderStroke(0.dp, Color.Transparent), 
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Default.Check, 
                        contentDescription = "Completado", 
                        tint = Color.White, 
                        modifier = Modifier.size(14.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (activeNode) AndeanGold else TextDark.copy(alpha = 0.3f))
                    )
                }
            }
            
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(48.dp)
                        .background(if (isCompleted) AndeanGreen else GrayBorder)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Center Column: Details title & info text
        Column(modifier = Modifier.weight(1f).padding(top = 2.dp)) {
            Text(
                text = title,
                color = if (isCompleted) TextDark else TextDark.copy(alpha = 0.6f),
                fontWeight = if (activeNode) FontWeight.Black else FontWeight.Bold,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = TextDark.copy(alpha = 0.55f),
                fontSize = 11.sp,
                lineHeight = 14.sp
            )
        }

        // Right Column: timestamp
        Text(
            text = timeDisplay,
            color = if (isCompleted) AndeanGreen else TextDark.copy(alpha = 0.4f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

// Custom Interactive Map Selector Dialog for Precise Delivery Address Picker
@Composable
fun DeliveryAddressMapSelectorDialog(
    onDismissRequest: () -> Unit,
    onAddressSelected: (String, String) -> Unit, // Address, Reference
    initialAddress: String
) {
    var activeCity by remember { 
        mutableStateOf(
            if (initialAddress.contains("Cusco", ignoreCase = true) || 
                initialAddress.contains("Cuzco", ignoreCase = true) || 
                initialAddress.contains("Triunfo", ignoreCase = true) ||
                initialAddress.contains("El Sol", ignoreCase = true)
            ) "Cusco" else "San Isidro"
        ) 
    }

    // Define coordinates & details for Cusco historic landmarks
    val cuscoPoints = remember {
        listOf(
            MapPoint("Calle Triunfo 350, Centro Histórico, Cusco", "Centro Histórico (Plaza de Armas)", "Segundo piso, balcón colonial de madera", 0.50f, 0.45f),
            MapPoint("Calle San Agustín 234, Cusco", "Sect. San Agustín (Hanan Cusco)", "A media cuadra del Hotel Marriott, portón de piedra", 0.35f, 0.60f),
            MapPoint("Av. El Sol 450, Cusco", "Sector Av. El Sol (Qorikancha)", "Frente a galería de artesanías, oficina postal", 0.55f, 0.75f),
            MapPoint("Calle Chihuampata 110, San Blas, Cusco", "Barrio de San Blas (Artistas)", "Puerta verde mística, cuesta arriba", 0.70f, 0.30f),
            MapPoint("Calle Meloc 210, Cusco", "Cuesta de Santa Ana", "Cerca a la plaza de Santa Teresa, portón de fierro", 0.20f, 0.35f)
        )
    }

    // Define coordinates & details for San Isidro residential/business points
    val sanIsidroPoints = remember {
        listOf(
            MapPoint("Av. Los Conquistadores 1234, San Isidro, Lima", "Zona El Olivar (Residencial)", "En la esquina frente a Starbucks El Olivar", 0.40f, 0.45f),
            MapPoint("Av. Jorge Basadre 310, San Isidro, Lima", "Sector Embajadas (Financiero)", "Edificio empresarial moderno, lobby principal", 0.25f, 0.60f),
            MapPoint("Av. Javier Prado Oeste 1100, San Isidro, Lima", "Sector Javier Prado (Cruce Principal)", "Torre de departamentos residenciales, recepción", 0.60f, 0.70f),
            MapPoint("Calle Las Flores 450, San Isidro, Lima", "Zona Parque Bustamante (Arboleda)", "Frente a la ciclovía, casa de rejas negras", 0.75f, 0.35f),
            MapPoint("Av. Camino Real 390, San Isidro, Lima", "Sector Camino Real (Comercio)", "Cerca al centro comercial, puerta de ingreso vidrio", 0.30f, 0.25f)
        )
    }

    val mapPoints = if (activeCity == "Cusco") cuscoPoints else sanIsidroPoints

    // Select the initially closest point or default to first point
    var selectedPoint by remember(activeCity) {
        val found = mapPoints.find { initialAddress.contains(it.name.substring(0, 10), ignoreCase = true) }
        mutableStateOf(found ?: mapPoints.first())
    }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            Button(
                onClick = {
                    onAddressSelected(selectedPoint.name, selectedPoint.reference)
                },
                colors = ButtonDefaults.buttonColors(containerColor = AndeanGreen),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Confirmar Dirección Precisa 👍", fontWeight = FontWeight.Bold, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancelar", color = TextDark)
            }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Map,
                    contentDescription = null,
                    tint = AndeanTerracotta,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Selección de Ubicación Precisa", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)
                    Text("Dirección exacta via mapa de entrega", fontSize = 11.sp, color = TextDark.copy(alpha = 0.6f))
                }
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                // City Tabs selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(WarmSand.copy(alpha = 0.5f))
                        .padding(2.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("Cusco", "San Isidro").forEach { city ->
                        val isSelected = activeCity == city
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) AndeanGreen else Color.Transparent)
                                .clickable { activeCity = city }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (city == "Cusco") "Cusco Centro 🏔️" else "San Isidro Lima 🏢",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) Color.White else TextDark
                            )
                        }
                    }
                }

                Text(
                    text = "Toca cualquier punto del mapa para fijar el delivery preciso de tu pedido:",
                    fontSize = 12.sp,
                    color = TextDark,
                    lineHeight = 15.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // The Map Canvas inside a card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .border(1.dp, GrayBorder, RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFFE6F4EA)) // Beautiful light green park background space
                                .pointerInput(activeCity) {
                                    detectTapGestures { offset ->
                                        val width = size.width
                                        val height = size.height
                                        val closest = mapPoints.minByOrNull { point ->
                                            val px = point.x * width
                                            val py = point.y * height
                                            val dx = offset.x - px
                                            val dy = offset.y - py
                                            dx * dx + dy * dy
                                        }
                                        if (closest != null) {
                                            selectedPoint = closest
                                        }
                                    }
                                }
                        ) {
                            val w = size.width
                            val h = size.height

                            // Draw organic parks
                            drawCircle(
                                color = Color(0xFFA5D6A7),
                                radius = 70.dp.toPx(),
                                center = Offset(w * 0.4f, h * 0.45f)
                            )
                            drawCircle(
                                color = Color(0xFFC8E6C9),
                                radius = 35.dp.toPx(),
                                center = Offset(w * 0.8f, h * 0.2f)
                            )

                            // Main historic river represent block (Avenida / Huatanay / El Olivar pool)
                            val riverPath = androidx.compose.ui.graphics.Path().apply {
                                moveTo(0f, h * 0.2f)
                                cubicTo(w * 0.25f, h * 0.15f, w * 0.6f, h * 0.75f, w, h * 0.8f)
                            }
                            drawPath(
                                path = riverPath,
                                color = Color(0xFFB2EBF2), // Beautiful clear cyan water route
                                style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round)
                            )

                            // Draw Grid Roads
                            // H Roads
                            drawLine(
                                color = Color(0xFFFAF6F0),
                                start = Offset(0f, h * 0.35f),
                                end = Offset(w, h * 0.35f),
                                strokeWidth = 8.dp.toPx()
                            )
                            drawLine(
                                color = Color(0xFFEFEDEA),
                                start = Offset(0f, h * 0.65f),
                                end = Offset(w, h * 0.65f),
                                strokeWidth = 6.dp.toPx()
                            )
                            // V Roads
                            drawLine(
                                color = Color(0xFFFAF6F0),
                                start = Offset(w * 0.3f, 0f),
                                end = Offset(w * 0.3f, h),
                                strokeWidth = 8.dp.toPx()
                            )
                            drawLine(
                                color = Color(0xFFEFEDEA),
                                start = Offset(w * 0.7f, 0f),
                                end = Offset(w * 0.7f, h),
                                strokeWidth = 6.dp.toPx()
                            )

                            // Draw visual points on map
                            mapPoints.forEach { pt ->
                                val px = pt.x * w
                                val py = pt.y * h
                                val isChosen = selectedPoint == pt

                                // Marker radar glow
                                drawCircle(
                                    color = if (isChosen) AndeanTerracotta.copy(alpha = 0.3f) else AndeanGreen.copy(alpha = 0.15f),
                                    radius = if (isChosen) 20.dp.toPx() else 11.dp.toPx(),
                                    center = Offset(px, py)
                                )
                                // Marker core
                                drawCircle(
                                    color = if (isChosen) AndeanTerracotta else AndeanGreen,
                                    radius = if (isChosen) 7.dp.toPx() else 5.dp.toPx(),
                                    center = Offset(px, py)
                                )
                                // Contrast dot
                                drawCircle(
                                    color = Color.White,
                                    radius = 2.dp.toPx(),
                                    center = Offset(px, py)
                                )
                            }
                        }

                        // Overlay active pinpoint HUD
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .background(AndeanGreen, RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.MyLocation, contentDescription = null, tint = Color.White, modifier = Modifier.size(10.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("MAPA DE COBERTURA", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Detail of the clicked address point
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = WarmSand.copy(alpha = 0.4f)),
                    border = BorderStroke(1.dp, GrayBorder)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = AndeanGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = selectedPoint.zone,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = AndeanGreen
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        Text(
                            text = selectedPoint.name,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Ref: ${selectedPoint.reference}",
                            fontSize = 11.sp,
                            color = TextDark.copy(alpha = 0.7f),
                            lineHeight = 13.sp
                        )
                    }
                }
            }
        },
        containerColor = SoftBone,
        shape = RoundedCornerShape(20.dp)
    )
}

data class MapPoint(
    val name: String,
    val zone: String,
    val reference: String,
    val x: Float,
    val y: Float
)
