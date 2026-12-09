package com.pp.food.app.feature.recipes.presentation.detail

import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.SimpleBootstrapper
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.CoroutineExecutor
import com.pp.food.app.domain.recipe.RecipeDetail
import com.pp.food.app.domain.recipe.RecipeRepository
import com.pp.food.app.domain.recipe.RecipeRepositoryException
import kotlinx.coroutines.launch

interface RecipeDetailStore :
    Store<RecipeDetailStore.Intent, RecipeDetailStore.State, RecipeDetailStore.Label> {
    sealed interface Intent {
        data object Retry : Intent
        data object Edit : Intent
        data object RequestDelete : Intent
        data object ConfirmDelete : Intent
        data object CancelDelete : Intent
    }

    data class State(
        val recipeId: Long,
        val isLoading: Boolean = true,
        val detail: RecipeDetail? = null,
        val error: String? = null,
        val showDeleteConfirm: Boolean = false,
        val isDeleting: Boolean = false,
    )

    sealed interface Label {
        data class OpenEdit(val recipeId: Long) : Label
        data object Deleted : Label
    }
}

class RecipeDetailStoreFactory(
    private val storeFactory: StoreFactory,
    private val recipeRepository: RecipeRepository,
) {
    fun create(recipeId: Long): RecipeDetailStore =
        object :
            RecipeDetailStore,
            Store<RecipeDetailStore.Intent, RecipeDetailStore.State, RecipeDetailStore.Label> by
            storeFactory.create(
                name = "RecipeDetailStore",
                initialState = RecipeDetailStore.State(recipeId = recipeId),
                bootstrapper = SimpleBootstrapper(Action.Init),
                executorFactory = { ExecutorImpl(recipeId) },
                reducer = ReducerImpl,
            ) {}

    private sealed interface Action {
        data object Init : Action
    }

    private sealed interface Msg {
        data object Loading : Msg
        data class Loaded(val detail: RecipeDetail) : Msg
        data class Failed(val message: String) : Msg
        data class DeleteConfirmVisible(val visible: Boolean) : Msg
        data class Deleting(val deleting: Boolean) : Msg
    }

    private inner class ExecutorImpl(
        private val recipeId: Long,
    ) : CoroutineExecutor<
        RecipeDetailStore.Intent,
        Action,
        RecipeDetailStore.State,
        Msg,
        RecipeDetailStore.Label,
        >() {
        override fun executeAction(action: Action) {
            when (action) {
                Action.Init -> onLoad()
            }
        }

        override fun executeIntent(intent: RecipeDetailStore.Intent) {
            when (intent) {
                RecipeDetailStore.Intent.Retry -> onLoad()
                RecipeDetailStore.Intent.Edit -> onEdit()
                RecipeDetailStore.Intent.RequestDelete -> onRequestDelete()
                RecipeDetailStore.Intent.ConfirmDelete -> onConfirmDelete()
                RecipeDetailStore.Intent.CancelDelete -> onCancelDelete()
            }
        }

        private fun onLoad() {
            dispatch(Msg.Loading)
            scope.launch {
                val detail = recipeRepository.getDetail(recipeId)
                if (detail == null) {
                    dispatch(Msg.Failed("Рецепт не найден"))
                } else {
                    dispatch(Msg.Loaded(detail))
                }
            }
        }

        private fun onEdit() {
            val detail = state().detail ?: return
            if (!detail.recipe.isUser) return
            publish(RecipeDetailStore.Label.OpenEdit(recipeId))
        }

        private fun onRequestDelete() {
            val detail = state().detail ?: return
            if (!detail.recipe.isUser) return
            dispatch(Msg.DeleteConfirmVisible(true))
        }

        private fun onCancelDelete() {
            dispatch(Msg.DeleteConfirmVisible(false))
        }

        private fun onConfirmDelete() {
            val detail = state().detail ?: return
            if (!detail.recipe.isUser || state().isDeleting) return
            dispatch(Msg.Deleting(true))
            scope.launch {
                try {
                    recipeRepository.deletePersonalRecipe(recipeId)
                    publish(RecipeDetailStore.Label.Deleted)
                } catch (error: RecipeRepositoryException) {
                    dispatch(Msg.Failed(error.message ?: "Не удалось удалить"))
                    dispatch(Msg.Deleting(false))
                    dispatch(Msg.DeleteConfirmVisible(false))
                } catch (error: Exception) {
                    dispatch(Msg.Failed(error.message ?: "Не удалось удалить"))
                    dispatch(Msg.Deleting(false))
                    dispatch(Msg.DeleteConfirmVisible(false))
                }
            }
        }
    }

    private object ReducerImpl : Reducer<RecipeDetailStore.State, Msg> {
        override fun RecipeDetailStore.State.reduce(msg: Msg): RecipeDetailStore.State =
            when (msg) {
                Msg.Loading -> copy(isLoading = true, error = null)
                is Msg.Loaded ->
                    copy(
                        isLoading = false,
                        detail = msg.detail,
                        error = null,
                    )
                is Msg.Failed ->
                    copy(
                        isLoading = false,
                        detail = null,
                        error = msg.message,
                    )
                is Msg.DeleteConfirmVisible -> copy(showDeleteConfirm = msg.visible)
                is Msg.Deleting -> copy(isDeleting = msg.deleting)
            }
    }
}
