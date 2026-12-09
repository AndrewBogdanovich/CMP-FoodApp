package com.pp.food.app.feature.home.presentation

import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.SimpleBootstrapper
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.CoroutineExecutor
import com.pp.food.app.domain.address.DeliveryAddress
import com.pp.food.app.domain.address.DeliveryAddressRepository
import com.pp.food.app.domain.recipe.Recipe
import com.pp.food.app.domain.recipe.RecipeListFilter
import com.pp.food.app.domain.recipe.RecipeRepository
import com.pp.food.app.domain.recipe.RecipeRepositoryException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

interface HomeStore : Store<HomeStore.Intent, HomeStore.State, HomeStore.Label> {
    sealed interface Intent {
        data object OpenAddresses : Intent
        data object OpenCatalog : Intent
        data class SelectFilter(val filter: RecipeListFilter) : Intent
        data class OpenRecipe(val recipeId: Long) : Intent
        data object CreateRecipe : Intent
        data object RetrySeed : Intent
    }

    data class State(
        val currentAddressLine: String? = null,
        val hasActiveAddress: Boolean = false,
        val selectedFilter: RecipeListFilter = RecipeListFilter.All,
        val categories: List<String> = emptyList(),
        val recipes: List<Recipe> = emptyList(),
        val recipesLoading: Boolean = true,
        val recipesError: String? = null,
    )

    sealed interface Label {
        data object OpenAddressList : Label
        data object OpenCatalog : Label
        data class OpenRecipe(val recipeId: Long) : Label
        data object OpenCreateRecipe : Label
    }
}

class HomeStoreFactory(
    private val storeFactory: StoreFactory,
    private val deliveryAddressRepository: DeliveryAddressRepository,
    private val recipeRepository: RecipeRepository,
) {
    fun create(): HomeStore =
        object :
            HomeStore,
            Store<HomeStore.Intent, HomeStore.State, HomeStore.Label> by storeFactory.create(
                name = "HomeStore",
                initialState = HomeStore.State(),
                bootstrapper = SimpleBootstrapper(Action.Init),
                executorFactory = ::ExecutorImpl,
                reducer = ReducerImpl,
            ) {}

    private sealed interface Action {
        data object Init : Action
    }

    private sealed interface Msg {
        data class ActiveChanged(val address: DeliveryAddress?) : Msg
        data class CategoriesLoaded(val categories: List<String>) : Msg
        data class RecipesLoaded(val recipes: List<Recipe>) : Msg
        data object RecipesLoading : Msg
        data class RecipesFailed(val message: String) : Msg
        data class FilterSelected(val filter: RecipeListFilter) : Msg
    }

    private inner class ExecutorImpl :
        CoroutineExecutor<HomeStore.Intent, Action, HomeStore.State, Msg, HomeStore.Label>() {
        private var recipesJob: Job? = null

        override fun executeAction(action: Action) {
            when (action) {
                Action.Init -> onInit()
            }
        }

        override fun executeIntent(intent: HomeStore.Intent) {
            when (intent) {
                HomeStore.Intent.OpenAddresses -> onOpenAddresses()
                HomeStore.Intent.OpenCatalog -> onOpenCatalog()
                is HomeStore.Intent.SelectFilter -> onSelectFilter(intent.filter)
                is HomeStore.Intent.OpenRecipe -> onOpenRecipe(intent.recipeId)
                HomeStore.Intent.CreateRecipe -> onCreateRecipe()
                HomeStore.Intent.RetrySeed -> onRetrySeed()
            }
        }

        private fun onInit() {
            observeActiveAddress()
            observeCategories()
            scope.launch {
                seedAndObserveRecipes(filter = state().selectedFilter)
            }
        }

        private fun observeActiveAddress() {
            scope.launch {
                deliveryAddressRepository.observeActive().collectLatest { address ->
                    dispatch(Msg.ActiveChanged(address))
                }
            }
        }

        private fun observeCategories() {
            scope.launch {
                recipeRepository.observeCategories().collectLatest { categories ->
                    dispatch(Msg.CategoriesLoaded(categories))
                }
            }
        }

        private suspend fun seedAndObserveRecipes(filter: RecipeListFilter) {
            dispatch(Msg.RecipesLoading)
            try {
                recipeRepository.ensureSeeded()
            } catch (error: RecipeRepositoryException.SeedFailed) {
                dispatch(Msg.RecipesFailed(error.message ?: "Не удалось загрузить рецепты"))
                return
            } catch (error: Exception) {
                dispatch(Msg.RecipesFailed(error.message ?: "Не удалось загрузить рецепты"))
                return
            }
            observeRecipes(filter)
        }

        private fun observeRecipes(filter: RecipeListFilter) {
            recipesJob?.cancel()
            recipesJob = scope.launch {
                recipeRepository.observeRecipes(filter).collectLatest { recipes ->
                    dispatch(Msg.RecipesLoaded(recipes))
                }
            }
        }

        private fun onSelectFilter(filter: RecipeListFilter) {
            dispatch(Msg.FilterSelected(filter))
            observeRecipes(filter)
        }

        private fun onRetrySeed() {
            scope.launch {
                seedAndObserveRecipes(filter = state().selectedFilter)
            }
        }

        private fun onOpenAddresses() {
            publish(HomeStore.Label.OpenAddressList)
        }

        private fun onOpenCatalog() {
            publish(HomeStore.Label.OpenCatalog)
        }

        private fun onOpenRecipe(recipeId: Long) {
            publish(HomeStore.Label.OpenRecipe(recipeId))
        }

        private fun onCreateRecipe() {
            publish(HomeStore.Label.OpenCreateRecipe)
        }
    }

    private object ReducerImpl : Reducer<HomeStore.State, Msg> {
        override fun HomeStore.State.reduce(msg: Msg): HomeStore.State =
            when (msg) {
                is Msg.ActiveChanged ->
                    copy(
                        currentAddressLine = msg.address?.displayLine(),
                        hasActiveAddress = msg.address != null,
                    )
                is Msg.CategoriesLoaded -> copy(categories = msg.categories)
                Msg.RecipesLoading -> copy(recipesLoading = true, recipesError = null)
                is Msg.RecipesLoaded ->
                    copy(
                        recipes = msg.recipes,
                        recipesLoading = false,
                        recipesError = null,
                    )
                is Msg.RecipesFailed ->
                    copy(
                        recipesLoading = false,
                        recipesError = msg.message,
                        recipes = emptyList(),
                    )
                is Msg.FilterSelected -> copy(selectedFilter = msg.filter)
            }
    }
}
