package com.poe.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

/**
 * Минималистичные линейные иконки кухонной техники, нарисованные кодом.
 * Рисуются в координатах 48x48 и масштабируются под размер composable.
 */
@Composable
fun EquipmentIcon(id: String, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val s = size.minDimension / 48f
        val stroke = Stroke(width = 3f * s, cap = StrokeCap.Round)
        fun sx(v: Float) = v * s
        fun pt(x: Float, y: Float) = Offset(sx(x), sx(y))

        fun rrect(x: Float, y: Float, w: Float, h: Float, r: Float = 4f) =
            drawRoundRect(
                color = color,
                topLeft = pt(x, y),
                size = Size(sx(w), sx(h)),
                cornerRadius = CornerRadius(sx(r), sx(r)),
                style = stroke
            )

        fun line(x1: Float, y1: Float, x2: Float, y2: Float) =
            drawLine(color, pt(x1, y1), pt(x2, y2), strokeWidth = stroke.width, cap = StrokeCap.Round)

        fun circle(cx: Float, cy: Float, r: Float, filled: Boolean = false) =
            drawCircle(
                color = color,
                radius = sx(r),
                center = pt(cx, cy),
                style = if (filled) androidx.compose.ui.graphics.drawscope.Fill else stroke
            )

        when (id) {
            "oven" -> {
                rrect(6f, 10f, 36f, 30f)
                line(6f, 18f, 42f, 18f)
                circle(13f, 14f, 1.8f, filled = true)
                circle(20f, 14f, 1.8f, filled = true)
                rrect(13f, 23f, 22f, 11f, 2f)
            }
            "microwave" -> {
                rrect(5f, 12f, 38f, 24f)
                rrect(10f, 17f, 20f, 14f, 2f)
                line(35f, 17f, 35f, 31f)
                circle(39f, 20f, 1.5f, filled = true)
                circle(39f, 27f, 1.5f, filled = true)
            }
            "blender" -> {
                line(16f, 6f, 32f, 6f)          // крышка
                line(18f, 6f, 21f, 26f)          // стенки стакана
                line(30f, 6f, 27f, 26f)
                line(21f, 26f, 27f, 26f)         // дно стакана
                rrect(16f, 28f, 16f, 12f, 3f)    // база
                circle(24f, 34f, 2f, filled = true)
            }
            "mixer" -> {
                rrect(8f, 12f, 24f, 12f, 6f)     // корпус
                line(32f, 18f, 40f, 18f)         // ручка
                line(16f, 24f, 16f, 34f)         // венчики
                line(22f, 24f, 22f, 34f)
                circle(16f, 37f, 3f)
                circle(22f, 37f, 3f)
            }
            "multicooker" -> {
                rrect(8f, 16f, 32f, 22f, 5f)
                line(8f, 22f, 40f, 22f)
                circle(24f, 13f, 3f)             // клапан крышки
                line(6f, 26f, 8f, 26f)           // ручки
                line(40f, 26f, 42f, 26f)
            }
            "steamer" -> {
                rrect(10f, 8f, 28f, 9f, 3f)
                rrect(10f, 19f, 28f, 9f, 3f)
                rrect(10f, 30f, 28f, 10f, 3f)
                line(20f, 4f, 28f, 4f)           // ручка
            }
            "grater" -> {
                val p = Path().apply {
                    moveTo(sx(18f), sx(6f)); lineTo(sx(30f), sx(6f))
                    lineTo(sx(36f), sx(42f)); lineTo(sx(12f), sx(42f))
                    close()
                }
                drawPath(p, color, style = stroke)
                circle(21f, 16f, 1.3f, filled = true)
                circle(27f, 16f, 1.3f, filled = true)
                circle(20f, 25f, 1.3f, filled = true)
                circle(28f, 25f, 1.3f, filled = true)
                circle(24f, 33f, 1.3f, filled = true)
            }
            "whisk" -> {
                line(24f, 4f, 24f, 16f)          // ручка
                drawArc(color, 0f, 360f, false, pt(15f, 16f), Size(sx(18f), sx(26f)), style = stroke)
                drawArc(color, 0f, 360f, false, pt(19f, 16f), Size(sx(10f), sx(26f)), style = stroke)
            }
            "grill" -> {
                drawArc(color, 0f, 180f, false, pt(10f, 12f), Size(sx(28f), sx(24f)), style = stroke)
                line(10f, 24f, 38f, 24f)
                line(16f, 30f, 12f, 42f)         // ножки
                line(32f, 30f, 36f, 42f)
                line(14f, 18f, 34f, 18f)         // решётка
            }
            "baking_form" -> {
                val p = Path().apply {
                    moveTo(sx(10f), sx(14f)); lineTo(sx(38f), sx(14f))
                    lineTo(sx(34f), sx(36f)); lineTo(sx(14f), sx(36f))
                    close()
                }
                drawPath(p, color, style = stroke)
                line(10f, 20f, 38f, 20f)
            }
            "food_processor" -> {
                rrect(14f, 8f, 20f, 20f, 4f)     // чаша
                line(24f, 28f, 24f, 33f)
                rrect(16f, 33f, 16f, 9f, 3f)     // база
                line(18f, 18f, 30f, 18f)         // нож
                line(30f, 8f, 36f, 8f)           // толкатель
            }
            "juicer" -> {
                drawArc(color, 180f, 180f, false, pt(12f, 8f), Size(sx(24f), sx(16f)), style = stroke)
                line(24f, 16f, 24f, 22f)
                rrect(16f, 24f, 16f, 16f, 3f)    // стакан
            }
            "toaster" -> {
                rrect(8f, 14f, 32f, 22f, 5f)
                line(16f, 20f, 22f, 20f)         // слоты
                line(26f, 20f, 32f, 20f)
                line(40f, 24f, 44f, 24f)         // рычаг
                line(14f, 36f, 14f, 40f)
                line(34f, 36f, 34f, 40f)
            }
            "air_fryer" -> {
                rrect(10f, 6f, 28f, 36f, 6f)
                line(10f, 16f, 38f, 16f)         // панель
                circle(24f, 11f, 2f, filled = true)
                rrect(16f, 22f, 16f, 12f, 3f)    // корзина
                line(20f, 28f, 28f, 28f)         // ручка корзины
            }
            "pressure_cooker" -> {
                rrect(9f, 16f, 30f, 20f, 5f)
                line(9f, 21f, 39f, 21f)
                circle(24f, 12f, 3f)             // клапан
                line(24f, 15f, 24f, 16f)
                line(5f, 24f, 9f, 24f)
                line(39f, 24f, 43f, 24f)
            }
            "electric_grill" -> {
                val top = Path().apply {
                    moveTo(sx(10f), sx(20f)); lineTo(sx(34f), sx(12f))
                    lineTo(sx(40f), sx(18f)); lineTo(sx(16f), sx(26f)); close()
                }
                drawPath(top, color, style = stroke)
                line(12f, 32f, 38f, 32f)         // нижняя плита
                line(38f, 32f, 42f, 38f)
                line(12f, 32f, 8f, 38f)
            }
            "rice_cooker" -> {
                drawArc(color, 180f, 180f, false, pt(12f, 10f), Size(sx(24f), sx(14f)), style = stroke)
                rrect(10f, 17f, 28f, 19f, 5f)
                line(6f, 22f, 10f, 22f)
                line(38f, 22f, 42f, 22f)
                line(20f, 4f, 20f, 7f)           // пар
                line(28f, 4f, 28f, 7f)
            }
            "waffle_maker" -> {
                rrect(10f, 10f, 28f, 24f, 5f)
                line(19f, 10f, 19f, 34f)         // сетка
                line(29f, 10f, 29f, 34f)
                line(10f, 22f, 38f, 22f)
                line(24f, 34f, 24f, 40f)         // ручка
                line(20f, 40f, 28f, 40f)
            }
            else -> {
                circle(24f, 24f, 14f)
                circle(24f, 24f, 3f, filled = true)
            }
        }
    }
}
