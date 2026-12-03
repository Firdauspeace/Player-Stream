package com.playerstream.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.playerstream.app.apps.StreamApp
import com.playerstream.app.ui.theme.Inter
import com.playerstream.app.ui.theme.PsColors

/** App glyphs drawn in the mockup's style (not official logos). */
@Composable
fun AppIcon(app: StreamApp, modifier: Modifier = Modifier, size: Dp = 72.dp) {
    val shape = RoundedCornerShape(size * 0.3f)
    Box(
        modifier
            .size(size)
            .clip(shape)
            .background(Color.White.copy(alpha = 0.04f))
            .border(1.dp, Color.White.copy(alpha = 0.07f), shape),
        contentAlignment = Alignment.Center,
    ) {
        val glyph = size * 0.5f
        when (app) {
            StreamApp.GOOGLE -> Letter("G", glyph, Brush.linearGradient(listOf(PsColors.Google, Color(0xFF81C995), Color(0xFFFDD663), Color(0xFFF28B82))), FontWeight.Bold)
            StreamApp.NETFLIX -> Letter("N", glyph, Brush.linearGradient(listOf(PsColors.Netflix, PsColors.Netflix)), FontWeight.ExtraBold)
            else -> Canvas(Modifier.size(glyph)) { drawGlyph(app) }
        }
    }
}

@Composable
private fun Letter(text: String, size: Dp, brush: Brush, weight: FontWeight) {
    val sp = (size.value * 1.05f).sp
    Text(text, style = TextStyle(brush = brush, fontSize = sp, fontWeight = weight, fontFamily = Inter, lineHeight = sp))
}

private fun parse(d: String): Path = PathParser().parsePathString(d).toPath()

private val notePath by lazy { parse("M10.5 9.5v7.2a2.8 2.8 0 1 1-2.8-2.8M10.5 9.5V3.5c.4 2.4 2.2 4.2 4.8 4.4") }
private val pinPath by lazy { parse("M12 21s-7-6.2-7-11.5A7 7 0 0 1 19 9.5C19 14.8 12 21 12 21z") }
private val ytmNote by lazy { parse("M15 11.5v10.2a3 3 0 1 1-2-2.8V11.5l10-2v9.2a3 3 0 1 1-2-2.8v-4.6z") }

private fun DrawScope.drawGlyph(app: StreamApp) {
    val unit = size.minDimension / 24f
    fun stroke(w: Float) = Stroke(width = w * unit, cap = StrokeCap.Round, join = StrokeJoin.Round)
    when (app) {
        StreamApp.MAPS -> scale(unit, unit, pivot = Offset.Zero) {
            drawPath(pinPath, PsColors.Maps, style = Stroke(2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawCircle(PsColors.Google, radius = 2.6f, center = Offset(12f, 9.5f))
        }
        StreamApp.YOUTUBE -> {
            val w = size.width; val h = w * 28f / 38f; val top = (size.height - h) / 2
            drawRoundRect(PsColors.YouTube, Offset(0f, top), Size(w, h), CornerRadius(w * 0.21f))
            val tri = Path().apply {
                moveTo(w * 0.395f, top + h * 0.30f); lineTo(w * 0.395f, top + h * 0.70f); lineTo(w * 0.645f, top + h * 0.5f); close()
            }
            drawPath(tri, Color.White)
        }
        StreamApp.YOUTUBE_MUSIC -> scale(size.width / 36f, size.width / 36f, pivot = Offset.Zero) {
            drawCircle(PsColors.YouTubeMusic, radius = 17f, center = Offset(18f, 18f))
            drawPath(ytmNote, Color.White)
        }
        StreamApp.TIKTOK -> scale(unit, unit, pivot = Offset.Zero) {
            translate(-0.8f, -0.6f) { drawPath(notePath, PsColors.TikTok, style = Stroke(2.4f, cap = StrokeCap.Round, join = StrokeJoin.Round)) }
            translate(0.8f, 0.6f) { drawPath(notePath, Color(0xFFFE2C55), style = Stroke(2.4f, cap = StrokeCap.Round, join = StrokeJoin.Round)) }
            drawPath(notePath, Color.White, style = Stroke(2.4f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        else -> drawCircle(app.accent, style = stroke(2f))
    }
}
