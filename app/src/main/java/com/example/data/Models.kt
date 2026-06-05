package com.example.data

enum class UserRole(val displayName: String, val description: String) {
    RECEPCION("Recepción", "Controla el ingreso, recepción y asignación de mesas."),
    ADMINISTRADOR("Administrador", "Gestiona el menú de platos, promociones y estadísticas."),
    REPARTIDOR("Repartidor", "Visualiza y completa la entrega de pedidos a domicilio."),
    CLIENTE("Cliente", "Explora platos, promociones, ubicaciones y realiza reservas.")
}

data class Reservation(
    val id: Int,
    val clientName: String,
    val clientPhone: String,
    val date: String,
    val time: String,
    val guests: Int,
    val comments: String = "",
    val status: String = "Pendiente", // "Pendiente", "Confirmada", "Cancelada"
    val tableNumber: String = ""
)

data class Dish(
    val id: Int,
    val name: String,
    val description: String,
    val price: Double,
    val category: String, // "Entradas", "Sopas/Segundos", "Bebidas", "Postres"
    val isPromo: Boolean = false,
    val promoDiscount: Int = 0,
    val isAvailable: Boolean = true
)

data class DeliveryOrder(
    val id: Int,
    val clientName: String,
    val clientPhone: String,
    val address: String,
    val items: String, // List of item names with quantities
    val total: Double,
    val status: String = "Preparando", // "Preparando", "En Camino", "Entregado"
    val orderTime: String
)

data class RestaurantTable(
    val id: Int,
    val number: String,
    val status: String, // "Libre", "Ocupada", "Reservada", "Limpieza"
    val zone: String, // "Interior", "Terraza"
    val capacity: Int,
    val minutesElapsed: Int = 0,
    val clientName: String = "",
    val waiterName: String = "",
    val activeOrderId: String = ""
)

data class DineInOrder(
    val id: String, // e.g. "P-0025", "P-0026" etc.
    val tableNumber: String,
    val items: Map<Dish, Int>,
    val status: String = "En preparación", // "En preparación", "Listo", "Cobrado"
    val minutesElapsed: Int = 10,
    val waiter: String = "María López",
    val comments: String = ""
)

