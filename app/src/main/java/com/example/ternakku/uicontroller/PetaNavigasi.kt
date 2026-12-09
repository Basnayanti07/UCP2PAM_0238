package com.example.ternakku.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.uicontroller.route.DestinasiDetail
import com.example.ternakku.uicontroller.route.DestinasiEdit
import com.example.ternakku.uicontroller.route.DestinasiEntry
import com.example.ternakku.uicontroller.route.DestinasiHome
import com.example.ternakku.uicontroller.route.DestinasiLogin
import com.example.ternakku.uicontroller.route.DestinasiRegister
import com.example.ternakku.view.HalamanDetail
import com.example.ternakku.view.HalamanEdit
import com.example.ternakku.view.HalamanEntry
import com.example.ternakku.view.HalamanHome
import com.example.ternakku.view.HalamanLogin
import com.example.ternakku.view.HalamanRegister

@Composable
fun TernakApp(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    HostNavigasi(navController = navController, modifier = modifier)
}

@Composable
fun HostNavigasi(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = DestinasiLogin.route,
        modifier = modifier
    ) {
        composable(DestinasiLogin.route) {
            HalamanLogin(
                navigateToHome = {
                    navController.navigate(DestinasiHome.route) {
                        // Login dihapus dari back stack: tombol Back tidak kembali ke Login
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                    }
                },
                navigateToRegister = { navController.navigate(DestinasiRegister.route) }
            )
        }

        composable(DestinasiRegister.route) {
            HalamanRegister(navigateBack = { navController.popBackStack() })
        }

        composable(DestinasiHome.route) {
            HalamanHome(
                navigateToItemEntry = { navController.navigate(DestinasiEntry.route) },
                onDetailClick = { id -> navController.navigate("${DestinasiDetail.route}/$id") },
                onLogout = { navController.keLogin() },
                onSesiHabis = { navController.keLogin() }
            )
        }
        composable(DestinasiEntry.route) {
            HalamanEntry(
                navigateBack = { navController.popBackStack() },
                onSesiHabis = { navController.keLogin() }
            )
        }

        composable(
            route = DestinasiDetail.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetail.itemIdArg) { type = NavType.IntType })
        ) {
            HalamanDetail(
                navigateToEditItem = { id -> navController.navigate("${DestinasiEdit.route}/$id") },
                navigateBack = { navController.navigateUp() },
                onSesiHabis = { navController.keLogin() }
            )
        }

        composable(
            route = DestinasiEdit.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEdit.itemIdArg) { type = NavType.IntType })
        ) {
            HalamanEdit(
                navigateBack = { navController.popBackStack() },
                onSesiHabis = { navController.keLogin() }
            )
        }
    }
}

/** Kembali ke Login dan hapus semua halaman sebelumnya (dipakai saat logout / token habis). */
private fun NavHostController.keLogin() {
    navigate(DestinasiLogin.route) {
        popUpTo(graph.id) { inclusive = true }
    }
}