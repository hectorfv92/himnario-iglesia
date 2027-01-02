package com.himnario.iglesia.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.himnario.iglesia.ui.churches.ChurchListScreen
import com.himnario.iglesia.ui.hymns.HymnDetailScreen
import com.himnario.iglesia.ui.hymns.HymnEditorScreen
import com.himnario.iglesia.ui.hymns.HymnListScreen
import com.himnario.iglesia.ui.services.ServiceEditorScreen
import com.himnario.iglesia.ui.services.ServiceListScreen
import com.himnario.iglesia.ui.services.ServicePresentScreen
import com.himnario.iglesia.ui.stats.StatsScreen

object Routes {
    const val HYMNS = "hymns"
    const val CHURCHES = "churches"
    const val HYMN_DETAIL = "hymn/{hymnId}"
    const val HYMN_EDITOR = "editor?hymnId={hymnId}"
    const val SERVICES = "services"
    const val SERVICE_EDITOR = "service?serviceId={serviceId}"
    const val SERVICE_PRESENT = "service/{serviceId}/present"
    const val STATS = "stats"

    fun hymnDetail(hymnId: Long) = "hymn/$hymnId"
    fun hymnEditor(hymnId: Long = -1L) = "editor?hymnId=$hymnId"
    fun serviceEditor(serviceId: Long = -1L) = "service?serviceId=$serviceId"
    fun servicePresent(serviceId: Long) = "service/$serviceId/present"
}

@Composable
fun HimnarioRoot() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Routes.HYMNS) {
        composable(Routes.HYMNS) {
            HymnListScreen(
                onAddHymn = { navController.navigate(Routes.hymnEditor()) },
                onOpenHymn = { hymnId -> navController.navigate(Routes.hymnDetail(hymnId)) },
                onManageChurches = { navController.navigate(Routes.CHURCHES) },
                onManageServices = { navController.navigate(Routes.SERVICES) },
                onOpenStats = { navController.navigate(Routes.STATS) }
            )
        }
        composable(Routes.STATS) {
            StatsScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.CHURCHES) {
            ChurchListScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.SERVICES) {
            ServiceListScreen(
                onBack = { navController.popBackStack() },
                onAddService = { navController.navigate(Routes.serviceEditor()) },
                onOpenService = { serviceId -> navController.navigate(Routes.serviceEditor(serviceId)) }
            )
        }
        composable(
            route = Routes.SERVICE_EDITOR,
            arguments = listOf(
                navArgument("serviceId") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) {
            ServiceEditorScreen(
                onClose = { navController.popBackStack() },
                onStart = { serviceId -> navController.navigate(Routes.servicePresent(serviceId)) }
            )
        }
        composable(
            route = Routes.SERVICE_PRESENT,
            arguments = listOf(navArgument("serviceId") { type = NavType.LongType })
        ) {
            ServicePresentScreen(onClose = { navController.popBackStack() })
        }
        composable(
            route = Routes.HYMN_DETAIL,
            arguments = listOf(navArgument("hymnId") { type = NavType.LongType })
        ) {
            HymnDetailScreen(
                onBack = { navController.popBackStack() },
                onEdit = { hymnId -> navController.navigate(Routes.hymnEditor(hymnId)) }
            )
        }
        composable(
            route = Routes.HYMN_EDITOR,
            arguments = listOf(
                navArgument("hymnId") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) {
            HymnEditorScreen(onClose = { navController.popBackStack() })
        }
    }
}
