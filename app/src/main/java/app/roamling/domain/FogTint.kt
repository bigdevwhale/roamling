package app.roamling.domain

/** The colours the fog on the map comes in (#55): by day and by night. The grey and the blue are free, the rest are bought once for cones. */
enum class FogTint(val id: String, val ru: String, val en: String, val day: Long, val night: Long, val price: Int = 25) {
    GREY("", "Серый", "Grey", 0xEAD9DDD8, 0xF0222A33, 0),
    BLUE("blue", "Синий", "Blue", 0xE67FA9CC, 0xF01E3C5C, 0),
    LILAC("lilac", "Сиреневый", "Lilac", 0xE6B3A0D4, 0xF0362A52),
    MINT("mint", "Мятный", "Mint", 0xE68FC5A9, 0xF01D4034),
    PEACH("peach", "Закатный", "Sunset", 0xE6EDAE88, 0xF0502F25),
    INK("ink", "Чернильный", "Ink", 0xEB46526A, 0xF0090B10);

    val title get() = tr(ru, en)
    val ref get() = "fog:$id"
    fun owned(things: Set<String>) = price == 0 || ref in things

    companion object { fun of(id: String) = entries.firstOrNull { it.id == id } ?: GREY }
}
