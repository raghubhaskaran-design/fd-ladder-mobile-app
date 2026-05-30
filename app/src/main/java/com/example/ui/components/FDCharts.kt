package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FDGrowthResult

@Composable
fun RateComparisonChart(
    regularRates: List<Double>,
    seniorBonus: Double,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = Color(0xFFFF8A65) // Gorgeous Coral for Senior Citizien
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Column(modifier = modifier) {
        // Chart Title
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Annual Interest Rates (%)",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            // Legend
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).background(primaryColor, RoundedCornerShape(2.dp)))
                    Spacer(Modifier.width(4.dp))
                    Text("Regular", fontSize = 11.sp, color = labelColor)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).background(secondaryColor, RoundedCornerShape(2.dp)))
                    Spacer(Modifier.width(4.dp))
                    Text("Senior", fontSize = 11.sp, color = labelColor)
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .padding(bottom = 16.dp, top = 8.dp)
        ) {
            val width = size.width
            val height = size.height
            val paddingLeft = 40f
            val paddingBottom = 40f
            val chartWidth = width - paddingLeft
            val chartHeight = height - paddingBottom

            val maxVal = 9.0f // Interest rate max for axis
            val stepX = chartWidth / 5.0f

            // Draw Y-axis grid lines & labels
            val yLines = 3
            for (i in 0..yLines) {
                val gridVal = (maxVal / yLines) * i
                val y = chartHeight - (gridVal / maxVal) * chartHeight
                
                // Grid line
                drawLine(
                    color = gridColor,
                    start = Offset(paddingLeft, y),
                    end = Offset(width, y),
                    strokeWidth = 1f
                )
                
                // Label
                val labelText = String.format("%.1f%%", gridVal)
                drawText(
                    textMeasurer = textMeasurer,
                    text = labelText,
                    topLeft = Offset(2f, y - 14f),
                    style = TextStyle(fontSize = 9.sp, color = labelColor)
                )
            }

            // Draw Bars
            for (i in 0 until 5) {
                val regRate = regularRates.getOrElse(i) { 0.0 }
                val senRate = regRate + seniorBonus

                val centerX = paddingLeft + i * stepX + stepX / 2f
                val barWidth = stepX * 0.28f

                // Draw Regular Bar
                val regHeight = (regRate.toFloat() / maxVal) * chartHeight
                val regX = centerX - barWidth - 4f
                val regY = chartHeight - regHeight
                drawRoundRect(
                    color = primaryColor,
                    topLeft = Offset(regX, regY),
                    size = Size(barWidth, regHeight),
                    cornerRadius = CornerRadius(4f, 4f)
                )

                // Draw Senior Bar
                val senHeight = (senRate.toFloat() / maxVal) * chartHeight
                val senX = centerX + 4f
                val senY = chartHeight - senHeight
                drawRoundRect(
                    color = secondaryColor,
                    topLeft = Offset(senX, senY),
                    size = Size(barWidth, senHeight),
                    cornerRadius = CornerRadius(4f, 4f)
                )

                // Draw X-Axis Label
                val xLabel = "${i + 1} Year"
                val textLayoutResult = textMeasurer.measure(xLabel)
                drawText(
                    textMeasurer = textMeasurer,
                    text = xLabel,
                    topLeft = Offset(centerX - textLayoutResult.size.width / 2f, chartHeight + 6f),
                    style = TextStyle(fontSize = 11.sp, color = labelColor)
                )

                // Label values above the bars
                if (regRate > 0) {
                    drawText(
                        textMeasurer = textMeasurer,
                        text = String.format("%.2f", regRate),
                        topLeft = Offset(regX + barWidth/2f - 18f, regY - 16f),
                        style = TextStyle(fontSize = 8.sp, color = primaryColor)
                    )
                }
                if (seniorBonus > 0) {
                    drawText(
                        textMeasurer = textMeasurer,
                        text = String.format("%.2f", senRate),
                        topLeft = Offset(senX + barWidth/2f - 18f, senY - 16f),
                        style = TextStyle(fontSize = 8.sp, color = secondaryColor)
                    )
                }
            }
        }
    }
}

@Composable
fun GrowthLineChart(
    projections: List<FDGrowthResult>,
    initialAmount: Double,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val primaryColor = MaterialTheme.colorScheme.primary
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val surfaceColor = MaterialTheme.colorScheme.surface
    val graphGradient = Brush.verticalGradient(
        colors = listOf(primaryColor.copy(alpha = 0.35f), Color.Transparent)
    )

    Column(modifier = modifier) {
        Text(
            text = "Compound Balance Growth (₹)",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Spacer(Modifier.height(12.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .padding(bottom = 16.dp, top = 8.dp)
        ) {
            val width = size.width
            val height = size.height
            val paddingLeft = 55f
            val paddingBottom = 40f
            val chartWidth = width - paddingLeft
            val chartHeight = height - paddingBottom

            val dataPoints = mutableListOf<Double>().apply {
                add(initialAmount)
                addAll(projections.map { it.closingBalance })
            }

            val minVal = initialAmount * 0.95
            val maxVal = (dataPoints.maxOrNull() ?: initialAmount) * 1.05
            val valDiff = maxVal - minVal

            val stepX = chartWidth / 5.0f

            // Draw Y-axis grid
            val yLines = 3
            for (i in 0..yLines) {
                val gridVal = minVal + (valDiff / yLines) * i
                val y = chartHeight - ((gridVal - minVal) / valDiff).toFloat() * chartHeight

                drawLine(
                    color = gridColor,
                    start = Offset(paddingLeft, y),
                    end = Offset(width, y),
                    strokeWidth = 1f
                )

                val labelText = if (gridVal >= 10_00_000) {
                    String.format("%.2f L", gridVal / 1_00_000.0)
                } else if (gridVal >= 1_000) {
                    String.format("%.0f K", gridVal / 1_000.0)
                } else {
                    String.format("%.0f", gridVal)
                }

                drawText(
                    textMeasurer = textMeasurer,
                    text = labelText,
                    topLeft = Offset(2f, y - 14f),
                    style = TextStyle(fontSize = 9.sp, color = labelColor)
                )
            }

            // Build line & fill path
            if (dataPoints.size >= 2) {
                val path = Path()
                val fillPath = Path()

                val yFirst = chartHeight - ((dataPoints[0] - minVal) / valDiff).toFloat() * chartHeight
                path.moveTo(paddingLeft, yFirst)
                fillPath.moveTo(paddingLeft, chartHeight)
                fillPath.lineTo(paddingLeft, yFirst)

                for (i in 1 until dataPoints.size) {
                    val x = paddingLeft + i * stepX
                    val y = chartHeight - ((dataPoints[i] - minVal) / valDiff).toFloat() * chartHeight
                    path.lineTo(x, y)
                    fillPath.lineTo(x, y)
                }

                fillPath.lineTo(paddingLeft + (dataPoints.size - 1) * stepX, chartHeight)
                fillPath.close()

                // Draw shaded region
                drawPath(
                    path = fillPath,
                    brush = graphGradient
                )

                // Draw line
                drawPath(
                    path = path,
                    color = primaryColor,
                    style = Stroke(width = 5f, cap = StrokeCap.Round)
                )

                // Draw points & values
                for (i in 0 until dataPoints.size) {
                    val x = paddingLeft + i * stepX
                    val y = chartHeight - ((dataPoints[i] - minVal) / valDiff).toFloat() * chartHeight

                    // Draw outer/inner circles
                    drawCircle(color = surfaceColor, radius = 6f, center = Offset(x, y))
                    drawCircle(color = primaryColor, radius = 4f, center = Offset(x, y))

                    // Draw X-Axis Label
                    val label = if (i == 0) "Start" else "Yr $i"
                    val measureRes = textMeasurer.measure(label)
                    drawText(
                        textMeasurer = textMeasurer,
                        text = label,
                        topLeft = Offset(x - measureRes.size.width / 2f, chartHeight + 6f),
                        style = TextStyle(fontSize = 11.sp, color = labelColor)
                    )
                }
            }
        }
    }
}

@Composable
fun LadderFlowVisualizer(
    maturingAmount: Double,
    reinvestedAmount: Double,
    totalPortfolioValue: Double,
    year: Int,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val flowColor = MaterialTheme.colorScheme.primary
    val maturityColor = Color(0xFF4CAF50) // Bright financial green
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val borderBrush = Brush.linearGradient(
        colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
    )

    Column(modifier = modifier) {
        Text(
            text = "FD Ladder Cycle (Year $year Representation)",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Spacer(Modifier.height(16.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
        ) {
            val w = size.width
            val h = size.height

            // We split the canvas into 3 bubbles:
            // 1. Maturing tranche (cash available)
            // 2. Reinvestment bridge (the flow action!)
            // 3. Complete laddered portfolio 
            val cy = h / 2f

            // Left Bubble: Maturity Event
            val leftCx = w * 0.20f
            drawCircle(
                color = maturityColor.copy(alpha = 0.12f),
                radius = 45f,
                center = Offset(leftCx, cy)
            )
            drawCircle(
                color = maturityColor,
                radius = 45f,
                center = Offset(leftCx, cy),
                style = Stroke(width = 3f)
            )

            // Right Bubble: Portfolio Core
            val rightCx = w * 0.80f
            drawCircle(
                color = flowColor.copy(alpha = 0.12f),
                radius = 45f,
                center = Offset(rightCx, cy)
            )
            drawCircle(
                color = flowColor,
                radius = 45f,
                center = Offset(rightCx, cy),
                style = Stroke(width = 3f)
            )

            // Connecting Arrow
            val arrowStartX = leftCx + 55f
            val arrowEndX = rightCx - 55f
            drawLine(
                brush = borderBrush,
                start = Offset(arrowStartX, cy),
                end = Offset(arrowEndX, cy),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )
            // Arrowhead
            drawLine(
                color = secondaryColor,
                start = Offset(arrowEndX - 15f, cy - 10f),
                end = Offset(arrowEndX, cy),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = secondaryColor,
                start = Offset(arrowEndX - 15f, cy + 10f),
                end = Offset(arrowEndX, cy),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )

            // Labels under left circle
            val matureText = "Maturing"
            val matureVal = if (maturingAmount > 0) String.format("₹%,.0f", maturingAmount) else "Staging..."
            val mL1 = textMeasurer.measure(matureText)
            val mL2 = textMeasurer.measure(matureVal)
            drawText(
                textMeasurer = textMeasurer,
                text = matureText,
                topLeft = Offset(leftCx - mL1.size.width/2f, cy - 18f),
                style = TextStyle(fontSize = 11.sp, color = labelColor)
            )
            drawText(
                textMeasurer = textMeasurer,
                text = matureVal,
                topLeft = Offset(leftCx - mL2.size.width/2f, cy + 2f),
                style = TextStyle(fontSize = 11.sp, color = maturityColor)
            )

            // Labels under right circle
            val portfolioText = "Portfolio"
            val portfolioVal = String.format("₹%,.0f", totalPortfolioValue)
            val pL1 = textMeasurer.measure(portfolioText)
            val pL2 = textMeasurer.measure(portfolioVal)
            drawText(
                textMeasurer = textMeasurer,
                text = portfolioText,
                topLeft = Offset(rightCx - pL1.size.width/2f, cy - 18f),
                style = TextStyle(fontSize = 11.sp, color = labelColor)
            )
            drawText(
                textMeasurer = textMeasurer,
                text = portfolioVal,
                topLeft = Offset(rightCx - pL2.size.width/2f, cy + 2f),
                style = TextStyle(fontSize = 11.sp, color = flowColor)
            )

            // Dynamic Action labels atop connecting bar
            val actionText = "Reinvested 5Y"
            val actL = textMeasurer.measure(actionText)
            drawText(
                textMeasurer = textMeasurer,
                text = actionText,
                topLeft = Offset(w / 2f - actL.size.width / 2f, cy - 25f),
                style = TextStyle(fontSize = 10.sp, color = secondaryColor)
            )
        }
    }
}
