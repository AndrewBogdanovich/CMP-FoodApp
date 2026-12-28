package com.pp.food.app.ui.components

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitInteropInteractionMode
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.viewinterop.UIKitView
import com.pp.food.app.ui.theme.FoodTheme
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import platform.Foundation.NSAttributedString
import platform.Foundation.NSProcessInfo
import platform.Foundation.create
import platform.UIKit.NSDirectionalRectEdgeTop
import platform.UIKit.NSFontAttributeName
import platform.UIKit.NSForegroundColorAttributeName
import platform.UIKit.NSLayoutConstraint
import platform.UIKit.NSLineBreakByClipping
import platform.UIKit.UIAction
import platform.UIKit.UIButton
import platform.UIKit.UIButtonConfiguration
import platform.UIKit.UIButtonConfigurationSize
import platform.UIKit.UIColor
import platform.UIKit.UIFont
import platform.UIKit.UIGlassEffect
import platform.UIKit.UIGlassEffectStyle
import platform.UIKit.UIImage
import platform.UIKit.UIImageSymbolConfiguration
import platform.UIKit.UILayoutConstraintAxisHorizontal
import platform.UIKit.UIStackView
import platform.UIKit.UIStackViewAlignmentFill
import platform.UIKit.UIStackViewDistributionFillEqually
import platform.UIKit.UIUserInterfaceStyle
import platform.UIKit.UIVisualEffectView
import platform.UIKit.NSDirectionalEdgeInsetsMake


@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun rememberFoodLiquidGlassAvailable(): Boolean {
    return remember {
        NSProcessInfo.processInfo.operatingSystemVersion.useContents {
            majorVersion >= 26L
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class, ExperimentalForeignApi::class)
@Composable
actual fun FoodLiquidGlassNavigationBar(
    items: List<FoodNavItem>,
    modifier: Modifier,
) {
    val colors = FoodTheme.colors
    val selectedColor = colors.primary
    val unselectedColor = colors.onSurfaceVariant
    val isLight = colors.isLight
    val holder = remember { LiquidGlassBarHolder() }
    holder.clicks = items.map { it.onClick }

    UIKitView(
        factory = { holder.createView() },
        modifier = modifier.height(FoodNavigationBarContentHeight),
        update = {
            holder.update(
                items = items,
                selectedColor = selectedColor,
                unselectedColor = unselectedColor,
                isLight = isLight,
            )
        },
        properties = UIKitInteropProperties(
            interactionMode = UIKitInteropInteractionMode.NonCooperative,
            isNativeAccessibilityEnabled = true,
            placedAsOverlay = true,
        ),
    )
}

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
private class LiquidGlassBarHolder {
    var clicks: List<() -> Unit> = emptyList()
    private val buttons = mutableListOf<UIButton>()
    private lateinit var effectView: UIVisualEffectView

    fun createView(): UIVisualEffectView {
        val glass = UIGlassEffect.effectWithStyle(UIGlassEffectStyle.UIGlassEffectStyleRegular)
        glass.interactive = true
        effectView = UIVisualEffectView(glass)
        effectView.layer.cornerRadius = 28.0
        effectView.clipsToBounds = true

        val stack = UIStackView()
        stack.axis = UILayoutConstraintAxisHorizontal
        stack.distribution = UIStackViewDistributionFillEqually
        stack.alignment = UIStackViewAlignmentFill
        stack.translatesAutoresizingMaskIntoConstraints = false
        effectView.contentView.addSubview(stack)
        NSLayoutConstraint.activateConstraints(
            listOf(
                stack.leadingAnchor.constraintEqualToAnchor(effectView.contentView.leadingAnchor),
                stack.trailingAnchor.constraintEqualToAnchor(effectView.contentView.trailingAnchor),
                stack.topAnchor.constraintEqualToAnchor(effectView.contentView.topAnchor),
                stack.bottomAnchor.constraintEqualToAnchor(effectView.contentView.bottomAnchor),
            ),
        )

        repeat(4) { index ->
            val button = UIButton.buttonWithConfiguration(
                configuration = UIButtonConfiguration.plainButtonConfiguration(),
                primaryAction = UIAction.actionWithHandler {
                    clicks.getOrNull(index)?.invoke()
                },
            )
            buttons += button
            stack.addArrangedSubview(button)
        }
        return effectView
    }

    fun update(
        items: List<FoodNavItem>,
        selectedColor: Color,
        unselectedColor: Color,
        isLight: Boolean,
    ) {
        // In-app Dark does not change the window trait, so the glass view
        // has to follow FoodTheme or the labels lose contrast.
        effectView.overrideUserInterfaceStyle = if (isLight) {
            UIUserInterfaceStyle.UIUserInterfaceStyleLight
        } else {
            UIUserInterfaceStyle.UIUserInterfaceStyleDark
        }
        items.forEachIndexed { index, item ->
            val button = buttons.getOrNull(index) ?: return@forEachIndexed
            val tint = (if (item.selected) selectedColor else unselectedColor).toUiColor()
            val config = UIButtonConfiguration.plainButtonConfiguration()
            config.buttonSize = UIButtonConfigurationSize.UIButtonConfigurationSizeMini
            config.contentInsets = NSDirectionalEdgeInsetsMake(2.0, 2.0, 2.0, 2.0)
            config.attributedTitle = NSAttributedString.create(
                string = item.label,
                attributes = mapOf(
                    NSFontAttributeName to UIFont.systemFontOfSize(11.0),
                    NSForegroundColorAttributeName to tint,
                ),
            )
            config.titleLineBreakMode = NSLineBreakByClipping
            config.image = UIImage.systemImageNamed(symbolName(item.label, item.selected))
            config.preferredSymbolConfigurationForImage =
                UIImageSymbolConfiguration.configurationWithPointSize(16.0)
            config.imagePlacement = NSDirectionalRectEdgeTop
            config.imagePadding = 2.0
            config.baseForegroundColor = tint
            button.configuration = config
        }
    }
}

private fun symbolName(label: String, selected: Boolean): String {
    val base = when (label) {
        "Рецепты" -> "house"
        "Каталог" -> "storefront"
        "Адрес" -> "mappin.and.ellipse"
        else -> "gearshape"
    }
    return if (selected && base != "mappin.and.ellipse") "$base.fill" else base
}

private fun Color.toUiColor(): UIColor =
    UIColor(
        red = red.toDouble(),
        green = green.toDouble(),
        blue = blue.toDouble(),
        alpha = alpha.toDouble(),
    )
