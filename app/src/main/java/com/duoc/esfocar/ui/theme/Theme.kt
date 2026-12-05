package com.duoc.esfocar.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = VerdeInstitucionalClaro,
    onPrimary = Color.Black,
    primaryContainer = VerdeInstitucionalOscuro,
    onPrimaryContainer = VerdeContenedor,
    secondary = DoradoClaro,
    onSecondary = Color.Black,
    secondaryContainer = Dorado,
    onSecondaryContainer = DoradoContenedor,
    background = FondoOscuro,
    onBackground = TextoPrincipalOscuro,
    surface = SuperficieOscura,
    onSurface = TextoPrincipalOscuro,
    surfaceVariant = Color(0xFF2D322E),
    onSurfaceVariant = TextoSecundarioOscuro,
    outline = BordeOscuro,
    tertiary = DoradoClaro,
    onTertiary = Color.Black,
    surfaceContainerLowest = Color(0xFF0A0F0C),
    surfaceContainerLow = Color(0xFF151A17),
    surfaceContainer = Color(0xFF1A201C),
    surfaceContainerHigh = Color(0xFF242B26),
    surfaceContainerHighest = Color(0xFF2F3631)
)

private val LightColorScheme = lightColorScheme(
    primary = VerdeInstitucional,
    onPrimary = Color.White,
    primaryContainer = VerdeContenedor,
    onPrimaryContainer = SobreVerdeContenedor,
    secondary = Dorado,
    onSecondary = Color.White,
    secondaryContainer = DoradoContenedor,
    onSecondaryContainer = SobreDoradoContenedor,
    background = FondoClaro,
    onBackground = TextoPrincipalClaro,
    surface = SuperficieClara,
    onSurface = TextoPrincipalClaro,
    surfaceVariant = Color(0xFFE0E5E0),
    onSurfaceVariant = TextoSecundarioClaro,
    outline = BordeClaro,
    tertiary = Dorado,
    onTertiary = Color.White,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF1F4EF),
    surfaceContainer = Color(0xFFE9EFE9),
    surfaceContainerHigh = Color(0xFFE3EAE4),
    surfaceContainerHighest = Color(0xFFDCE4DD)
)

@Composable
fun AppEsfocar_Grupo15Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}