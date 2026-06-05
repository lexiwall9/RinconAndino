package com.example.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object RinconRepository {
    private val _reservations = MutableStateFlow<List<Reservation>>(emptyList())
    val reservations: StateFlow<List<Reservation>> = _reservations.asStateFlow()

    private val _dishes = MutableStateFlow<List<Dish>>(emptyList())
    val dishes: StateFlow<List<Dish>> = _dishes.asStateFlow()

    private val _orders = MutableStateFlow<List<DeliveryOrder>>(emptyList())
    val orders: StateFlow<List<DeliveryOrder>> = _orders.asStateFlow()

    private val _tables = MutableStateFlow<List<RestaurantTable>>(emptyList())
    val tables: StateFlow<List<RestaurantTable>> = _tables.asStateFlow()

    private val _dineInOrders = MutableStateFlow<List<DineInOrder>>(emptyList())
    val dineInOrders: StateFlow<List<DineInOrder>> = _dineInOrders.asStateFlow()

    init {
        // Load traditional Andean dishes
        _dishes.value = listOf(
            Dish(1, "Pachamanca Tres Carnes", "Preparado a la olla con carnes de cerdo, cordero y pollo sazonadas con chincho, huacatay, habas, choclo y papas nativas.", 38.0, "Sopas/Segundos", isPromo = true, promoDiscount = 20),
            Dish(2, "Ceviche de Trucha Andina", "Trucha fresca de piscifactoría del Cusco, marinada en limón de Chulucanas, acompañada de maíz chulpi y camote glaseado.", 29.0, "Entradas"),
            Dish(3, "Sopa de Quinua Real de la Abuela", "Quinua de colores, verduras de la huerta andina, habas tiernas, cubos de queso andino fresco y un toque de orégano silvestre.", 18.0, "Entradas"),
            Dish(4, "Lomo Saltado Andino", "Tiras de lomo de res salteadas al wok con cebolla, tomate, ají amarillo, servido con papas nativas fritas y arroz graneado de quinua.", 34.0, "Sopas/Segundos"),
            Dish(5, "Pastel de Choclo Dulce", "Tarta esponjosa de choclo andino tierno con un relleno de pasas, aceitunas y un sutil toque de anís de la pampa.", 14.0, "Postres"),
            Dish(6, "Chicha Morada de Maíz de Urubamba", "Bebida ancestral hervida con maíz morado selecto, piña, manzana, canela de ceilán y clavo de olor, servida helada.", 8.0, "Bebidas"),
            Dish(7, "Mate de Coca con Muña", "Infusión digestiva a base de hojas de coca enteras y muña selecta de los andes, ideal para la altura.", 6.0, "Bebidas"),
            Dish(8, "Queso Helado Arequipeño", "Postre tradicional de leche condensada, coco, canela molida, congelado artesanalmente.", 12.0, "Postres"),
            Dish(9, "Ají de Gallina Tradicional", "Pechuga de gallina deshilachada en crema de ají amarillo, leche evaporada, nueces de nogal, servido con papas andinas.", 28.0, "Sopas/Segundos")
        )

        // Load pre-existing reservations
        _reservations.value = listOf(
            Reservation(1, "Eduardo Choque", "984210543", "05/06/2026", "13:30", 4, "Mesa de preferencia cerca a la ventana", "Confirmada", "Mesa 4"),
            Reservation(2, "Valeria Apaza", "958403211", "05/06/2026", "20:00", 2, "Celebración de aniversario", "Pendiente"),
            Reservation(3, "Marcos Quispe", "921544321", "06/06/2026", "14:00", 6, "Llevarán silla de ruedas/Accesibilidad", "Pendiente")
        )

        // Load pre-existing orders
        _orders.value = listOf(
            DeliveryOrder(101, "Sofia Condori", "974612304", "Av. El Sol 450, Cusco", "1x Pachamanca, 1x Chicha Morada", 46.0, "En Camino", "12:15"),
            DeliveryOrder(102, "Roberto Cáceres", "951402315", "Calle Triunfo 122 - Int 3, San Blas", "2x Ceviche de Trucha, 2x Mate de Coca", 70.0, "Preparando", "12:45"),
            DeliveryOrder(103, "Clara Mendoza", "931222415", "Av. Tupac Amaru B-12, Cusco", "1x Sopa de Quinua, 1x Pastel de Choclo", 32.0, "Entregado", "11:30")
        )

        // Load pre-existing tables setup matching mockups
        _tables.value = listOf(
            RestaurantTable(1, "Mesa 1", "Libre", "Interior", 4),
            RestaurantTable(2, "Mesa 2", "Libre", "Interior", 2),
            RestaurantTable(3, "Mesa 3", "Ocupada", "Interior", 2, 35, "Juan Pérez", "María López", "P-0025"),
            RestaurantTable(4, "Mesa 4", "Reservada", "Interior", 4, 0, "Eduardo Choque", "", ""),
            RestaurantTable(5, "Mesa 5", "Ocupada", "Interior", 4, 45, "Carlos Ruiz", "María López", "P-0026"),
            RestaurantTable(6, "Mesa 6", "Libre", "Interior", 6),
            RestaurantTable(7, "Mesa 7", "Reservada", "Terraza", 4, 0, "Ana Torres", "", ""),
            RestaurantTable(8, "Mesa 8", "Libre", "Terraza", 4),
            RestaurantTable(9, "Mesa 9", "Limpieza", "Terraza", 2),
            RestaurantTable(10, "Mesa 10", "Ocupada", "Terraza", 4, 20, "Luis Gómez", "María López", "P-0027"),
            RestaurantTable(12, "Mesa 12", "Limpieza", "Terraza", 4)
        )

        // Load pre-existing dine-in orders
        _dineInOrders.value = listOf(
            DineInOrder(
                id = "P-0025",
                tableNumber = "Mesa 3",
                items = mapOf(_dishes.value[0] to 1, _dishes.value[5] to 1), // pachamanca x1, chicha x1
                status = "En preparación",
                minutesElapsed = 35,
                waiter = "María López",
                comments = "Sin hielo en la chicha"
            ),
            DineInOrder(
                id = "P-0026",
                tableNumber = "Mesa 5",
                items = mapOf(_dishes.value[3] to 1, _dishes.value[8] to 1, _dishes.value[5] to 2), // Lomo saltado x1, Ají de gallina x1, Chicha morada x2
                status = "En preparación",
                minutesElapsed = 45,
                waiter = "María López",
                comments = "Poco picante en el lomo"
            ),
            DineInOrder(
                id = "P-0027",
                tableNumber = "Mesa 10",
                items = mapOf(_dishes.value[1] to 2, _dishes.value[7] to 2), // ceviche x2, mate x2
                status = "Listo",
                minutesElapsed = 20,
                waiter = "María López",
                comments = "Servir entradas juntas"
            )
        )
    }

    // Table Actions
    fun updateTableStatus(tableId: Int, status: String, clientName: String = "", waiterName: String = "", activeOrderId: String = "") {
        _tables.update { list ->
            list.map {
                if (it.id == tableId) {
                    it.copy(
                        status = status,
                        clientName = clientName,
                        waiterName = waiterName,
                        activeOrderId = activeOrderId,
                        minutesElapsed = if (status == "Ocupada") 5 else 0
                    )
                } else {
                    it
                }
            }
        }
    }

    fun addDineInOrder(order: DineInOrder) {
        _dineInOrders.update { list ->
            list.filter { it.id != order.id } + order
        }
        // Update table too
        _tables.update { list ->
            list.map {
                if (it.number == order.tableNumber) {
                    it.copy(
                        status = "Ocupada",
                        activeOrderId = order.id,
                        clientName = if (it.clientName.isBlank()) "Cliente" else it.clientName,
                        waiterName = order.waiter,
                        minutesElapsed = order.minutesElapsed
                    )
                } else {
                    it
                }
            }
        }
    }

    fun updateDineInOrderStatus(orderId: String, status: String) {
        _dineInOrders.update { list ->
            list.map {
                if (it.id == orderId) {
                    it.copy(status = status)
                } else {
                    it
                }
            }
        }
    }

    fun freeTable(tableNumber: String) {
        _tables.update { list ->
            list.map {
                if (it.number == tableNumber) {
                    it.copy(
                        status = "Libre",
                        activeOrderId = "",
                        clientName = "",
                        waiterName = "",
                        minutesElapsed = 0
                    )
                } else {
                    it
                }
            }
        }
        // Mark dine-in order as paid (Cobrado)
        _dineInOrders.update { list ->
            list.map {
                if (it.tableNumber == tableNumber && it.status != "Cobrado") {
                    it.copy(status = "Cobrado")
                } else {
                    it
                }
            }
        }
    }

    // Reservation actions
    fun addReservation(reservation: Reservation) {
        _reservations.update { list ->
            // Find max id or starts at 1
            val nextId = (list.map { it.id }.maxOrNull() ?: 0) + 1
            list + reservation.copy(id = nextId)
        }
    }

    fun updateReservationStatus(id: Int, status: String, tableNumber: String = "") {
        _reservations.update { list ->
            list.map {
                if (it.id == id) {
                    it.copy(status = status, tableNumber = tableNumber)
                } else {
                    it
                }
            }
        }
    }

    // Dish actions (Admin)
    fun addDish(dish: Dish) {
        _dishes.update { list ->
            val nextId = (list.map { it.id }.maxOrNull() ?: 0) + 1
            list + dish.copy(id = nextId)
        }
    }

    fun deleteDish(id: Int) {
        _dishes.update { list ->
            list.filter { it.id != id }
        }
    }

    fun toggleDishAvailability(id: Int) {
        _dishes.update { list ->
            list.map {
                if (it.id == id) it.copy(isAvailable = !it.isAvailable) else it
            }
        }
    }

    fun updateDish(dish: Dish) {
        _dishes.update { list ->
            list.map {
                if (it.id == dish.id) dish else it
            }
        }
    }

    // Order actions (Delivery / Home Orders)
    fun updateOrderStatus(id: Int, status: String) {
        _orders.update { list ->
            list.map {
                if (it.id == id) {
                    it.copy(status = status)
                } else {
                    it
                }
            }
        }
    }

    fun addOrder(order: DeliveryOrder) {
        _orders.update { list ->
            val nextId = (list.map { it.id }.maxOrNull() ?: 100) + 1
            list + order.copy(id = nextId)
        }
    }
}
