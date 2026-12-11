package edu.jxslu.schedule.domain

data class MiuixAppearance(
    val monet: Boolean = false,
    val pageScalePercent: Int = 100,
    val blur: Boolean = false,
    val glass: Boolean = false,
    val keyColor: MiuixKeyColor = MiuixKeyColor.Wallpaper,
    val colorStyle: MiuixColorStyle = MiuixColorStyle.TonalSpot,
    val pureBlack: Boolean = false,
) {
    val pageScale: Float get() = pageScalePercent.coerceIn(PageScaleRange) / 100f

    companion object {
        val PageScaleRange = 80..110
    }
}

enum class MiuixKeyColor(val label: String, val argb: Long?) {
    Wallpaper("跟随壁纸", null),
    Red("红色", 0xFFF44336),
    Pink("粉色", 0xFFE91E63),
    Purple("紫色", 0xFF9C27B0),
    DeepPurple("深紫", 0xFF673AB7),
    Indigo("靛蓝", 0xFF3F51B5),
    Blue("蓝色", 0xFF2196F3),
    Cyan("青色", 0xFF00BCD4),
    Teal("蓝绿", 0xFF009688),
    Green("绿色", 0xFF4FAF50),
    Yellow("黄色", 0xFFFFEB3B),
    Amber("琥珀", 0xFFFFC107),
    Orange("橙色", 0xFFFF9800),
    Brown("棕色", 0xFF795548),
    BlueGrey("蓝灰", 0xFF607D8F),
    Sakura("樱花", 0xFFFF9CA8),
    ;

    companion object {
        fun fromId(id: String?): MiuixKeyColor = entries.firstOrNull { it.name == id } ?: Wallpaper
    }
}

enum class MiuixColorStyle {
    TonalSpot, Neutral, Vibrant, Expressive, Rainbow, FruitSalad, Monochrome, Fidelity, Content;

    companion object {
        fun fromId(id: String?): MiuixColorStyle = entries.firstOrNull { it.name == id } ?: TonalSpot
    }
}
