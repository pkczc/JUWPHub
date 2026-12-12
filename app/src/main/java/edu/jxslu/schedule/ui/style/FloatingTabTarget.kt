package edu.jxslu.schedule.ui.style

// 按下时只确定所在标签，避免从标签边缘起拖时轻微移动就切页。
internal fun floatingTabIndex(x: Float, width: Int, count: Int, rtl: Boolean): Int? {
    if (width <= 0 || count <= 0 || !x.isFinite()) return null
    val logicalX = if (rtl) width - x else x
    return (logicalX / (width.toFloat() / count)).toInt().coerceIn(0, count - 1)
}

internal fun dragFloatingTab(position: Float, deltaX: Float, width: Int, count: Int, rtl: Boolean): Float? {
    if (width <= 0 || count <= 0 || !position.isFinite() || !deltaX.isFinite()) return null
    val logicalDelta = if (rtl) -deltaX else deltaX
    return (position + logicalDelta / (width.toFloat() / count)).coerceIn(0f, count - 1f)
}

internal fun floatingTabTarget(index: Int, selectedIndex: Int, count: Int, dragged: Boolean): Int? =
    index.takeIf { selectedIndex in 0 until count && it in 0 until count && (!dragged || it != selectedIndex) }
