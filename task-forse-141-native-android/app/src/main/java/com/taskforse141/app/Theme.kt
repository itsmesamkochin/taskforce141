package com.taskforse141.app

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class GlassPalette(
    val bg: Color,
    val card: Color,
    val cardElevated: Color,
    val recessed: Color,
    val dockBg: Color,
    val modalBg: Color,
    val border: Color,
    val rimTop: Color,
    val textMain: Color,
    val textMuted: Color,
    val textInverse: Color,
    val ctaBg: Color,
    val segActiveBg: Color,
    val segActiveText: Color,
    val success: Color,
    val successSoft: Color,
    val successBorder: Color,
    val danger: Color,
    val dangerBg: Color,
    val dangerBorder: Color
)

@Immutable
data class DensityTokens(
    val cardPadding: Dp,
    val fieldGap: Dp,
    val sectionGap: Dp
)

fun paletteFor(mode: AppThemeMode): GlassPalette = when (mode) {
    AppThemeMode.AMOLED -> GlassPalette(
        bg = Color(0xFF000000),
        card = Color(0xFF0E0F12),
        cardElevated = Color(0xFF1A1C22),
        recessed = Color(0xFF18191E),
        dockBg = Color(0xEE0B0C0F),
        modalBg = Color(0xFF101115),
        border = Color(0x28FFFFFF),
        rimTop = Color(0x3DFFFFFF),
        textMain = Color(0xFFFFFFFF),
        textMuted = Color(0xFFA1A8B5),
        textInverse = Color(0xFF000000),
        ctaBg = Color(0xFFF3F5F9),
        segActiveBg = Color(0xFFF5F5F5),
        segActiveText = Color(0xFF000000),
        success = Color(0xFF22C55E),
        successSoft = Color(0x2622C55E),
        successBorder = Color(0x6B22C55E),
        danger = Color(0xFFF87171),
        dangerBg = Color(0x1FEF4444),
        dangerBorder = Color(0x61EF4444)
    )

    AppThemeMode.OLD -> GlassPalette(
        bg = Color(0xFFE6DEC8),
        card = Color(0xFFF7F1E1),
        cardElevated = Color(0xFFFCF8EE),
        recessed = Color(0xFFDDD3BA),
        dockBg = Color(0xF0F4ECDA),
        modalBg = Color(0xFFF6EFE0),
        border = Color(0x2E3D2E1E),
        rimTop = Color(0xCCFFFDF7),
        textMain = Color(0xFF2C2216),
        textMuted = Color(0xFF6B5840),
        textInverse = Color(0xFFFAF5E8),
        ctaBg = Color(0xFF3D2E1E),
        segActiveBg = Color(0xFF3D2E1E),
        segActiveText = Color(0xFFFAF5E8),
        success = Color(0xFF2F6F3E),
        successSoft = Color(0x242F6F3E),
        successBorder = Color(0x662F6F3E),
        danger = Color(0xFFB93829),
        dangerBg = Color(0x1AB93829),
        dangerBorder = Color(0x57B93829)
    )

    AppThemeMode.BW -> GlassPalette(
        bg = Color(0xFFFFFFFF),
        card = Color(0xFFF6F6F6),
        cardElevated = Color(0xFFEBEBEB),
        recessed = Color(0xFFEAEAEA),
        dockBg = Color(0xF5F8F8F8),
        modalBg = Color(0xFFFFFFFF),
        border = Color(0x38000000),
        rimTop = Color(0x24000000),
        textMain = Color(0xFF000000),
        textMuted = Color(0xFF4A4A4A),
        textInverse = Color(0xFFFFFFFF),
        ctaBg = Color(0xFF000000),
        segActiveBg = Color(0xFF000000),
        segActiveText = Color(0xFFFFFFFF),
        success = Color(0xFF111111),
        successSoft = Color(0x14000000),
        successBorder = Color(0x6B000000),
        danger = Color(0xFF000000),
        dangerBg = Color(0x14000000),
        dangerBorder = Color(0x6B000000)
    )
}

fun densityFor(mode: SpacingMode): DensityTokens = when (mode) {
    SpacingMode.COMPACT -> DensityTokens(cardPadding = 12.dp, fieldGap = 8.dp, sectionGap = 10.dp)
    SpacingMode.NORMAL -> DensityTokens(cardPadding = 15.dp, fieldGap = 12.dp, sectionGap = 13.dp)
    SpacingMode.SPACIOUS -> DensityTokens(cardPadding = 18.dp, fieldGap = 16.dp, sectionGap = 16.dp)
}
