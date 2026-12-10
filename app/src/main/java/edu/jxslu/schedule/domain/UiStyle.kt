package edu.jxslu.schedule.domain

enum class UiStyle(val id: String) {
    Material3("material3"),
    Miuix("miuix"),
    ;

    companion object {
        internal fun fromId(id: String?): UiStyle =
            entries.firstOrNull { it.id == id } ?: Material3
    }
}
