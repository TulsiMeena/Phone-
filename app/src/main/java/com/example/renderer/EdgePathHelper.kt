package com.example.renderer

import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.RectF
import com.example.model.CornerStyle
import com.example.model.EdgeLightingConfig
import com.example.model.EdgePosition
import com.example.model.EdgeSelection

data class EdgePathData(
    val fullPath: Path = Path(),
    val activePath: Path = Path(),
    val fullMeasure: PathMeasure = PathMeasure(),
    val activeMeasure: PathMeasure = PathMeasure(),
    var fullPathLength: Float = 0f,
    var activePathLength: Float = 0f,
    val bounds: RectF = RectF(),
    // Segment paths for per-edge rendering
    val topPath: Path = Path(),
    val rightPath: Path = Path(),
    val bottomPath: Path = Path(),
    val leftPath: Path = Path(),
    val topMeasure: PathMeasure = PathMeasure(),
    val rightMeasure: PathMeasure = PathMeasure(),
    val bottomMeasure: PathMeasure = PathMeasure(),
    val leftMeasure: PathMeasure = PathMeasure(),
    // Corner-only mode paths
    val cornerPaths: List<Path> = listOf(Path(), Path(), Path(), Path()),
    val cornerMeasures: List<PathMeasure> = listOf(PathMeasure(), PathMeasure(), PathMeasure(), PathMeasure()),
    var isCornerOnly: Boolean = false
)

class EdgePathHelper {

    val pathData = EdgePathData()

    fun updateBounds(
        width: Float,
        height: Float,
        density: Float,
        config: EdgeLightingConfig,
        detectedCornerRadiusPx: Float?,
        insetTop: Float = 0f,
        insetBottom: Float = 0f,
        insetLeft: Float = 0f,
        insetRight: Float = 0f
    ) {
        if (width <= 0f || height <= 0f) return

        val baseThicknessPx = config.customThicknessDp * density
        val halfThickness = baseThicknessPx / 2f

        // Edge position calculation: Inside, Center, Outside
        val posOffset = when (config.edgePosition) {
            EdgePosition.INSIDE -> halfThickness
            EdgePosition.CENTER -> 0f
            EdgePosition.OUTSIDE -> -halfThickness * 0.5f
        }

        // Custom Margins
        val marginTopPx = config.margins.topDp * density
        val marginBottomPx = config.margins.bottomDp * density
        val marginLeftPx = config.margins.leftDp * density
        val marginRightPx = config.margins.rightDp * density

        val left = (insetLeft + marginLeftPx + halfThickness + posOffset).coerceAtLeast(0f)
        val top = (insetTop + marginTopPx + halfThickness + posOffset).coerceAtLeast(0f)
        val right = (width - insetRight - marginRightPx - halfThickness - posOffset).coerceAtMost(width)
        val bottom = (height - insetBottom - marginBottomPx - halfThickness - posOffset).coerceAtMost(height)

        if (right <= left || bottom <= top) return

        pathData.bounds.set(left, top, right, bottom)

        // Corner radius calculation based on CornerStyle
        val cornerRadius = when (config.cornerStyle) {
            CornerStyle.SHARP -> 0f
            CornerStyle.ROUNDED -> (config.cornerRadiusDp * density)
            CornerStyle.CUSTOM -> (config.cornerRadiusDp * density)
            CornerStyle.FOLLOW_DEVICE -> {
                if (config.isAutoCornerRadius && detectedCornerRadiusPx != null && detectedCornerRadiusPx > 0f) {
                    detectedCornerRadiusPx
                } else {
                    config.cornerRadiusDp * density
                }
            }
        }

        val maxRadius = kotlin.math.min(pathData.bounds.width(), pathData.bounds.height()) / 2f
        val safeRadius = cornerRadius.coerceIn(0f, maxRadius)

        // Build full rounded rectangle path
        pathData.fullPath.reset()
        pathData.fullPath.addRoundRect(
            pathData.bounds,
            safeRadius,
            safeRadius,
            Path.Direction.CW
        )

        pathData.fullMeasure.setPath(pathData.fullPath, true)
        pathData.fullPathLength = pathData.fullMeasure.length

        pathData.isCornerOnly = config.isCornerOnly

        // Corner-Only Mode path generation
        if (config.isCornerOnly) {
            val r = safeRadius
            val cornerArmLength = (config.cornerLengthPercent * pathData.fullPathLength * 0.25f)
                .coerceIn(24f * density, 120f * density)

            val tlPath = pathData.cornerPaths[0].apply { reset() }
            val trPath = pathData.cornerPaths[1].apply { reset() }
            val brPath = pathData.cornerPaths[2].apply { reset() }
            val blPath = pathData.cornerPaths[3].apply { reset() }

            // Top-Left corner: arm along left going up -> arc -> arm along top going right
            tlPath.moveTo(left, top + r + cornerArmLength)
            tlPath.lineTo(left, top + r)
            if (r > 0f) {
                val rectTL = RectF(left, top, left + 2 * r, top + 2 * r)
                tlPath.arcTo(rectTL, 180f, 90f)
            }
            tlPath.lineTo(left + r + cornerArmLength, top)

            // Top-Right corner: arm along top -> arc -> arm along right
            trPath.moveTo(right - r - cornerArmLength, top)
            trPath.lineTo(right - r, top)
            if (r > 0f) {
                val rectTR = RectF(right - 2 * r, top, right, top + 2 * r)
                trPath.arcTo(rectTR, 270f, 90f)
            }
            trPath.lineTo(right, top + r + cornerArmLength)

            // Bottom-Right corner: arm along right -> arc -> arm along bottom
            brPath.moveTo(right, bottom - r - cornerArmLength)
            brPath.lineTo(right, bottom - r)
            if (r > 0f) {
                val rectBR = RectF(right - 2 * r, bottom - 2 * r, right, bottom)
                brPath.arcTo(rectBR, 0f, 90f)
            }
            brPath.lineTo(right - r - cornerArmLength, bottom)

            // Bottom-Left corner: arm along bottom -> arc -> arm along left
            blPath.moveTo(left + r + cornerArmLength, bottom)
            blPath.lineTo(left + r, bottom)
            if (r > 0f) {
                val rectBL = RectF(left, bottom - 2 * r, left + 2 * r, bottom)
                blPath.arcTo(rectBL, 90f, 90f)
            }
            blPath.lineTo(left, bottom - r - cornerArmLength)

            pathData.cornerMeasures[0].setPath(tlPath, false)
            pathData.cornerMeasures[1].setPath(trPath, false)
            pathData.cornerMeasures[2].setPath(brPath, false)
            pathData.cornerMeasures[3].setPath(blPath, false)

            pathData.activePath.reset()
            pathData.activePath.addPath(tlPath)
            pathData.activePath.addPath(trPath)
            pathData.activePath.addPath(brPath)
            pathData.activePath.addPath(blPath)

            pathData.activeMeasure.setPath(pathData.activePath, false)
            pathData.activePathLength = pathData.activeMeasure.length
            return
        }

        // Build active path respecting EdgeSelection (Top, Right, Bottom, Left)
        val selection = config.edgeSelection
        pathData.activePath.reset()

        val r = safeRadius

        // Separate paths for individual edges (seamless continuous connections)
        pathData.topPath.reset()
        pathData.topPath.moveTo(left + r, top)
        pathData.topPath.lineTo(right - r, top)
        pathData.topMeasure.setPath(pathData.topPath, false)

        pathData.rightPath.reset()
        pathData.rightPath.moveTo(right, top + r)
        pathData.rightPath.lineTo(right, bottom - r)
        pathData.rightMeasure.setPath(pathData.rightPath, false)

        pathData.bottomPath.reset()
        pathData.bottomPath.moveTo(right - r, bottom)
        pathData.bottomPath.lineTo(left + r, bottom)
        pathData.bottomMeasure.setPath(pathData.bottomPath, false)

        pathData.leftPath.reset()
        pathData.leftPath.moveTo(left, bottom - r)
        pathData.leftPath.lineTo(left, top + r)
        pathData.leftMeasure.setPath(pathData.leftPath, false)

        if (selection.isAllEdges) {
            pathData.activePath.set(pathData.fullPath)
            pathData.activeMeasure.setPath(pathData.activePath, true)
            pathData.activePathLength = pathData.fullPathLength
        } else {
            // Add only selected edges with seamless corner transition arcs
            if (selection.top) {
                pathData.activePath.addPath(pathData.topPath)
                if (r > 0f && selection.right) {
                    val arcRectTR = RectF(right - 2 * r, top, right, top + 2 * r)
                    val arcTR = Path().apply { arcTo(arcRectTR, 270f, 90f) }
                    pathData.activePath.addPath(arcTR)
                }
            }
            if (selection.right) {
                pathData.activePath.addPath(pathData.rightPath)
                if (r > 0f && selection.bottom) {
                    val arcRectBR = RectF(right - 2 * r, bottom - 2 * r, right, bottom)
                    val arcBR = Path().apply { arcTo(arcRectBR, 0f, 90f) }
                    pathData.activePath.addPath(arcBR)
                }
            }
            if (selection.bottom) {
                pathData.activePath.addPath(pathData.bottomPath)
                if (r > 0f && selection.left) {
                    val arcRectBL = RectF(left, bottom - 2 * r, left + 2 * r, bottom)
                    val arcBL = Path().apply { arcTo(arcRectBL, 90f, 90f) }
                    pathData.activePath.addPath(arcBL)
                }
            }
            if (selection.left) {
                pathData.activePath.addPath(pathData.leftPath)
                if (r > 0f && selection.top) {
                    val arcRectTL = RectF(left, top, left + 2 * r, top + 2 * r)
                    val arcTL = Path().apply { arcTo(arcRectTL, 180f, 90f) }
                    pathData.activePath.addPath(arcTL)
                }
            }

            pathData.activeMeasure.setPath(pathData.activePath, false)
            pathData.activePathLength = pathData.activeMeasure.length
        }
    }
}
