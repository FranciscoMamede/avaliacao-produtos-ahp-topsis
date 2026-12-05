package br.ufu.facom.decideplus.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import br.ufu.facom.decideplus.ui.DecisionViewModel
import br.ufu.facom.decideplus.ui.LoadState
import br.ufu.facom.decideplus.ui.screens.AhpScreen
import br.ufu.facom.decideplus.ui.screens.CategoriesScreen
import br.ufu.facom.decideplus.ui.screens.DetailsScreen
import br.ufu.facom.decideplus.ui.screens.EvaluationScreen
import br.ufu.facom.decideplus.ui.screens.ProductDetailScreen
import br.ufu.facom.decideplus.ui.screens.ProductsScreen
import br.ufu.facom.decideplus.ui.screens.RankingScreen
import br.ufu.facom.decideplus.ui.screens.SplashScreen
import br.ufu.facom.decideplus.ui.screens.SummaryScreen

object Routes {
    const val SPLASH = "splash"
    const val CATEGORIES = "categories"
    const val PRODUCTS = "products"
    const val PRODUCT_DETAIL = "product/{productId}"
    const val AHP = "ahp"
    const val EVALUATION = "evaluation"
    const val SUMMARY = "summary"
    const val RANKING = "ranking"
    const val DETAILS = "details"

    fun productDetail(id: String) = "product/$id"
}

/**
 * Fluxo: Splash (2s) → Categorias → Produtos → AHP → Avaliação → Resumo → Ranking → Detalhes.
 * Um único [DecisionViewModel] (escopo da Activity) é compartilhado por todas as telas.
 */
@Composable
fun DecideNavHost(
    navController: NavHostController = rememberNavController(),
    viewModel: DecisionViewModel = viewModel(factory = DecisionViewModel.Factory)
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    fun newEvaluation() {
        viewModel.reset()
        navController.navigate(Routes.CATEGORIES) {
            popUpTo(Routes.CATEGORIES) { inclusive = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
        enterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(280)) + fadeIn(tween(280))
        },
        exitTransition = { fadeOut(tween(200)) },
        popEnterTransition = { fadeIn(tween(200)) },
        popExitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(280)) + fadeOut(tween(280))
        }
    ) {
        composable(
            Routes.SPLASH,
            exitTransition = { fadeOut(tween(400)) }
        ) {
            SplashScreen(isReady = state.loadState !is LoadState.Loading, onFinished = {
                navController.navigate(Routes.CATEGORIES) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            })
        }
        composable(Routes.CATEGORIES) {
            CategoriesScreen(
                state = state,
                onRetry = viewModel::load,
                onSelect = viewModel::selectCategory,
                onContinue = { navController.navigate(Routes.PRODUCTS) }
            )
        }
        composable(Routes.PRODUCTS) {
            ProductsScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onProduct = { navController.navigate(Routes.productDetail(it)) },
                onStart = { navController.navigate(Routes.AHP) }
            )
        }
        composable(
            Routes.PRODUCT_DETAIL,
            arguments = listOf(navArgument("productId") { type = NavType.StringType })
        ) { entry ->
            ProductDetailScreen(
                state = state,
                productId = entry.arguments?.getString("productId").orEmpty(),
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.AHP) {
            AhpScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onChange = viewModel::updateComparison,
                onContinue = { navController.navigate(Routes.EVALUATION) }
            )
        }
        composable(Routes.EVALUATION) {
            EvaluationScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onInput = viewModel::updateInput,
                onContinue = { navController.navigate(Routes.SUMMARY) }
            )
        }
        composable(Routes.SUMMARY) {
            SummaryScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onProcess = {
                    viewModel.processTopsis {
                        navController.navigate(Routes.RANKING)
                    }
                }
            )
        }
        composable(Routes.RANKING) {
            RankingScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onDetails = { navController.navigate(Routes.DETAILS) },
                onNewEvaluation = ::newEvaluation
            )
        }
        composable(Routes.DETAILS) {
            DetailsScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onNewEvaluation = ::newEvaluation
            )
        }
    }
}
