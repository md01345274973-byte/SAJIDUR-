package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.StudioTheme

@Composable
fun SajidurBrandMark(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val palette = StudioTheme.palette
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val previewPainter = if (LocalInspectionMode.current) {
            painterResource(R.drawable.img_sajidur_logo_new)
        } else null
        Surface(
            shape = RoundedCornerShape(11.dp),
            shadowElevation = if (palette.isDark) 0.dp else 4.dp,
            border = BorderStroke(
                1.dp,
                Brush.linearGradient(listOf(BrandBlue.copy(alpha = 0.35f), BrandAmber.copy(alpha = 0.35f)))
            ),
            color = Color.White,
            modifier = Modifier.size(if (compact) 32.dp else 42.dp)
        ) {
            AsyncImage(
                model = R.drawable.img_sajidur_logo_new,
                contentDescription = "Sajidur Pro logo",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop
            )
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "SAJIDUR",
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (compact) 14.sp else 18.sp,
                    letterSpacing = 0.9.sp,
                    color = palette.textPrimary
                )
                Spacer(Modifier.width(5.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(Brush.horizontalGradient(listOf(BrandBlue, BrandCyan, BrandAmber)))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "PRO",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 9.sp,
                        letterSpacing = 0.8.sp,
                        color = Color.White
                    )
                }
            }
            if (!compact) {
                Text(
                    text = "VIDEO EDITOR",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 8.5.sp,
                    letterSpacing = 2.2.sp,
                    color = palette.primary
                )
            }
        }
    }
}

@Composable
fun StudioSlider(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: (() -> Unit)? = null,
    valueLabel: String? = null,
    accentColor: Color? = null,
    modifier: Modifier = Modifier
) {
    val palette = StudioTheme.palette
    val accent = accentColor ?: palette.primary
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = palette.textSecondary
            )
            Text(
                text = valueLabel ?: formatSliderVal(value, valueRange),
                fontFamily = JetBrainsMonoFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = accent
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = palette.surfaceHighest
            ),
            modifier = Modifier.height(34.dp)
        )
    }
}

private fun formatSliderVal(value: Float, range: ClosedFloatingPointRange<Float>): String {
    return if (range.start < 0f) {
        val pct = (value * 100).toInt()
        if (pct > 0) "+$pct" else "$pct"
    } else {
        "${(value * 100).toInt()}%"
    }
}

@Composable
fun ToolActionChip(
    icon: ImageVector,
    label: String,
    selected: Boolean = false,
    accent: Color? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = StudioTheme.palette
    val color = accent ?: palette.primary
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) color.copy(alpha = 0.14f) else palette.surfaceHigh,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) color else palette.outline
        ),
        modifier = modifier.height(48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) color else palette.textSecondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (selected) color else palette.textPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
fun StudioBadge(
    text: String,
    color: Color? = null,
    modifier: Modifier = Modifier
) {
    val accent = color ?: StudioTheme.palette.primary
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(7.dp))
            .background(accent.copy(alpha = 0.14f))
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            fontFamily = JetBrainsMonoFamily,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = accent
        )
    }
}
