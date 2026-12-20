package nolambda.stream.siaran.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import nolambda.stream.siaran.ui.theme.SiaranColors
import nolambda.stream.siaran.ui.theme.SiaranRadius

enum class BroadcastTone { Primary, Neutral, Danger, Live, Warning, ActiveOutline }

@Composable
fun BroadcastButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: BroadcastTone = BroadcastTone.Neutral,
    enabled: Boolean = true,
    compact: Boolean = false,
) {
    val bg = when (tone) {
        BroadcastTone.Primary -> SiaranColors.TealPrimary
        BroadcastTone.Danger -> SiaranColors.RecRed
        BroadcastTone.Live -> SiaranColors.LiveGreen
        BroadcastTone.Warning -> SiaranColors.WarnAmber
        BroadcastTone.ActiveOutline -> SiaranColors.CardSelected
        BroadcastTone.Neutral -> SiaranColors.CardElevated
    }
    val border = when (tone) {
        BroadcastTone.Primary -> SiaranColors.TealActive
        BroadcastTone.Danger -> SiaranColors.RecBright
        BroadcastTone.Live -> SiaranColors.LiveBright
        BroadcastTone.Warning -> SiaranColors.WarnBright
        BroadcastTone.ActiveOutline -> SiaranColors.TealActive
        BroadcastTone.Neutral -> SiaranColors.Border
    }
    val fg = if (enabled) SiaranColors.TextPrimary else SiaranColors.TextDim
    Box(
        modifier = modifier
            .clip(SiaranRadius.Button)
            .background(if (enabled) bg else SiaranColors.DockSurface)
            .border(BorderStroke(1.dp, if (enabled) border else SiaranColors.Border), SiaranRadius.Button)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(
                horizontal = if (compact) 8.dp else 12.dp,
                vertical = if (compact) 5.dp else 8.dp,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = fg,
            fontSize = if (compact) 11.sp else 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun TallyBadge(
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(SiaranRadius.Badge)
            .background(color.copy(alpha = 0.20f))
            .border(1.dp, color, SiaranRadius.Badge)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(SiaranRadius.Badge)
                .background(color),
        )
        Text(
            text = label,
            color = SiaranColors.TextPrimary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
        )
    }
}

@Composable
fun DockPanel(
    title: String,
    modifier: Modifier = Modifier,
    headerAction: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .clip(SiaranRadius.Card)
            .background(SiaranColors.DockSurface)
            .border(1.dp, SiaranColors.Border, SiaranRadius.Card),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SiaranColors.CardElevated)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title.uppercase(),
                color = SiaranColors.TextMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
            )
            if (headerAction != null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    content = headerAction,
                )
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            content = content,
        )
    }
}

/**
 * Broadcast Stereo VU Meter (-60 dB to 0 dB) with IEC green/amber/red zones + peak-hold bar.
 * Supports both Horizontal (Phone Portrait / 3-Col Landscape) and Vertical (Tablet / DeX).
 */
@Composable
fun StereoVuMeterBar(
    magnitudeDb: Float,
    peakDb: Float,
    muted: Boolean,
    modifier: Modifier = Modifier,
    vertical: Boolean = false,
    barThickness: Dp = 6.dp,
) {
    val normMag = if (muted) 0f else ((magnitudeDb.coerceIn(-60f, 0f) + 60f) / 60f)
    val normPeak = if (muted) 0f else ((peakDb.coerceIn(-60f, 0f) + 60f) / 60f)
    // Slight stereo visual differentiation when mono/stereo channel shares magnitude
    val normMagR = (normMag * 0.96f).coerceIn(0f, 1f)

    if (!vertical) {
        Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(barThickness * 2 + 2.dp),
            ) {
                val h = barThickness.toPx()
                val gap = 2.dp.toPx()
                val w = size.width
                val greenEnd = w * (40f / 60f)   // -60..-20 dB
                val yellowEnd = w * (51f / 60f)  // -20..-9 dB

                fun drawChannel(y: Float, level: Float, pk: Float) {
                    drawRoundRect(SiaranColors.VuTrack, Offset(0f, y), Size(w, h), CornerRadius(2f, 2f))
                    val fillW = w * level
                    if (fillW > 0f) {
                        val gW = fillW.coerceAtMost(greenEnd)
                        drawRect(SiaranColors.VuGreen, Offset(0f, y), Size(gW, h))
                        if (fillW > greenEnd) {
                            val yW = (fillW - greenEnd).coerceAtMost(yellowEnd - greenEnd)
                            drawRect(SiaranColors.VuYellow, Offset(greenEnd, y), Size(yW, h))
                        }
                        if (fillW > yellowEnd) {
                            drawRect(SiaranColors.VuRed, Offset(yellowEnd, y), Size(fillW - yellowEnd, h))
                        }
                    }
                    if (pk > 0.02f) {
                        val px = (w * pk).coerceIn(2f, w - 2f)
                        drawRect(SiaranColors.TextPrimary, Offset(px, y), Size(2.dp.toPx(), h))
                    }
                }
                drawChannel(0f, normMag, normPeak)
                drawChannel(h + gap, normMagR, normPeak)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("-60", "-40", "-20", "-9", "0 dB").forEach { tick ->
                    Text(tick, color = SiaranColors.TextDim, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                }
            }
        }
    } else {
        Canvas(
            modifier = modifier
                .width(barThickness * 2 + 3.dp)
                .fillMaxHeight(),
        ) {
            val w = barThickness.toPx()
            val gap = 3.dp.toPx()
            val h = size.height
            val greenH = h * (40f / 60f)
            val yellowH = h * (51f / 60f)

            fun drawVChannel(x: Float, level: Float, pk: Float) {
                drawRoundRect(SiaranColors.VuTrack, Offset(x, 0f), Size(w, h), CornerRadius(2f, 2f))
                val fillH = h * level
                if (fillH > 0f) {
                    val gH = fillH.coerceAtMost(greenH)
                    drawRect(SiaranColors.VuGreen, Offset(x, h - gH), Size(w, gH))
                    if (fillH > greenH) {
                        val yH = (fillH - greenH).coerceAtMost(yellowH - greenH)
                        drawRect(SiaranColors.VuYellow, Offset(x, h - greenH - yH), Size(w, yH))
                    }
                    if (fillH > yellowH) {
                        val rH = fillH - yellowH
                        drawRect(SiaranColors.VuRed, Offset(x, h - fillH), Size(w, rH))
                    }
                }
                if (pk > 0.02f) {
                    val py = (h - h * pk).coerceIn(0f, h - 2f)
                    drawRect(SiaranColors.TextPrimary, Offset(x, py), Size(w, 2.dp.toPx()))
                }
            }
            drawVChannel(0f, normMag, normPeak)
            drawVChannel(w + gap, normMagR, normPeak)
        }
    }
}

@Composable
fun LabeledSlider(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = SiaranColors.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Text(valueText, color = SiaranColors.TealActive, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            valueRange = valueRange,
            onValueChange = onValueChange,
            colors = SliderDefaults.colors(
                thumbColor = SiaranColors.TealActive,
                activeTrackColor = SiaranColors.TealPrimary,
                inactiveTrackColor = SiaranColors.Border,
            ),
        )
    }
}

@Composable
fun BroadcastToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(SiaranRadius.Button)
            .background(SiaranColors.CardElevated)
            .border(1.dp, SiaranColors.Border, SiaranRadius.Button)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, color = SiaranColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            if (!subtitle.isNullOrEmpty()) {
                Text(subtitle, color = SiaranColors.TextMuted, fontSize = 10.sp)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = SiaranColors.TealPrimary,
                uncheckedThumbColor = SiaranColors.TextMuted,
                uncheckedTrackColor = SiaranColors.DockSurface,
                uncheckedBorderColor = SiaranColors.Border,
            ),
        )
    }
}
