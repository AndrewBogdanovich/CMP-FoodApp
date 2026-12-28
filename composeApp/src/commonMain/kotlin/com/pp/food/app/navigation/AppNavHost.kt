package com.pp.food.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.savedstate.read
import com.pp.food.app.feature.addresses.presentation.list.AddressListScreen
import com.pp.food.app.feature.addresses.presentation.picker.AddressPickerScreen
import com.pp.food.app.feature.catalog.presentation.products.CategoryGridScreen
import com.pp.food.app.feature.catalog.presentation.products.ProductCatalogScreen
import com.pp.food.app.feature.catalog.presentation.products.ProductDetailScreen
import com.pp.food.app.feature.home.presentation.HomeScreen
import com.pp.food.app.feature.recipes.presentation.detail.RecipeDetailScreen
import com.pp.food.app.feature.recipes.presentation.editor.RecipeEditorScreen
import com.pp.food.app.feature.settings.presentation.SettingsScreen
import com.pp.food.app.ui.components.FoodBottomBarCoverState
import com.pp.food.app.ui.components.FoodNavItem
import com.pp.food.app.ui.components.FoodNavigationBar
import com.pp.food.app.ui.components.LocalFoodBottomBarCover
import com.pp.food.app.ui.components.LocalFoodBottomBarInset
import com.pp.food.app.ui.components.foodHazeSource
import com.pp.food.app.ui.components.rememberFoodHazeState

private enum class RootTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    Home("Рецепты", Icons.Filled.Home, Icons.Outlined.Home),
    Catalog("Каталог", Icons.Filled.Storefront, Icons.Outlined.Storefront),
    Address("Адрес", Icons.Filled.Place, Icons.Outlined.Place),
    Settings("Настройки", Icons.Filled.Settings, Icons.Outlined.Settings),
}

object Routes {
    const val RECIPES = "recipes"
    const val RECIPE_DETAIL = "recipeDetail/{recipeId}"
    const val RECIPE_CREATE = "recipeCreate"
    const val RECIPE_EDIT = "recipeEdit/{recipeId}"

    const val PRODUCT_CATALOG = "catalog/products"
    const val CATEGORY_GRID = "catalog/category/{category}"
    const val CATALOG_PRODUCT_DETAIL = "catalog/products/{productId}"
    const val PRODUCT_DETAIL = "product/{productId}"

    const val ADDRESS_LIST = "addressList"
    const val ADDRESS_PICKER = "addressPicker"

    const val SETTINGS = "settings"

    fun recipeDetail(recipeId: Long): String = "recipeDetail/$recipeId"

    fun recipeEdit(recipeId: Long): String = "recipeEdit/$recipeId"

    fun catalogProductDetail(productId: Long): String = "catalog/products/$productId"

    fun categoryGrid(category: String): String = "catalog/category/${encodeCategorySegment(category)}"

    fun productDetail(productId: Long): String = "product/$productId"
}

/**
 * One UTF-8 path segment. Navigation 2.9.2 decodes that segment once in NavDeepLink
 * before StringType.parseValue, and StringType.parseValue returns the value unchanged.
 * Callers read getString and must not decode a second time.
 */
private fun encodeCategorySegment(raw: String): String {
    val encoded = StringBuilder(raw.length)
    var index = 0
    while (index < raw.length) {
        val copyStart = index
        while (index < raw.length && raw[index] in CategorySegmentAllowed) {
            index++
        }
        if (index > copyStart) {
            encoded.append(raw, copyStart, index)
        }
        if (index >= raw.length) break
        val encodeStart = index
        while (index < raw.length && raw[index] !in CategorySegmentAllowed) {
            index++
        }
        val bytes = raw.encodeToByteArray(encodeStart, index)
        for (byte in bytes) {
            val value = byte.toInt() and 0xff
            encoded.append('%')
            encoded.append(CategorySegmentHex[value shr 4])
            encoded.append(CategorySegmentHex[value and 0x0f])
        }
    }
    return encoded.toString()
}

private const val CategorySegmentAllowed =
    "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789_-!.~'()*"
private const val CategorySegmentHex = "0123456789ABCDEF"

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
) {
    var selectedTab by rememberSaveable { mutableStateOf(RootTab.Home) }
    val homeNavController = rememberNavController()
    val catalogNavController = rememberNavController()
    val addressNavController = rememberNavController()
    val settingsNavController = rememberNavController()
    val hazeState = rememberFoodHazeState()
    val density = LocalDensity.current
    var bottomBarInset by remember { mutableStateOf(0.dp) }
    val bottomBarCover = remember { FoodBottomBarCoverState() }

    // Root owns only the bottom nav. Tab content draws full-bleed under the floating bar.
    CompositionLocalProvider(
        LocalFoodBottomBarInset provides bottomBarInset,
        LocalFoodBottomBarCover provides bottomBarCover,
    ) {
        Box(
            modifier = modifier.fillMaxSize(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .foodHazeSource(hazeState),
            ) {
                val openAddressTab = { selectedTab = RootTab.Address }
                when (selectedTab) {
                    RootTab.Home -> HomeTabNavHost(homeNavController, openAddressTab)
                    RootTab.Catalog -> CatalogTabNavHost(catalogNavController, openAddressTab)
                    RootTab.Address -> AddressTabNavHost(addressNavController)
                    RootTab.Settings -> SettingsTabNavHost(settingsNavController)
                }
            }
            FoodNavigationBar(
                items = RootTab.entries.map { tab ->
                    FoodNavItem(
                        label = tab.label,
                        selectedIcon = tab.selectedIcon,
                        unselectedIcon = tab.unselectedIcon,
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                    )
                },
                hazeState = hazeState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .onSizeChanged { size ->
                        bottomBarInset = with(density) { size.height.toDp() }
                    },
            )
        }
    }
}

@Composable
private fun HomeTabNavHost(
    navController: NavHostController,
    onSetAddress: () -> Unit,
) {
    NavHost(
        navController = navController,
        startDestination = Routes.RECIPES,
    ) {
        composable(Routes.RECIPES) {
            HomeScreen(
                onOpenRecipe = { recipeId ->
                    navController.navigate(Routes.recipeDetail(recipeId))
                },
                onCreateRecipe = {
                    navController.navigate(Routes.RECIPE_CREATE)
                },
            )
        }
        composable(
            route = Routes.RECIPE_DETAIL,
            arguments = listOf(
                navArgument("recipeId") { type = NavType.LongType },
            ),
        ) { entry ->
            val recipeId = entry.arguments?.read { getLongOrNull("recipeId") }
            if (recipeId == null) {
                LaunchedEffect(Unit) {
                    navController.popBackStack()
                }
            } else {
                RecipeDetailScreen(
                    recipeId = recipeId,
                    onBack = { navController.popBackStack() },
                    onEdit = { id ->
                        navController.navigate(Routes.recipeEdit(id))
                    },
                )
            }
        }
        composable(Routes.RECIPE_CREATE) {
            RecipeEditorScreen(
                recipeId = null,
                onBack = { navController.popBackStack() },
                onSaved = { recipeId ->
                    navController.popBackStack()
                    navController.navigate(Routes.recipeDetail(recipeId))
                },
                onOpenProductDetail = { productId ->
                    navController.navigate(Routes.productDetail(productId))
                },
            )
        }
        composable(
            route = Routes.RECIPE_EDIT,
            arguments = listOf(
                navArgument("recipeId") { type = NavType.LongType },
            ),
        ) { entry ->
            val recipeId = entry.arguments?.read { getLongOrNull("recipeId") }
            if (recipeId == null) {
                LaunchedEffect(Unit) {
                    navController.popBackStack()
                }
            } else {
                RecipeEditorScreen(
                    recipeId = recipeId,
                    onBack = { navController.popBackStack() },
                    onSaved = { id ->
                        navController.popBackStack(Routes.RECIPES, inclusive = false)
                        navController.navigate(Routes.recipeDetail(id))
                    },
                    onOpenProductDetail = { productId ->
                        navController.navigate(Routes.productDetail(productId))
                    },
                )
            }
        }
        composable(
            route = Routes.PRODUCT_DETAIL,
            arguments = listOf(
                navArgument("productId") { type = NavType.LongType },
            ),
        ) { entry ->
            val productId = entry.arguments?.read { getLongOrNull("productId") }
            if (productId == null) {
                LaunchedEffect(Unit) {
                    navController.popBackStack()
                }
            } else {
                ProductDetailScreen(
                    productId = productId,
                    onBack = { navController.popBackStack() },
                    onSetAddress = onSetAddress,
                )
            }
        }
    }
}

@Composable
private fun CatalogTabNavHost(
    navController: NavHostController,
    onSetAddress: () -> Unit,
) {
    NavHost(
        navController = navController,
        startDestination = Routes.PRODUCT_CATALOG,
    ) {
        composable(Routes.PRODUCT_CATALOG) {
            ProductCatalogScreen(
                onOpenCategory = { category ->
                    navController.navigate(Routes.categoryGrid(category))
                },
                onOpenProduct = { productId ->
                    navController.navigate(Routes.catalogProductDetail(productId))
                },
            )
        }
        composable(
            route = Routes.CATEGORY_GRID,
            arguments = listOf(
                navArgument("category") { type = NavType.StringType },
            ),
        ) { entry ->
            // Already decoded once by NavDeepLink. A second decode would corrupt a name
            // that contains a literal percent sequence.
            val category = entry.arguments?.read { getStringOrNull("category") }
            if (category.isNullOrEmpty()) {
                LaunchedEffect(Unit) {
                    navController.popBackStack()
                }
            } else {
                CategoryGridScreen(
                    category = category,
                    onBack = { navController.popBackStack() },
                    onOpenProduct = { productId ->
                        navController.navigate(Routes.catalogProductDetail(productId))
                    },
                )
            }
        }
        composable(
            route = Routes.CATALOG_PRODUCT_DETAIL,
            arguments = listOf(
                navArgument("productId") { type = NavType.LongType },
            ),
        ) { entry ->
            val productId = entry.arguments?.read { getLongOrNull("productId") }
            if (productId == null) {
                LaunchedEffect(Unit) {
                    navController.popBackStack()
                }
            } else {
                ProductDetailScreen(
                    productId = productId,
                    onBack = { navController.popBackStack() },
                    onSetAddress = onSetAddress,
                )
            }
        }
    }
}

@Composable
private fun AddressTabNavHost(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Routes.ADDRESS_LIST,
    ) {
        composable(Routes.ADDRESS_LIST) {
            AddressListScreen(
                onOpenPicker = {
                    navController.navigate(Routes.ADDRESS_PICKER)
                },
                onNavigateHome = { },
            )
        }
        composable(Routes.ADDRESS_PICKER) {
            AddressPickerScreen(
                onNavigateHome = {
                    navController.popBackStack(Routes.ADDRESS_LIST, inclusive = false)
                },
            )
        }
    }
}

@Composable
private fun SettingsTabNavHost(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Routes.SETTINGS,
    ) {
        composable(Routes.SETTINGS) {
            SettingsScreen()
        }
    }
}
