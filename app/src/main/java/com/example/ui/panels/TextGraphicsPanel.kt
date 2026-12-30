package com.example.ui.panels

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TextAnimation
import com.example.data.model.TextFontStyle
import com.example.data.model.TextOverlay
import com.example.ui.components.StudioSlider
import com.example.ui.components.ToolActionChip
import com.example.ui.theme.StudioTheme

private val STICKER_EMOJIS = listOf("🔥", "✨", "😂", "🎬", "⭐", "💎", "🚀", "🎧", "⚡", "❤️", "👑", "💯")
private val TEXT_COLORS = listOf(0xFFFFFFFFL, 0xFF0F172AL, 0xFF2563EBL, 0xFF06B6D4L, 0xFFF97316L, 0xFFEC4899L, 0xFF10B981L)

@Composable
fun TextGraphicsPanel(
    selectedText: TextOverlay?,
    onAddText: () -> Unit,
    onAddSubtitle: () -> Unit,
    onImportWatermark: () -> Unit,
    onAddEmoji: (String) -> Unit,
    onRemoveLastSticker: () -> Unit,
    onUpdateText: ((TextOverlay) -> TextOverlay) -> Unit,
    onDeleteText: () -> Unit
) {
    val palette = StudioTheme.palette
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item { ToolActionChip(Icons.Rounded.TextFields, "Add Text", accent = palette.violet, onClick = onAddText) }
            item { ToolActionChip(Icons.Rounded.ClosedCaption, "Subtitle", accent = palette.primary, onClick = onAddSubtitle) }
            item { ToolActionChip(Icons.Rounded.AddPhotoAlternate, "Logo / Watermark", accent = palette.secondary, onClick = onImportWatermark) }
            if (selectedText != null) {
                item { ToolActionChip(Icons.Rounded.DeleteOutline, "Remove Text", accent = palette.rose, onClick = onDeleteText) }
            }
        }

        if (selectedText != null) {
            OutlinedTextField(
                value = selectedText.text,
                onValueChange = { v -> onUpdateText { it.copy(text = v) } },
                label = { Text("Overlay Copy (Drag on preview to move)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.primary,
                    unfocusedBorderColor = palette.outline,
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary,
                    focusedContainerColor = palette.surface,
                    unfocusedContainerColor = palette.surface
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Text("Typography", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(TextFontStyle.entries) { font ->
                    FilterChip(
                        selected = selectedText.fontStyle == font,
                        onClick = { onUpdateText { it.copy(fontStyle = font) } },
                        label = { Text(font.label, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.violet.copy(alpha = 0.16f),
                            selectedLabelColor = palette.violet,
                            containerColor = palette.surfaceHigh,
                            labelColor = palette.textSecondary
                        )
                    )
                }
            }

            Text("Animation", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(TextAnimation.entries) { anim ->
                    FilterChip(
                        selected = selectedText.animation == anim,
                        onClick = { onUpdateText { it.copy(animation = anim) } },
                        label = { Text(anim.label, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.primaryGlow,
                            selectedLabelColor = palette.primary,
                            containerColor = palette.surfaceHigh,
                            labelColor = palette.textSecondary
                        )
                    )
                }
            }

            Text("Color", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(TEXT_COLORS) { hex ->
                    val chosen = selectedText.colorHex == hex
                    Surface(
                        onClick = { onUpdateText { it.copy(colorHex = hex) } },
                        shape = CircleShape,
                        color = Color(hex),
                        border = BorderStroke(if (chosen) 3.dp else 1.dp, if (chosen) palette.primary else palette.outline),
                        modifier = Modifier.size(36.dp)
                    ) {}
                }
            }

            StudioSlider(
                label = "Text Size",
                value = selectedText.fontSizeSp,
                valueRange = 14f..54f,
                valueLabel = "${selectedText.fontSizeSp.toInt()} sp",
                accentColor = palette.violet,
                onValueChange = { v -> onUpdateText { it.copy(fontSizeSp = v) } }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Outline & Drop Shadow", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
                Switch(
                    checked = selectedText.hasShadow && selectedText.hasOutline,
                    onCheckedChange = { on -> onUpdateText { it.copy(hasShadow = on, hasOutline = on) } }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Stickers & Emojis", style = MaterialTheme.typography.labelLarge, color = palette.textSecondary)
            Text(
                text = "Undo sticker",
                style = MaterialTheme.typography.labelMedium,
                color = palette.rose,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onRemoveLastSticker() }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(STICKER_EMOJIS) { emoji ->
                Surface(
                    onClick = { onAddEmoji(emoji) },
                    shape = RoundedCornerShape(12.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.outline),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(emoji, fontSize = 22.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
    }
}
