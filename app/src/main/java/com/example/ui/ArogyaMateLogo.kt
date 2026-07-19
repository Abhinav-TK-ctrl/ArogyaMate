package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ArogyaMateLogoEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // 1. Draw Shield Path (vibrant green outline)
        val shieldPath = Path().apply {
            moveTo(w * 0.5f, h * 0.08f)
            // Top curve right
            cubicTo(w * 0.75f, h * 0.05f, w * 0.92f, h * 0.12f, w * 0.92f, h * 0.38f)
            // Bottom curve right to point
            cubicTo(w * 0.92f, h * 0.68f, w * 0.72f, h * 0.88f, w * 0.5f, h * 0.96f)
            // Bottom curve left to point
            cubicTo(w * 0.28f, h * 0.88f, w * 0.08f, h * 0.68f, w * 0.08f, h * 0.38f)
            // Top curve left
            cubicTo(w * 0.08f, h * 0.12f, w * 0.25f, h * 0.05f, w * 0.5f, h * 0.08f)
            close()
        }
        drawPath(
            path = shieldPath,
            color = Color(0xFF10B981), // Vibrant Green
            style = Stroke(width = 2.5f * density)
        )

        // 2. Draw Medical Cross (centered)
        val cx = w * 0.5f
        val cy = h * 0.44f
        val crossWidth = w * 0.44f
        val crossThickness = w * 0.14f

        // Horizontal bar
        drawRoundRect(
            color = Color(0xFF10B981),
            topLeft = Offset(cx - crossWidth / 2, cy - crossThickness / 2),
            size = Size(crossWidth, crossThickness),
            cornerRadius = CornerRadius(2f * density, 2f * density)
        )
        // Vertical bar
        drawRoundRect(
            color = Color(0xFF10B981),
            topLeft = Offset(cx - crossThickness / 2, cy - crossWidth / 2),
            size = Size(crossThickness, crossWidth),
            cornerRadius = CornerRadius(2f * density, 2f * density)
        )

        // 3. Draw Heart in center (white)
        val heartPath = Path().apply {
            val hw = w * 0.16f
            val hh = h * 0.16f
            val hx = cx
            val hy = cy - hh * 0.2f
            moveTo(hx, hy + hh * 0.3f)
            cubicTo(hx - hw / 2, hy - hh * 0.3f, hx - hw, hy, hx, hy + hh * 0.8f)
            cubicTo(hx + hw, hy, hx + hw / 2, hy - hh * 0.3f, hx, hy + hh * 0.3f)
        }
        drawPath(
            path = heartPath,
            color = Color.White
        )

        // 4. Draw neural connections (sky blue nodes branching to the top-right)
        // Node 1
        drawLine(
            color = Color(0xFF0EA5E9),
            start = Offset(cx + crossThickness / 2, cy - crossThickness / 2),
            end = Offset(w * 0.78f, h * 0.24f),
            strokeWidth = 1.2f * density
        )
        drawCircle(
            color = Color(0xFF0EA5E9),
            radius = 2.5f * density,
            center = Offset(w * 0.78f, h * 0.24f)
        )
        // Node 2
        drawLine(
            color = Color(0xFF0EA5E9),
            start = Offset(cx + crossThickness * 0.3f, cy - crossThickness / 2),
            end = Offset(w * 0.65f, h * 0.20f),
            strokeWidth = 1.2f * density
        )
        drawCircle(
            color = Color(0xFF0EA5E9),
            radius = 2.5f * density,
            center = Offset(w * 0.65f, h * 0.20f)
        )

        // 5. Draw leaf outline on bottom-left (green)
        val leafPath = Path().apply {
            val lx = w * 0.15f
            val ly = h * 0.68f
            moveTo(lx, ly)
            // Left curve
            cubicTo(lx - w * 0.10f, ly + h * 0.12f, lx, ly + h * 0.22f, lx + w * 0.12f, ly + h * 0.15f)
            // Right curve back
            cubicTo(lx + w * 0.18f, ly + h * 0.05f, lx + w * 0.12f, ly - h * 0.05f, lx, ly)
            close()
        }
        drawPath(
            path = leafPath,
            color = Color(0xFF059669)
        )

        // Leaf center vein line
        drawLine(
            color = Color.White.copy(alpha = 0.5f),
            start = Offset(w * 0.15f, h * 0.68f),
            end = Offset(w * 0.25f, h * 0.81f),
            strokeWidth = 1f * density
        )

        // 6. Draw magnifying glass at bottom-right (blue)
        val mx = w * 0.74f
        val my = h * 0.74f
        // Ring
        drawCircle(
            color = Color(0xFF0091FF),
            radius = 5.5f * density,
            center = Offset(mx, my),
            style = Stroke(width = 1.8f * density)
        )
        // Handle
        drawLine(
            color = Color(0xFF0091FF),
            start = Offset(mx + 4f * density, my + 4f * density),
            end = Offset(w * 0.90f, h * 0.90f),
            strokeWidth = 2.8f * density
        )
    }
}

@Composable
fun ArogyaMateBrandedLogo(
    modifier: Modifier = Modifier,
    emblemSize: Dp = 44.dp,
    titleColor: Color = Color.White,
    subtitleColor: Color = Color.White.copy(alpha = 0.85f),
    titleFontSize: androidx.compose.ui.unit.TextUnit = 20.sp,
    subtitleFontSize: androidx.compose.ui.unit.TextUnit = 10.sp
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        ArogyaMateLogoEmblem(size = emblemSize)
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = "ArogyaMate",
                fontWeight = FontWeight.ExtraBold,
                color = titleColor,
                fontSize = titleFontSize,
                letterSpacing = 0.4.sp
            )
            Text(
                text = "AI-Powered Health. Trusted Care for All.",
                color = subtitleColor,
                fontSize = subtitleFontSize,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.1.sp
            )
        }
    }
}
