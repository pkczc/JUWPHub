package edu.jxslu.schedule.ui.style

// 以标签中心为整数坐标，边缘只允许少量弹性位移，松手取整仍落在首尾项。
internal fun floatingTabPosition(x: Float, width: Int, count: Int, rtl: Boolean): Float? {
    if (width <= 0 || count <= 0 || !x.isFinite()) return null
    val logicalX = if (rtl) width - x else x
    val position = logicalX / (width.toFloat() / count) - 0.5f
    val bounded = position.coerceIn(0f, count - 1f)
    return bounded + (position - bounded).coerceIn(-1f, 1f) * 0.05f
}

internal fun floatingTabTarget(index: Int, selectedIndex: Int, count: Int, dragged: Boolean): Int? =
    index.takeIf { selectedIndex in 0 until count && it in 0 until count && (!dragged || it != selectedIndex) }
