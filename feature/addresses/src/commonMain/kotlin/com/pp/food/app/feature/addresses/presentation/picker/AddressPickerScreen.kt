package com.pp.food.app.feature.addresses.presentation.picker

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pp.food.app.domain.address.GeoPoint
import com.pp.food.app.ui.components.FoodPrimaryButton
import com.pp.food.app.ui.components.FoodScaffold
import com.pp.food.app.ui.components.FoodTextField
import com.pp.food.app.ui.components.FoodTopAppBar
import com.pp.food.app.ui.components.foodBottomBarClearance
import com.pp.food.app.ui.components.foodBottomBarInset
import com.pp.food.app.ui.theme.FoodTheme
import com.pp.food.app.ui.theme.FoodTypography
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import org.maplibre.compose.camera.CameraMoveReason
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.CameraState
import org.maplibre.compose.camera.rememberCameraState
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.style.BaseStyle
import org.maplibre.compose.util.ClickResult
import org.maplibre.spatialk.geojson.Position

private const val OPEN_FREE_MAP_STYLE = "https://tiles.openfreemap.org/styles/liberty"
private const val MAP_MIN_ZOOM = 2.0
private const val MAP_MAX_ZOOM = 20.0
private const val MAP_ZOOM_STEP = 1.0

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddressPickerScreen(
    onNavigateHome: () -> Unit,
    viewModel: AddressPickerViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val spacing = FoodTheme.spacing
    val colors = FoodTheme.colors
    val shapes = FoodTheme.shapes
    val suggestionsListState = rememberLazyListState()

    LaunchedEffect(viewModel) {
        viewModel.labels.collectLatest { label ->
            when (label) {
                AddressPickerStore.Label.NavigateHome -> onNavigateHome()
            }
        }
    }

    val cameraState = rememberCameraState(
        firstPosition = CameraPosition(
            target = Position(longitude = state.pin.longitude, latitude = state.pin.latitude),
            zoom = 14.0,
        ),
    )
    val scope = rememberCoroutineScope()

    LaunchedEffect(state.cameraEpoch) {
        cameraState.animateTo(
            CameraPosition(
                target = Position(longitude = state.pin.longitude, latitude = state.pin.latitude),
                zoom = 15.0,
            ),
        )
    }

    // Center pin: when the user finishes panning/zooming, reverse-geocode the map center.
    LaunchedEffect(cameraState, viewModel) {
        snapshotFlow { cameraState.isCameraMoving }
            .distinctUntilChanged()
            .collect { moving ->
                if (!moving && cameraState.moveReason == CameraMoveReason.GESTURE) {
                    val target = cameraState.position.target
                    viewModel.onIntent(
                        AddressPickerStore.Intent.PinChanged(
                            point = GeoPoint(
                                latitude = target.latitude,
                                longitude = target.longitude,
                            ),
                            resolveAddress = true,
                            moveCamera = false,
                        ),
                    )
                }
            }
    }

    FoodScaffold(
        topBar = {
            FoodTopAppBar(
                title = "Выбор адреса",
                navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
                onNavigationClick = onNavigateHome,
            )
        },
    ) { innerPadding ->
        val bottomBarInset = foodBottomBarInset()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = spacing.lg),
            ) {
                FoodTextField(
                    value = state.query,
                    onValueChange = { viewModel.onIntent(AddressPickerStore.Intent.QueryChanged(it)) },
                    modifier = Modifier.padding(top = spacing.md),
                    label = "Поиск адреса в Беларуси",
                )
                if (state.suggestions.isNotEmpty()) {
                    LazyColumn(
                        state = suggestionsListState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(spacing.suggestionPanel)
                            .padding(top = spacing.xs),
                    ) {
                        items(
                            state.suggestions,
                            key = { it.label + it.point.latitude + it.point.longitude },
                        ) { item ->
                            Text(
                                text = item.label,
                                style = FoodTypography.bodyLarge,
                                color = colors.onSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.onIntent(
                                            AddressPickerStore.Intent.SuggestionSelected(item),
                                        )
                                    }
                                    .padding(horizontal = spacing.xs, vertical = spacing.md),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(top = spacing.md)
                        .clip(shapes.lg),
                ) {
                    MaplibreMap(
                        modifier = Modifier.fillMaxSize(),
                        baseStyle = BaseStyle.Uri(OPEN_FREE_MAP_STYLE),
                        cameraState = cameraState,
                        onMapClick = { position, _ ->
                            viewModel.onIntent(
                                AddressPickerStore.Intent.PinChanged(
                                    point = GeoPoint(
                                        latitude = position.latitude,
                                        longitude = position.longitude,
                                    ),
                                    resolveAddress = true,
                                    moveCamera = true,
                                ),
                            )
                            ClickResult.Consume
                        },
                    )
                    Text(
                        text = "📍",
                        style = FoodTypography.headlineSmall,
                        modifier = Modifier.align(Alignment.Center),
                    )
                    if (state.isResolving) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(spacing.md)
                                .size(spacing.iconMd),
                            color = colors.primary,
                        )
                    }
                    MapZoomControls(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(spacing.md)
                            .padding(bottom = bottomBarInset),
                        onZoomIn = {
                            scope.launch { cameraState.zoomBy(MAP_ZOOM_STEP) }
                        },
                        onZoomOut = {
                            scope.launch { cameraState.zoomBy(-MAP_ZOOM_STEP) }
                        },
                    )
                    Text(
                        text = "OpenFreeMap · OSM · Photon",
                        style = FoodTypography.labelSmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(spacing.sm)
                            .padding(bottom = bottomBarInset + spacing.buttonHeight + spacing.lg),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = spacing.lg)
                    .foodBottomBarClearance()
                    .padding(bottom = spacing.lg),
            ) {
                state.error?.let {
                    Text(
                        text = it,
                        color = colors.error,
                        style = FoodTypography.bodyMedium,
                        modifier = Modifier.padding(bottom = spacing.sm),
                    )
                }
                FoodPrimaryButton(
                    text = if (state.isSaving) "Сохранение…" else "Сохранить",
                    onClick = { viewModel.onIntent(AddressPickerStore.Intent.Save) },
                    enabled = state.canSave,
                    icon = Icons.Filled.MyLocation,
                )
            }
        }
    }
}

@Composable
private fun MapZoomControls(
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = FoodTheme.spacing
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        MapZoomButton(
            icon = Icons.Filled.Add,
            contentDescription = "Приблизить",
            onClick = onZoomIn,
        )
        MapZoomButton(
            icon = Icons.Filled.Remove,
            contentDescription = "Отдалить",
            onClick = onZoomOut,
        )
    }
}

@Composable
private fun MapZoomButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val colors = FoodTheme.colors
    val spacing = FoodTheme.spacing
    val shapes = FoodTheme.shapes
    Box(
        modifier = Modifier
            .size(spacing.touch)
            .shadow(
                elevation = FoodTheme.elevation.sm,
                shape = shapes.md,
                clip = false,
                ambientColor = colors.scrim.copy(alpha = 0.08f),
                spotColor = colors.scrim.copy(alpha = 0.12f),
            )
            .clip(shapes.md)
            .background(colors.surfaceRaised)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = colors.primary,
            modifier = Modifier.size(spacing.iconMd),
        )
    }
}

private suspend fun CameraState.zoomBy(delta: Double) {
    val current = position
    val nextZoom = (current.zoom + delta).coerceIn(MAP_MIN_ZOOM, MAP_MAX_ZOOM)
    if (nextZoom == current.zoom) return
    animateTo(current.copy(zoom = nextZoom))
}
