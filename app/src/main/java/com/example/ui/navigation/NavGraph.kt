package com.example.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.UserRole
import com.example.ui.screens.*
import com.example.viewmodel.RinconUiEvent
import com.example.viewmodel.RinconViewModel

object RinconRoutes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val CLIENT_HOME = "client_home"
    const val CLIENT_MENU = "client_menu"
    const val CLIENT_RESERVATION = "client_reservation"
    const val CLIENT_CONFIRMATION = "client_confirmation"
    const val RECEPTION_DASHBOARD = "reception_dashboard"
    const val ADMIN_DASHBOARD = "admin_dashboard"
    const val DELIVERY_DASHBOARD = "delivery_dashboard"
}

@Composable
fun RinconNavGraph(
    navController: NavHostController = rememberNavController(),
    viewModel: RinconViewModel = viewModel()
) {
    val loginState by viewModel.loginState.collectAsState()
    val reservationFormState by viewModel.reservationForm.collectAsState()
    val adminFormState by viewModel.adminForm.collectAsState()
    
    val reservations by viewModel.reservations.collectAsState()
    val dishes by viewModel.dishes.collectAsState()
    val orders by viewModel.orders.collectAsState()
    val tables by viewModel.tables.collectAsState()
    val dineInOrders by viewModel.dineInOrders.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()
    val cartTotal by viewModel.cartTotal.collectAsState(initial = 0.0)

    NavHost(
        navController = navController,
        startDestination = RinconRoutes.SPLASH
    ) {
        // 0. SPLASH SCREEN ("LA TIENDA" BRAND INTRO)
        composable(RinconRoutes.SPLASH) {
            SplashScreen(
                onNavigateToRoles = {
                    navController.navigate(RinconRoutes.LOGIN) {
                        popUpTo(RinconRoutes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        // 1. LOGIN SCREEN WITH ROLE SELECTION
        composable(RinconRoutes.LOGIN) {
            LoginScreen(
                state = loginState,
                onEvent = viewModel::onEvent,
                onNavigate = { role ->
                    val destination = when (role) {
                        UserRole.CLIENTE -> RinconRoutes.CLIENT_HOME
                        UserRole.RECEPCION -> RinconRoutes.RECEPTION_DASHBOARD
                        UserRole.ADMINISTRADOR -> RinconRoutes.ADMIN_DASHBOARD
                        UserRole.REPARTIDOR -> RinconRoutes.DELIVERY_DASHBOARD
                    }
                    navController.navigate(destination) {
                        // Clear login from backstack so back button from dashboards closes the app or avoids login loop
                        popUpTo(RinconRoutes.LOGIN) { inclusive = false }
                    }
                }
            )
        }

        // 2. CLIENT HOME SCREEN (INICIO)
        composable(RinconRoutes.CLIENT_HOME) {
            HomeScreen(
                onNavigateToReservation = {
                    navController.navigate(RinconRoutes.CLIENT_RESERVATION)
                },
                onNavigateToMenu = {
                    navController.navigate(RinconRoutes.CLIENT_MENU)
                },
                onNavigateToContact = {
                    // Contact can lead to menu / or simulate contact trigger
                    navController.navigate(RinconRoutes.CLIENT_MENU)
                },
                onNavigateToLocation = {
                    navController.navigate(RinconRoutes.CLIENT_MENU)
                },
                onNavigateToPromos = {
                    navController.navigate(RinconRoutes.CLIENT_MENU)
                },
                onLogout = {
                    viewModel.onEvent(RinconUiEvent.Logout)
                    navController.navigate(RinconRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // 3. CLIENT RESERVATION FLOW (FORM)
        composable(RinconRoutes.CLIENT_RESERVATION) {
            ReservationScreen(
                state = reservationFormState,
                onEvent = viewModel::onEvent,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToSuccess = {
                    navController.navigate(RinconRoutes.CLIENT_CONFIRMATION) {
                        // Clear the active reservation form screen from backstack so pressing "Back" from ticket doesn't open the blank form
                        popUpTo(RinconRoutes.CLIENT_HOME) { inclusive = false }
                    }
                }
            )
        }

        // 4. CLIENT RESERVATION TICKET SUCCESS (CONFIRMACIÓN)
        composable(RinconRoutes.CLIENT_CONFIRMATION) {
            ConfirmationScreen(
                state = reservationFormState,
                onNavigateToHome = {
                    viewModel.onEvent(RinconUiEvent.ClearReservationForm)
                    navController.navigate(RinconRoutes.CLIENT_HOME) {
                        popUpTo(RinconRoutes.CLIENT_HOME) { inclusive = true }
                    }
                },
                onNavigateToMenu = {
                    viewModel.onEvent(RinconUiEvent.ClearReservationForm)
                    navController.navigate(RinconRoutes.CLIENT_MENU) {
                        popUpTo(RinconRoutes.CLIENT_HOME) { inclusive = false }
                    }
                },
                onEvent = viewModel::onEvent
            )
        }

        // 5. CLIENT DIGITAL CARTA MENU SCREEN
        composable(RinconRoutes.CLIENT_MENU) {
            val deliveryState by viewModel.deliveryForm.collectAsState()
            MenuScreen(
                dishes = dishes,
                cartItems = cartItems,
                cartTotal = cartTotal,
                deliveryState = deliveryState,
                onEvent = viewModel::onEvent,
                onAddToCart = { dish, inc ->
                    viewModel.toggleCartItem(dish, inc)
                },
                onNavigateBack = {
                    navController.popBackStack()
                },
                orders = orders
            )
        }

        // 6. RECEPTION RESERVATIONS MONITOR SCREEN
        composable(RinconRoutes.RECEPTION_DASHBOARD) {
            ReceptionScreen(
                reservations = reservations,
                tables = tables,
                dineInOrders = dineInOrders,
                dishes = dishes,
                onApprove = { id, table ->
                    viewModel.onEvent(RinconUiEvent.ApproveReservation(id, table))
                },
                onReject = { id ->
                    viewModel.onEvent(RinconUiEvent.RejectReservation(id))
                },
                onLogout = {
                    viewModel.onEvent(RinconUiEvent.Logout)
                    navController.navigate(RinconRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onEvent = { event ->
                    viewModel.onEvent(event)
                },
                deliveryOrders = orders
            )
        }

        // 7. ADMIN MENU DIRECTOR SCREEN
        composable(RinconRoutes.ADMIN_DASHBOARD) {
            AdminScreen(
                formState = adminFormState,
                dishes = dishes,
                onEvent = viewModel::onEvent,
                onLogout = {
                    viewModel.onEvent(RinconUiEvent.Logout)
                    navController.navigate(RinconRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // 8. COURIER ROUTE ACTIVE DELIVERIES SCREEN
        composable(RinconRoutes.DELIVERY_DASHBOARD) {
            DeliveryScreen(
                orders = orders,
                onUpdateStatus = { id, status ->
                    viewModel.onEvent(RinconUiEvent.UpdateOrderDeliveryStatus(id, status))
                },
                onLogout = {
                    viewModel.onEvent(RinconUiEvent.Logout)
                    navController.navigate(RinconRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}
