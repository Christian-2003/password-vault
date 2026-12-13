package de.christian2003.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color


data class SuccessColorScheme(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color
)

data class NeutralColorScheme(
    val neutral: Color,
    val onNeutral: Color,
    val neutralContainer: Color,
    val onNeutralContainer: Color
)

data class CustomColorScheme(
    val successColors: SuccessColorScheme,
    val neutralColors: NeutralColorScheme,
    val chartColors: List<Color>
)



val customLightScheme = CustomColorScheme(
    successColors = SuccessColorScheme(
        success = successLight,
        onSuccess = onSuccessLight,
        successContainer = successContainerLight,
        onSuccessContainer = onSuccessContainerLight
    ),
    neutralColors = NeutralColorScheme(
        neutral = neutralLight,
        onNeutral = onNeutralLight,
        neutralContainer = neutralContainerLight,
        onNeutralContainer = onNeutralContainerLight
    ),
    chartColors = listOf(
        chartColor1Light,
        chartColor2Light,
        chartColor3Light,
        chartColor4Light,
        chartColor5Light,
        chartColor6Light,
        chartColor7Light,
        chartColor8Light
    )
)

val customDarkScheme = CustomColorScheme(
    successColors = SuccessColorScheme(
        success = successDark,
        onSuccess = onSuccessDark,
        successContainer = successContainerDark,
        onSuccessContainer = onSuccessContainerDark
    ),
    neutralColors = NeutralColorScheme(
        neutral = neutralDark,
        onNeutral = onNeutralDark,
        neutralContainer = neutralContainerDark,
        onNeutralContainer = onNeutralContainerDark
    ),
    chartColors = listOf(
        chartColor1Dark,
        chartColor2Dark,
        chartColor3Dark,
        chartColor4Dark,
        chartColor5Dark,
        chartColor6Dark,
        chartColor7Dark,
        chartColor8Dark
    )
)

val customMediumContrastLightScheme = CustomColorScheme(
    successColors = SuccessColorScheme(
        success = successLightMediumContrast,
        onSuccess = onSuccessLightMediumContrast,
        successContainer = successContainerLightMediumContrast,
        onSuccessContainer = onSuccessContainerLightMediumContrast
    ),
    neutralColors = NeutralColorScheme(
        neutral = neutralLightMediumContrast,
        onNeutral = onNeutralLightMediumContrast,
        neutralContainer = neutralContainerLightMediumContrast,
        onNeutralContainer = onNeutralContainerLightMediumContrast
    ),
    chartColors = listOf(
        chartColor1LightMediumContrast,
        chartColor2LightMediumContrast,
        chartColor3LightMediumContrast,
        chartColor4LightMediumContrast,
        chartColor5LightMediumContrast,
        chartColor6LightMediumContrast,
        chartColor7LightMediumContrast,
        chartColor8LightMediumContrast
    )
)

val customMediumContrastDarkScheme = CustomColorScheme(
    successColors = SuccessColorScheme(
        success = successDarkMediumContrast,
        onSuccess = onSuccessDarkMediumContrast,
        successContainer = successContainerDarkMediumContrast,
        onSuccessContainer = onSuccessContainerDarkMediumContrast
    ),
    neutralColors = NeutralColorScheme(
        neutral = neutralDarkMediumContrast,
        onNeutral = onNeutralDarkMediumContrast,
        neutralContainer = neutralContainerDarkMediumContrast,
        onNeutralContainer = onNeutralContainerDarkMediumContrast
    ),
    chartColors = listOf(
        chartColor1DarkMediumContrast,
        chartColor2DarkMediumContrast,
        chartColor3DarkMediumContrast,
        chartColor4DarkMediumContrast,
        chartColor5DarkMediumContrast,
        chartColor6DarkMediumContrast,
        chartColor7DarkMediumContrast,
        chartColor8DarkMediumContrast
    )
)

val customHighContrastLightScheme = CustomColorScheme(
    successColors = SuccessColorScheme(
        success = successLightHighContrast,
        onSuccess = onSuccessLightHighContrast,
        successContainer = successContainerLightHighContrast,
        onSuccessContainer = onSuccessContainerLightHighContrast
    ),
    neutralColors = NeutralColorScheme(
        neutral = neutralLightHighContrast,
        onNeutral = onNeutralLightHighContrast,
        neutralContainer = neutralContainerLightHighContrast,
        onNeutralContainer = onNeutralContainerLightHighContrast
    ),
    chartColors = listOf(
        chartColor1LightHighContrast,
        chartColor2LightHighContrast,
        chartColor3LightHighContrast,
        chartColor4LightHighContrast,
        chartColor5LightHighContrast,
        chartColor6LightHighContrast,
        chartColor7LightHighContrast,
        chartColor8LightHighContrast
    )
)

val customHighContrastDarkScheme = CustomColorScheme(
    successColors = SuccessColorScheme(
        success = successDarkHighContrast,
        onSuccess = onSuccessDarkHighContrast,
        successContainer = successContainerDarkHighContrast,
        onSuccessContainer = onSuccessContainerDarkHighContrast
    ),
    neutralColors = NeutralColorScheme(
        neutral = neutralDarkHighContrast,
        onNeutral = onNeutralDarkHighContrast,
        neutralContainer = neutralContainerDarkHighContrast,
        onNeutralContainer = onNeutralContainerDarkHighContrast
    ),
    chartColors = listOf(
        chartColor1DarkHighContrast,
        chartColor2DarkHighContrast,
        chartColor3DarkHighContrast,
        chartColor4DarkHighContrast,
        chartColor5DarkHighContrast,
        chartColor6DarkHighContrast,
        chartColor7DarkHighContrast,
        chartColor8DarkHighContrast
    )
)


val LocalCustomColors = staticCompositionLocalOf {
    CustomColorScheme(
        successColors = SuccessColorScheme(
            success = Color.Unspecified,
            onSuccess = Color.Unspecified,
            successContainer = Color.Unspecified,
            onSuccessContainer = Color.Unspecified
        ),
        neutralColors = NeutralColorScheme(
            neutral = Color.Unspecified,
            onNeutral = Color.Unspecified,
            neutralContainer = Color.Unspecified,
            onNeutralContainer = Color.Unspecified
        ),
        chartColors = listOf()
    )
}


val MaterialTheme.customColors: CustomColorScheme
    @Composable get() = LocalCustomColors.current
