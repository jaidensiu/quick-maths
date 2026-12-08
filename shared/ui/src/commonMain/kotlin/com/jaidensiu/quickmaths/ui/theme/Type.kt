@file:OptIn(ExperimentalTextApi::class)

package com.jaidensiu.quickmaths.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.jaidensiu.quickmaths.resources.Res
import com.jaidensiu.quickmaths.resources.fredoka
import org.jetbrains.compose.resources.Font

@Composable
private fun fredoka(weight: FontWeight) = Font(
    resource = Res.font.fredoka,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(value = weight.weight)),
)

@Composable
private fun fredokaFamily() = FontFamily(
    fonts = arrayOf(
        fredoka(weight = FontWeight.Light),
        fredoka(weight = FontWeight.Normal),
        fredoka(weight = FontWeight.Medium),
        fredoka(weight = FontWeight.SemiBold),
        fredoka(weight = FontWeight.Bold),
    ),
)

private val baseline = Typography()

@Composable
internal fun quickMathsTypography(): Typography {
    val fredoka = fredokaFamily()
    return Typography(
        displayLarge = baseline.displayLarge.copy(fontFamily = fredoka),
        displayMedium = baseline.displayMedium.copy(fontFamily = fredoka),
        displaySmall = baseline.displaySmall.copy(fontFamily = fredoka),
        headlineLarge = baseline.headlineLarge.copy(fontFamily = fredoka),
        headlineMedium = baseline.headlineMedium.copy(fontFamily = fredoka),
        headlineSmall = baseline.headlineSmall.copy(fontFamily = fredoka),
        titleLarge = baseline.titleLarge.copy(fontFamily = fredoka),
        titleMedium = baseline.titleMedium.copy(fontFamily = fredoka),
        titleSmall = baseline.titleSmall.copy(fontFamily = fredoka),
        bodyLarge = baseline.bodyLarge.copy(fontFamily = fredoka),
        bodyMedium = baseline.bodyMedium.copy(fontFamily = fredoka),
        bodySmall = baseline.bodySmall.copy(fontFamily = fredoka),
        labelLarge = baseline.labelLarge.copy(fontFamily = fredoka),
        labelMedium = baseline.labelMedium.copy(fontFamily = fredoka),
        labelSmall = baseline.labelSmall.copy(fontFamily = fredoka),
    )
}
