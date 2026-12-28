package com.pp.food.app.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import com.pp.food.app.ui.theme.FoodTheme

@Composable
fun FoodScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    containerColor: Color = FoodTheme.colors.background,
    contentWindowInsets: WindowInsets = WindowInsets(0, 0, 0, 0),
    /**
     * Pass [rememberFoodAppBarScrollBehavior].nestedScrollConnection together with the same
     * behavior on [FoodTopAppBar] to hide the AppBar while content scrolls.
     */
    nestedScrollConnection: NestedScrollConnection? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = if (nestedScrollConnection != null) {
            modifier.nestedScroll(nestedScrollConnection)
        } else {
            modifier
        },
        topBar = topBar,
        bottomBar = bottomBar,
        floatingActionButton = floatingActionButton,
        containerColor = containerColor,
        contentWindowInsets = contentWindowInsets,
        content = content,
    )
}

/**
 * Adds [LocalFoodBottomBarInset] to a screen's existing bottom [PaddingValues].
 * Use this on scroll `contentPadding`. Do not pad the feature viewport with the inset.
 */
@Composable
fun PaddingValues.withFoodBottomBarInset(): PaddingValues {
    val layoutDirection = LocalLayoutDirection.current
    val bottomInset = LocalFoodBottomBarInset.current
    return PaddingValues(
        start = calculateStartPadding(layoutDirection),
        top = calculateTopPadding(),
        end = calculateEndPadding(layoutDirection),
        bottom = calculateBottomPadding() + bottomInset,
    )
}

/** Extra bottom padding so a pinned action or empty/loading/error state clears the floating bar. */
@Composable
fun Modifier.foodBottomBarClearance(): Modifier =
    padding(bottom = LocalFoodBottomBarInset.current)

@Composable
fun foodBottomBarInset(): Dp = LocalFoodBottomBarInset.current

