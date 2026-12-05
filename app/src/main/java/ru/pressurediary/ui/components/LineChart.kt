package ru.pressurediary.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.ceil
import kotlin.math.roundToInt

data class ChartSeries(
    val label: String,
    val color: Color,
    val values: List<Float>,
    val shape: MarkerShape = MarkerShape.CIRCLE
)

enum class MarkerShape { CIRCLE, DIAMOND }

@Composable
fun ChartLegend(
    series: List<ChartSeries>,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        series.forEach { item ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .graphicsLayer {
                            rotationZ = if (item.shape == MarkerShape.DIAMOND) 45f else 0f
                        }
                        .background(
                            color = item.color,
                            shape = if (item.shape == MarkerShape.DIAMOND) {
                                RoundedCornerShape(1.dp)
                            } else {
                                CircleShape
                            }
                        )
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun LineChart(
    labels: List<String>,
    series: List<ChartSeries>,
    modifier: Modifier = Modifier,
    height: Dp = 180.dp,
    band: ClosedFloatingPointRange<Float>? = null,
    contentDescription: String? = null,
    onPointTap: ((Int) -> Unit)? = null
) {
    val allValues = series.flatMap { it.values } +
        (band?.let { listOf(it.start, it.endInclusive) } ?: emptyList())
    if (allValues.isEmpty()) return

    val minValue = allValues.min()
    val maxValue = allValues.max()
    val padding = ((maxValue - minValue) * 0.15f).coerceAtLeast(8f)
    val top = (maxValue + padding).roundToInt().toFloat()
    val bottom = (minValue - padding).coerceAtLeast(0f).roundToInt().toFloat()
    val range = (top - bottom).coerceAtLeast(1f)

    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
    val axisTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    val bandColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.07f)
    val surfaceColor = MaterialTheme.colorScheme.surface

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(44.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = top.roundToInt().toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = axisTextColor
                )
                Text(
                    text = ((top + bottom) / 2f).roundToInt().toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = axisTextColor
                )
                Text(
                    text = bottom.roundToInt().toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = axisTextColor
                )
            }
            Spacer(Modifier.width(8.dp))
            val pointCount = series.maxOfOrNull { it.values.size } ?: 0
            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .semantics {
                        if (contentDescription != null) {
                            this.contentDescription = contentDescription
                        }
                    }
                    .pointerInput(pointCount, onPointTap) {
                        if (onPointTap != null && pointCount > 0) {
                            detectTapGestures { offset ->
                                val index = if (pointCount == 1) {
                                    0
                                } else {
                                    val step = size.width.toFloat() / (pointCount - 1)
                                    (offset.x / step)
                                        .roundToInt()
                                        .coerceIn(0, pointCount - 1)
                                }
                                onPointTap(index)
                            }
                        }
                    }
            ) {
                val width = size.width
                val chartHeight = size.height

                band?.let { rangeBand ->
                    val bandTop = chartHeight -
                        ((rangeBand.endInclusive - bottom) / range) * chartHeight
                    val bandBottom = chartHeight -
                        ((rangeBand.start - bottom) / range) * chartHeight
                    drawRect(
                        color = bandColor,
                        topLeft = Offset(0f, bandTop),
                        size = Size(width, bandBottom - bandTop)
                    )
                }

                for (index in 0..3) {
                    val y = chartHeight * index / 3f
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                series.forEach { line ->
                    fun pointAt(index: Int): Offset {
                        val count = line.values.size
                        val x = if (count <= 1) {
                            width / 2f
                        } else {
                            width * index / (count - 1).toFloat()
                        }
                        val y = chartHeight - ((line.values[index] - bottom) / range) * chartHeight
                        return Offset(x, y)
                    }

                    fun drawMarker(
                        center: Offset,
                        color: Color,
                        shape: MarkerShape,
                        radius: Float
                    ) {
                        if (shape == MarkerShape.DIAMOND) {
                            val diamond = Path().apply {
                                moveTo(center.x, center.y - radius)
                                lineTo(center.x + radius, center.y)
                                lineTo(center.x, center.y + radius)
                                lineTo(center.x - radius, center.y)
                                close()
                            }
                            drawPath(diamond, surfaceColor)
                            drawPath(
                                diamond,
                                color,
                                style = Stroke(width = 1.6.dp.toPx())
                            )
                        } else {
                            drawCircle(color = color, radius = radius, center = center)
                        }
                    }

                    if (line.values.size == 1) {
                        drawMarker(
                            center = pointAt(0),
                            color = line.color,
                            shape = line.shape,
                            radius = 4.dp.toPx()
                        )
                    } else {
                        val dense = line.values.size > 20
                        val markerEvery = if (dense) {
                            ceil(line.values.size / 12f).toInt().coerceAtLeast(1)
                        } else {
                            1
                        }
                        val dash = if (dense && line.shape == MarkerShape.DIAMOND) {
                            PathEffect.dashPathEffect(floatArrayOf(12f, 9f))
                        } else {
                            null
                        }
                        val path = Path()
                        for (index in line.values.indices) {
                            val point = pointAt(index)
                            if (index == 0) path.moveTo(point.x, point.y)
                            else path.lineTo(point.x, point.y)
                        }
                        drawPath(
                            path = path,
                            color = line.color,
                            style = Stroke(
                                width = 2.5.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round,
                                pathEffect = dash
                            )
                        )
                        for (index in line.values.indices) {
                            if (dense && index % markerEvery != 0 &&
                                index != line.values.lastIndex
                            ) {
                                continue
                            }
                            drawMarker(
                                center = pointAt(index),
                                color = line.color,
                                shape = line.shape,
                                radius = if (dense) 2.8.dp.toPx() else 3.2.dp.toPx()
                            )
                        }
                    }
                }
            }
        }

        if (labels.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 52.dp, top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = labels.first(),
                    style = MaterialTheme.typography.labelMedium,
                    color = axisTextColor
                )
                if (labels.size > 2) {
                    Text(
                        text = labels[labels.size / 2],
                        style = MaterialTheme.typography.labelMedium,
                        color = axisTextColor
                    )
                }
                Text(
                    text = labels.last(),
                    style = MaterialTheme.typography.labelMedium,
                    color = axisTextColor
                )
            }
        }
    }
}
