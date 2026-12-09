package com.pp.food.app.feature.recipes.presentation.editor

import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.SimpleBootstrapper
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.CoroutineExecutor
import com.pp.food.app.domain.product.Product
import com.pp.food.app.domain.product.ProductRepository
import com.pp.food.app.domain.product.ProductRepositoryException
import com.pp.food.app.domain.recipe.PersonalRecipeDraft
import com.pp.food.app.domain.recipe.RecipeRepository
import com.pp.food.app.domain.recipe.RecipeRepositoryException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

interface RecipeEditorStore :
    Store<RecipeEditorStore.Intent, RecipeEditorStore.State, RecipeEditorStore.Label> {
    sealed interface Intent {
        data class TitleChanged(val value: String) : Intent
        data class DescriptionChanged(val value: String) : Intent
        data class CategorySelected(val category: String) : Intent
        data class StepChanged(val index: Int, val value: String) : Intent
        data object AddStep : Intent
        data class RemoveStep(val index: Int) : Intent
        data class RemoveProduct(val productId: Long) : Intent
        data object OpenProductPicker : Intent
        data object CloseProductPicker : Intent
        data class PickerCategorySelected(val category: String?) : Intent
        data class PickerQueryChanged(val query: String) : Intent
        data class ToggleProduct(val product: Product) : Intent
        data object Save : Intent
    }

    data class State(
        val recipeId: Long? = null,
        val title: String = "",
        val description: String = "",
        val category: String = "",
        val culinaryCategories: List<String> = emptyList(),
        val selectedProducts: List<Product> = emptyList(),
        val steps: List<String> = listOf(""),
        val isLoading: Boolean = false,
        val isSaving: Boolean = false,
        val error: String? = null,
        val validationMessage: String? = null,
        val pickerVisible: Boolean = false,
        val pickerCategories: List<String> = emptyList(),
        val pickerCategory: String? = null,
        val pickerQuery: String = "",
        val pickerProducts: List<Product> = emptyList(),
        val pickerLoading: Boolean = false,
        val pickerError: String? = null,
    )

    sealed interface Label {
        data class Saved(val recipeId: Long) : Label
        data object Close : Label
    }
}

class RecipeEditorStoreFactory(
    private val storeFactory: StoreFactory,
    private val recipeRepository: RecipeRepository,
    private val productRepository: ProductRepository,
) {
    fun create(recipeId: Long?): RecipeEditorStore =
        object :
            RecipeEditorStore,
            Store<RecipeEditorStore.Intent, RecipeEditorStore.State, RecipeEditorStore.Label> by
            storeFactory.create(
                name = "RecipeEditorStore",
                initialState = RecipeEditorStore.State(recipeId = recipeId),
                bootstrapper = SimpleBootstrapper(Action.Init),
                executorFactory = { ExecutorImpl(recipeId) },
                reducer = ReducerImpl,
            ) {}

    private sealed interface Action {
        data object Init : Action
    }

    private sealed interface Msg {
        data object Loading : Msg
        data class Prefill(
            val title: String,
            val description: String,
            val category: String,
            val products: List<Product>,
            val steps: List<String>,
        ) : Msg
        data class CulinaryCategories(val categories: List<String>) : Msg
        data class Title(val value: String) : Msg
        data class Description(val value: String) : Msg
        data class Category(val value: String) : Msg
        data class Steps(val steps: List<String>) : Msg
        data class Products(val products: List<Product>) : Msg
        data class Failed(val message: String) : Msg
        data class Validation(val message: String?) : Msg
        data object Saving : Msg
        data object SaveFinished : Msg
        data class PickerVisible(val visible: Boolean) : Msg
        data class PickerCategories(val categories: List<String>) : Msg
        data class PickerCategory(val category: String?) : Msg
        data class PickerQuery(val query: String) : Msg
        data class PickerProducts(val products: List<Product>) : Msg
        data class PickerLoading(val loading: Boolean) : Msg
        data class PickerError(val message: String?) : Msg
    }

    private inner class ExecutorImpl(
        private val recipeId: Long?,
    ) : CoroutineExecutor<
        RecipeEditorStore.Intent,
        Action,
        RecipeEditorStore.State,
        Msg,
        RecipeEditorStore.Label,
        >() {
        private var pickerJob: Job? = null

        override fun executeAction(action: Action) {
            when (action) {
                Action.Init -> onInit()
            }
        }

        override fun executeIntent(intent: RecipeEditorStore.Intent) {
            when (intent) {
                is RecipeEditorStore.Intent.TitleChanged -> onTitleChanged(intent.value)
                is RecipeEditorStore.Intent.DescriptionChanged -> onDescriptionChanged(intent.value)
                is RecipeEditorStore.Intent.CategorySelected -> onCategorySelected(intent.category)
                is RecipeEditorStore.Intent.StepChanged -> onStepChanged(intent.index, intent.value)
                RecipeEditorStore.Intent.AddStep -> onAddStep()
                is RecipeEditorStore.Intent.RemoveStep -> onRemoveStep(intent.index)
                is RecipeEditorStore.Intent.RemoveProduct -> onRemoveProduct(intent.productId)
                RecipeEditorStore.Intent.OpenProductPicker -> onOpenProductPicker()
                RecipeEditorStore.Intent.CloseProductPicker -> onCloseProductPicker()
                is RecipeEditorStore.Intent.PickerCategorySelected ->
                    onPickerCategorySelected(intent.category)
                is RecipeEditorStore.Intent.PickerQueryChanged -> onPickerQueryChanged(intent.query)
                is RecipeEditorStore.Intent.ToggleProduct -> onToggleProduct(intent.product)
                RecipeEditorStore.Intent.Save -> onSave()
            }
        }

        private fun onInit() {
            scope.launch {
                runCatching { productRepository.ensureSeeded() }
                recipeRepository.observeCategories().collectLatest { categories ->
                    dispatch(Msg.CulinaryCategories(categories))
                    val current = state().category
                    if (current.isBlank() && categories.isNotEmpty() && recipeId == null) {
                        dispatch(Msg.Category(categories.first()))
                    }
                }
            }
            if (recipeId != null) {
                loadExisting(recipeId)
            }
        }

        private fun loadExisting(id: Long) {
            dispatch(Msg.Loading)
            scope.launch {
                val detail = recipeRepository.getDetail(id)
                if (detail == null || !detail.recipe.isUser) {
                    dispatch(Msg.Failed("Рецепт не найден"))
                    publish(RecipeEditorStore.Label.Close)
                    return@launch
                }
                val products = detail.ingredients.mapNotNull { ingredient ->
                    val linkedProductId = ingredient.productId
                    when {
                        linkedProductId != null -> {
                            productRepository.getById(linkedProductId)
                                ?: Product(
                                    id = linkedProductId,
                                    sourceKey = "orphan|$linkedProductId",
                                    name = ingredient.text,
                                    category = "Недоступен",
                                )
                        }
                        ingredient.text.isNotBlank() -> {
                            Product(
                                id = -ingredient.id,
                                sourceKey = "orphan-text|${ingredient.id}",
                                name = ingredient.text,
                                category = "Недоступен",
                            )
                        }
                        else -> null
                    }
                }
                val steps = detail.steps.map { it.text }.ifEmpty { listOf("") }
                dispatch(
                    Msg.Prefill(
                        title = detail.recipe.title,
                        description = detail.recipe.description.orEmpty(),
                        category = detail.recipe.category,
                        products = products,
                        steps = steps,
                    ),
                )
            }
        }

        private fun onTitleChanged(value: String) {
            dispatch(Msg.Title(value))
            dispatch(Msg.Validation(null))
        }

        private fun onDescriptionChanged(value: String) {
            dispatch(Msg.Description(value))
        }

        private fun onCategorySelected(category: String) {
            dispatch(Msg.Category(category))
            dispatch(Msg.Validation(null))
        }

        private fun onStepChanged(index: Int, value: String) {
            val steps = state().steps.toMutableList()
            if (index !in steps.indices) return
            steps[index] = value
            dispatch(Msg.Steps(steps))
            dispatch(Msg.Validation(null))
        }

        private fun onAddStep() {
            dispatch(Msg.Steps(state().steps + ""))
        }

        private fun onRemoveStep(index: Int) {
            val steps = state().steps.toMutableList()
            if (index !in steps.indices) return
            steps.removeAt(index)
            dispatch(Msg.Steps(steps.ifEmpty { listOf("") }))
            dispatch(Msg.Validation(null))
        }

        private fun onRemoveProduct(productId: Long) {
            dispatch(Msg.Products(state().selectedProducts.filterNot { it.id == productId }))
            dispatch(Msg.Validation(null))
        }

        private fun onOpenProductPicker() {
            dispatch(Msg.PickerVisible(true))
            scope.launch {
                dispatch(Msg.PickerLoading(true))
                try {
                    productRepository.ensureSeeded()
                    dispatch(Msg.PickerError(null))
                } catch (error: ProductRepositoryException.SeedFailed) {
                    dispatch(Msg.PickerError(error.message ?: "Не удалось загрузить продукты"))
                    dispatch(Msg.PickerLoading(false))
                    return@launch
                } catch (error: Exception) {
                    dispatch(Msg.PickerError(error.message ?: "Не удалось загрузить продукты"))
                    dispatch(Msg.PickerLoading(false))
                    return@launch
                }
                observePicker()
                scope.launch {
                    productRepository.observeCategories().collectLatest { categories ->
                        dispatch(Msg.PickerCategories(categories))
                    }
                }
            }
        }

        private fun onCloseProductPicker() {
            pickerJob?.cancel()
            dispatch(Msg.PickerVisible(false))
        }

        private fun onPickerCategorySelected(category: String?) {
            dispatch(Msg.PickerCategory(category))
            observePicker()
        }

        private fun onPickerQueryChanged(query: String) {
            dispatch(Msg.PickerQuery(query))
            observePicker()
        }

        private fun observePicker() {
            val category = state().pickerCategory
            val query = state().pickerQuery
            // Avoid loading flicker on each keystroke while a list is already on screen —
            // that swaps UI branches and can disturb Search focus/caret.
            val showInitialLoading = state().pickerProducts.isEmpty()
            pickerJob?.cancel()
            pickerJob = scope.launch {
                if (showInitialLoading) {
                    dispatch(Msg.PickerLoading(true))
                }
                productRepository.observeProducts(category, query).collectLatest { products ->
                    dispatch(Msg.PickerProducts(products))
                    dispatch(Msg.PickerLoading(false))
                }
            }
        }

        private fun onToggleProduct(product: Product) {
            val current = state().selectedProducts
            val next = if (current.any { it.id == product.id }) {
                current.filterNot { it.id == product.id }
            } else {
                current + product
            }
            dispatch(Msg.Products(next))
            dispatch(Msg.Validation(null))
        }

        private fun onSave() {
            val snapshot = state()
            if (snapshot.isSaving) return
            dispatch(Msg.Saving)
            scope.launch {
                val draft = PersonalRecipeDraft(
                    title = snapshot.title,
                    description = snapshot.description,
                    category = snapshot.category,
                    productIds = snapshot.selectedProducts.map { it.id },
                    productNameFallbacks = snapshot.selectedProducts
                        .filter { it.sourceKey.startsWith("orphan") }
                        .associate { it.id to it.name },
                    steps = snapshot.steps,
                )
                try {
                    val id = if (snapshot.recipeId == null) {
                        recipeRepository.createPersonalRecipe(draft)
                    } else {
                        recipeRepository.updatePersonalRecipe(snapshot.recipeId, draft)
                        snapshot.recipeId
                    }
                    dispatch(Msg.SaveFinished)
                    publish(RecipeEditorStore.Label.Saved(id))
                } catch (error: RecipeRepositoryException.PersonalRecipeInvalid) {
                    dispatch(Msg.Validation(error.message))
                    dispatch(Msg.SaveFinished)
                } catch (error: RecipeRepositoryException) {
                    dispatch(Msg.Validation(error.message ?: "Не удалось сохранить"))
                    dispatch(Msg.SaveFinished)
                } catch (error: Exception) {
                    dispatch(Msg.Validation(error.message ?: "Не удалось сохранить"))
                    dispatch(Msg.SaveFinished)
                }
            }
        }
    }

    private object ReducerImpl : Reducer<RecipeEditorStore.State, Msg> {
        override fun RecipeEditorStore.State.reduce(msg: Msg): RecipeEditorStore.State =
            when (msg) {
                Msg.Loading -> copy(isLoading = true, error = null)
                is Msg.Prefill ->
                    copy(
                        isLoading = false,
                        title = msg.title,
                        description = msg.description,
                        category = msg.category,
                        selectedProducts = msg.products,
                        steps = msg.steps,
                        error = null,
                    )
                is Msg.CulinaryCategories -> copy(culinaryCategories = msg.categories)
                is Msg.Title -> copy(title = msg.value)
                is Msg.Description -> copy(description = msg.value)
                is Msg.Category -> copy(category = msg.value)
                is Msg.Steps -> copy(steps = msg.steps)
                is Msg.Products -> copy(selectedProducts = msg.products)
                is Msg.Failed -> copy(isLoading = false, error = msg.message)
                is Msg.Validation -> copy(validationMessage = msg.message)
                Msg.Saving -> copy(isSaving = true, validationMessage = null)
                Msg.SaveFinished -> copy(isSaving = false)
                is Msg.PickerVisible -> copy(pickerVisible = msg.visible)
                is Msg.PickerCategories -> copy(pickerCategories = msg.categories)
                is Msg.PickerCategory -> copy(pickerCategory = msg.category)
                is Msg.PickerQuery -> copy(pickerQuery = msg.query)
                is Msg.PickerProducts -> copy(pickerProducts = msg.products)
                is Msg.PickerLoading -> copy(pickerLoading = msg.loading)
                is Msg.PickerError -> copy(pickerError = msg.message, pickerLoading = false)
            }
    }
}
