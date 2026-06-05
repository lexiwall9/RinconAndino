package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// 1. UI STATES
data class LoginUiState(
    val selectedRole: UserRole = UserRole.CLIENTE,
    val isSuccess: Boolean = false,
    val isLoading: Boolean = false,
    val activeRole: UserRole? = null
)

data class ReservationFormUiState(
    val step: Int = 1, // 1: Fecha y hora, 2: Tus datos, 3: Confirmación / Éxito
    val clientName: String = "",
    val clientPhone: String = "",
    val clientEmail: String = "",
    val date: String = "",
    val time: String = "",
    val guests: Int = 2,
    val comments: String = "",
    val error: String? = null,
    val activeReservation: Reservation? = null
)

data class DeliveryFormUiState(
    val stage: Int = 1, // 1: Browse Menu, 2: Tu Carrito, 3: Datos de Entrega, 4: Confirmación Pedido, 5: Seguimiento Pedido
    val deliveryAddress: String = "Av. Los Conquistadores 1234, San Isidro, Lima",
    val referenceAddress: String = "",
    val clientName: String = "",
    val clientPhone: String = "",
    val clientEmail: String = "",
    val cartNotes: String = "",
    val error: String? = null,
    val activeTrackedOrderId: Int? = null
)

data class AdminFormUiState(
    val name: String = "",
    val description: String = "",
    val price: String = "",
    val category: String = "Sopas/Segundos",
    val promoDiscount: String = "0",
    val isPromo: Boolean = false,
    val error: String? = null,
    val success: String? = null
)

// 2. UI INTERACTIONS (EVENTS)
sealed interface RinconUiEvent {
    data class SelectRole(val role: UserRole) : RinconUiEvent
    object PerformLogin : RinconUiEvent
    object Logout : RinconUiEvent
    
    // Reservations (Cliente)
    data class UpdateReservationStep(val step: Int) : RinconUiEvent
    data class UpdateReservationName(val name: String) : RinconUiEvent
    data class UpdateReservationPhone(val phone: String) : RinconUiEvent
    data class UpdateReservationEmail(val email: String) : RinconUiEvent
    data class UpdateReservationDate(val date: String) : RinconUiEvent
    data class UpdateReservationTime(val time: String) : RinconUiEvent
    data class UpdateReservationGuests(val guests: Int) : RinconUiEvent
    data class UpdateReservationComments(val comments: String) : RinconUiEvent
    object SubmitReservation : RinconUiEvent
    object ClearReservationForm : RinconUiEvent

    // Delivery & Cart Flow (Cliente)
    data class UpdateDeliveryStage(val stage: Int) : RinconUiEvent
    data class UpdateDeliveryAddress(val address: String) : RinconUiEvent
    data class UpdateDeliveryReference(val reference: String) : RinconUiEvent
    data class UpdateDeliveryName(val name: String) : RinconUiEvent
    data class UpdateDeliveryPhone(val phone: String) : RinconUiEvent
    data class UpdateDeliveryEmail(val email: String) : RinconUiEvent
    data class UpdateDeliveryCartNotes(val notes: String) : RinconUiEvent
    object SubmitDeliveryOrder : RinconUiEvent
    data class SetTrackedOrderId(val orderId: Int?) : RinconUiEvent

    // Reception Actions
    data class ApproveReservation(val id: Int, val tableNumber: String) : RinconUiEvent
    data class RejectReservation(val id: Int) : RinconUiEvent
    data class UpdateTableStatus(val id: Int, val status: String, val clientName: String = "", val waiterName: String = "", val activeOrderId: String = "") : RinconUiEvent
    data class AddDineInOrder(val order: DineInOrder) : RinconUiEvent
    data class UpdateDineInOrderStatus(val orderId: String, val status: String) : RinconUiEvent
    data class FreeTable(val tableNumber: String) : RinconUiEvent

    // Admin Actions (Create dynamic menu items)
    data class UpdateAdminDishName(val name: String) : RinconUiEvent
    data class UpdateAdminDishDesc(val desc: String) : RinconUiEvent
    data class UpdateAdminDishPrice(val price: String) : RinconUiEvent
    data class UpdateAdminDishCategory(val cat: String) : RinconUiEvent
    data class UpdateAdminDishPromo(val isPromo: Boolean, val discount: String) : RinconUiEvent
    object SubmitAdminDish : RinconUiEvent
    data class DeleteDish(val id: Int) : RinconUiEvent
    data class ToggleDishAvailability(val id: Int) : RinconUiEvent
    data class UpdateDish(val dish: Dish) : RinconUiEvent

    // Delivery Actions
    data class UpdateOrderDeliveryStatus(val orderId: Int, val newStatus: String) : RinconUiEvent
}

class RinconViewModel : ViewModel() {

    // Login screen state
    private val _loginState = MutableStateFlow(LoginUiState())
    val loginState: StateFlow<LoginUiState> = _loginState.asStateFlow()

    // Reservation screen state
    private val _reservationForm = MutableStateFlow(ReservationFormUiState())
    val reservationForm: StateFlow<ReservationFormUiState> = _reservationForm.asStateFlow()

    // Delivery and Ordering flow state (Cliente)
    private val _deliveryForm = MutableStateFlow(DeliveryFormUiState())
    val deliveryForm: StateFlow<DeliveryFormUiState> = _deliveryForm.asStateFlow()

    // Admin form state
    private val _adminForm = MutableStateFlow(AdminFormUiState())
    val adminForm: StateFlow<AdminFormUiState> = _adminForm.asStateFlow()

    // Observable states fetched directly from repository
    val reservations: StateFlow<List<Reservation>> = RinconRepository.reservations
    val dishes: StateFlow<List<Dish>> = RinconRepository.dishes
    val orders: StateFlow<List<DeliveryOrder>> = RinconRepository.orders
    val tables: StateFlow<List<RestaurantTable>> = RinconRepository.tables
    val dineInOrders: StateFlow<List<DineInOrder>> = RinconRepository.dineInOrders

    // Shopping state helper for client ordering flow
    private val _cartItems = MutableStateFlow<Map<Dish, Int>>(emptyMap())
    val cartItems: StateFlow<Map<Dish, Int>> = _cartItems.asStateFlow()

    val cartTotal: Flow<Double> = _cartItems.map { cart ->
        cart.entries.sumOf { (dish, qty) ->
            val price = if (dish.isPromo) dish.price * (1 - dish.promoDiscount / 100.0) else dish.price
            price * qty
        }
    }

    fun onEvent(event: RinconUiEvent) {
        when (event) {
            is RinconUiEvent.SelectRole -> {
                _loginState.update { it.copy(selectedRole = event.role) }
            }
            is RinconUiEvent.PerformLogin -> {
                viewModelScope.launch {
                    _loginState.update { it.copy(isLoading = true) }
                    // Simulate 600ms load for human aesthetics
                    kotlinx.coroutines.delay(600)
                    _loginState.update { 
                        it.copy(
                            isLoading = false, 
                            isSuccess = true, 
                            activeRole = it.selectedRole
                        ) 
                    }
                }
            }
            is RinconUiEvent.Logout -> {
                _loginState.update { LoginUiState() }
                _cartItems.value = emptyMap()
                _reservationForm.value = ReservationFormUiState()
                _deliveryForm.value = DeliveryFormUiState()
            }

            // Reservation Fields (Cliente)
            is RinconUiEvent.UpdateReservationStep -> {
                _reservationForm.update { it.copy(step = event.step, error = null) }
            }
            is RinconUiEvent.UpdateReservationName -> {
                _reservationForm.update { it.copy(clientName = event.name, error = null) }
            }
            is RinconUiEvent.UpdateReservationPhone -> {
                _reservationForm.update { it.copy(clientPhone = event.phone, error = null) }
            }
            is RinconUiEvent.UpdateReservationEmail -> {
                _reservationForm.update { it.copy(clientEmail = event.email, error = null) }
            }
            is RinconUiEvent.UpdateReservationDate -> {
                _reservationForm.update { it.copy(date = event.date, error = null) }
            }
            is RinconUiEvent.UpdateReservationTime -> {
                _reservationForm.update { it.copy(time = event.time, error = null) }
            }
            is RinconUiEvent.UpdateReservationGuests -> {
                _reservationForm.update { it.copy(guests = event.guests, error = null) }
            }
            is RinconUiEvent.UpdateReservationComments -> {
                _reservationForm.update { it.copy(comments = event.comments) }
            }
            is RinconUiEvent.ClearReservationForm -> {
                _reservationForm.value = ReservationFormUiState()
            }
            is RinconUiEvent.SubmitReservation -> {
                val current = _reservationForm.value
                when {
                    current.date.isBlank() || current.time.isBlank() -> {
                        _reservationForm.update { it.copy(error = "Por favor, selecciona fecha y hora en el Paso 1.") }
                    }
                    current.clientName.isBlank() -> {
                        _reservationForm.update { it.copy(error = "Por favor, ingresa el nombre de contacto.") }
                    }
                    current.clientPhone.isBlank() -> {
                        _reservationForm.update { it.copy(error = "Por favor, ingresa un número de teléfono de contacto.") }
                    }
                    else -> {
                        val newReservation = Reservation(
                            id = 0, // Generated inside repo
                            clientName = current.clientName.trim(),
                            clientPhone = current.clientPhone.trim(),
                            date = current.date,
                            time = current.time,
                            guests = current.guests,
                            comments = current.comments.trim(),
                            status = "Pendiente"
                        )
                        RinconRepository.addReservation(newReservation)
                        
                        // We set step to 3 (Confirmation screen) and set activeReservation
                        _reservationForm.update { 
                            it.copy(
                                step = 3,
                                activeReservation = newReservation,
                                error = null
                            ) 
                        }
                    }
                }
            }

            // Delivery & Cart Flow (Cliente)
            is RinconUiEvent.UpdateDeliveryStage -> {
                _deliveryForm.update { it.copy(stage = event.stage, error = null) }
            }
            is RinconUiEvent.UpdateDeliveryAddress -> {
                _deliveryForm.update { it.copy(deliveryAddress = event.address) }
            }
            is RinconUiEvent.UpdateDeliveryReference -> {
                _deliveryForm.update { it.copy(referenceAddress = event.reference) }
            }
            is RinconUiEvent.UpdateDeliveryName -> {
                _deliveryForm.update { it.copy(clientName = event.name) }
            }
            is RinconUiEvent.UpdateDeliveryPhone -> {
                _deliveryForm.update { it.copy(clientPhone = event.phone) }
            }
            is RinconUiEvent.UpdateDeliveryEmail -> {
                _deliveryForm.update { it.copy(clientEmail = event.email) }
            }
            is RinconUiEvent.UpdateDeliveryCartNotes -> {
                _deliveryForm.update { it.copy(cartNotes = event.notes) }
            }
            is RinconUiEvent.SetTrackedOrderId -> {
                _deliveryForm.update { it.copy(activeTrackedOrderId = event.orderId) }
            }
            is RinconUiEvent.SubmitDeliveryOrder -> {
                val current = _deliveryForm.value
                val cart = _cartItems.value
                when {
                    cart.isEmpty() -> {
                        _deliveryForm.update { it.copy(error = "El carrito de compras está vacío.") }
                    }
                    current.clientName.isBlank() -> {
                        _deliveryForm.update { it.copy(error = "Por favor, ingresa tu nombre completo.") }
                    }
                    current.clientPhone.isBlank() -> {
                        _deliveryForm.update { it.copy(error = "Por favor, ingresa tu número de teléfono de contacto.") }
                    }
                    current.deliveryAddress.isBlank() -> {
                        _deliveryForm.update { it.copy(error = "Por favor, ingresa la dirección de entrega.") }
                    }
                    else -> {
                        viewModelScope.launch {
                            val itemsStr = cart.entries.joinToString(", ") { "${it.value}x ${it.key.name}" }
                            val subtotal = cart.entries.sumOf { (dish, qty) ->
                                val basePrice = if (dish.isPromo) dish.price * (1 - dish.promoDiscount / 100.0) else dish.price
                                basePrice * qty
                            }
                            // Hardcoded delivery cost S/ 6.00 matching Screen 9
                            val shippingCost = 6.00
                            val totalWithShipping = subtotal + shippingCost

                            val nextOrderId = (RinconRepository.orders.value.map { it.id }.maxOrNull() ?: 1256) + 1
                            val newOrder = DeliveryOrder(
                                id = nextOrderId,
                                clientName = current.clientName.trim(),
                                clientPhone = current.clientPhone.trim(),
                                address = "${current.deliveryAddress.trim()}${if (current.referenceAddress.isNotBlank()) " (Ref: ${current.referenceAddress.trim()})" else ""}",
                                items = itemsStr,
                                total = totalWithShipping,
                                status = "Preparando",
                                orderTime = "Ahora"
                            )
                            RinconRepository.addOrder(newOrder)
                            
                            // Move step directly to tracking, clear the cart but preserve notes/name/phone
                            _cartItems.value = emptyMap()
                            _deliveryForm.update {
                                it.copy(
                                    stage = 5,
                                    activeTrackedOrderId = nextOrderId,
                                    error = null
                                )
                            }
                        }
                    }
                }
            }

            // Reception approval actions
            is RinconUiEvent.ApproveReservation -> {
                val table = if (event.tableNumber.isBlank()) "Mesa General" else event.tableNumber
                RinconRepository.updateReservationStatus(event.id, "Confirmada", table)
            }
            is RinconUiEvent.RejectReservation -> {
                RinconRepository.updateReservationStatus(event.id, "Cancelada")
            }
            is RinconUiEvent.UpdateTableStatus -> {
                RinconRepository.updateTableStatus(event.id, event.status, event.clientName, event.waiterName, event.activeOrderId)
            }
            is RinconUiEvent.AddDineInOrder -> {
                RinconRepository.addDineInOrder(event.order)
            }
            is RinconUiEvent.UpdateDineInOrderStatus -> {
                RinconRepository.updateDineInOrderStatus(event.orderId, event.status)
            }
            is RinconUiEvent.FreeTable -> {
                RinconRepository.freeTable(event.tableNumber)
            }

            // Admin Menu Management
            is RinconUiEvent.UpdateAdminDishName -> {
                _adminForm.update { it.copy(name = event.name, error = null, success = null) }
            }
            is RinconUiEvent.UpdateAdminDishDesc -> {
                _adminForm.update { it.copy(description = event.desc, error = null, success = null) }
            }
            is RinconUiEvent.UpdateAdminDishPrice -> {
                _adminForm.update { it.copy(price = event.price, error = null, success = null) }
            }
            is RinconUiEvent.UpdateAdminDishCategory -> {
                _adminForm.update { it.copy(category = event.cat, error = null, success = null) }
            }
            is RinconUiEvent.UpdateAdminDishPromo -> {
                _adminForm.update { it.copy(isPromo = event.isPromo, promoDiscount = event.discount, error = null, success = null) }
            }
            is RinconUiEvent.SubmitAdminDish -> {
                val current = _adminForm.value
                val parsedPrice = current.price.toDoubleOrNull()
                val parsedDiscount = current.promoDiscount.toIntOrNull() ?: 0

                when {
                    current.name.isBlank() -> {
                        _adminForm.update { it.copy(error = "El nombre del plato no puede estar vacío.") }
                    }
                    current.description.isBlank() -> {
                        _adminForm.update { it.copy(error = "Ingresa una descripción para el plato.") }
                    }
                    parsedPrice == null || parsedPrice <= 0 -> {
                        _adminForm.update { it.copy(error = "Ingresa un precio numérico válido mayor a 0.") }
                    }
                    current.isPromo && (parsedDiscount <= 0 || parsedDiscount > 100) -> {
                        _adminForm.update { it.copy(error = "El descuento promocional debe estar entre 1 y 100.") }
                    }
                    else -> {
                        val newDish = Dish(
                            id = 0,
                            name = current.name.trim(),
                            description = current.description.trim(),
                            price = parsedPrice,
                            category = current.category,
                            isPromo = current.isPromo,
                            promoDiscount = parsedDiscount
                        )
                        RinconRepository.addDish(newDish)
                        _adminForm.value = AdminFormUiState(
                            success = "¡El plato '${newDish.name}' se agregó exitosamente al menú!"
                        )
                    }
                }
            }
            is RinconUiEvent.DeleteDish -> {
                RinconRepository.deleteDish(event.id)
            }
            is RinconUiEvent.ToggleDishAvailability -> {
                RinconRepository.toggleDishAvailability(event.id)
            }
            is RinconUiEvent.UpdateDish -> {
                RinconRepository.updateDish(event.dish)
            }

            // Delivery Status Progress
            is RinconUiEvent.UpdateOrderDeliveryStatus -> {
                RinconRepository.updateOrderStatus(event.orderId, event.newStatus)
            }
        }
    }

    // Interactive helper: add item to customer cart
    fun toggleCartItem(dish: Dish, inc: Boolean) {
        val current = _cartItems.value.toMutableMap()
        val count = current[dish] ?: 0
        if (inc) {
            current[dish] = count + 1
        } else {
            if (count > 1) {
                current[dish] = count - 1
            } else {
                current.remove(dish)
            }
        }
        _cartItems.value = current
    }

    fun submitCartAsOrder(address: String, phone: String, client: String) {
        if (_cartItems.value.isEmpty() || address.isBlank() || phone.isBlank() || client.isBlank()) return
        
        viewModelScope.launch {
            val itemList = _cartItems.value.entries.joinToString(", ") { "${it.value}x ${it.key.name}" }
            val amount = _cartItems.value.entries.sumOf { (dish, qty) ->
                val base = if (dish.isPromo) dish.price * (1 - dish.promoDiscount / 100.0) else dish.price
                base * qty
            }

            val newOrder = DeliveryOrder(
                id = 0,
                clientName = client,
                clientPhone = phone,
                address = address,
                items = itemList,
                total = amount,
                status = "Preparando",
                orderTime = "Ahora"
            )
            RinconRepository.addOrder(newOrder)
            _cartItems.value = emptyMap()
        }
    }
}
