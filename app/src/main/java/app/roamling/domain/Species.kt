package app.roamling.domain

/** What a stretch of a walk tastes of. The first four come from the map, the last two from the hour and the sky. */
enum class Taste(val ru: String, val en: String, val color: Long, val icon: String) {
    GREEN("Зелень", "Green", 0x6E9F55, "leaf"),
    WATER("Вода", "Water", 0x4F8FC0, "drop"),
    STONE("Камень", "Stone", 0x8C8579, "stone"),
    HEIGHT("Высота", "Height", 0xA0784C, "peak"),
    DUSK("Сумрак", "Dusk", 0x6A5FA8, "moon"),
    SKY("Небо", "Sky", 0x5FA8B5, "cloud");

    val title get() = tr(ru, en)
}

enum class Group(val ru: String, val en: String) {
    STARTER("Стартовые", "Starters"),
    GREEN("Парк и лес", "Park and wood"),
    WATER("Вода", "Water"),
    STONE("Город", "Town"),
    HEIGHT("Высота", "Heights"),
    TIME("Время суток", "Time of day"),
    WEATHER("Погода", "Weather"),
    SEASON("Сезоны", "Seasons"),
    HOME("Своя округа", "Home ground"),
    LEGEND("Легендарные", "Legendary");

    val title get() = tr(ru, en)
    /** Wild ones come by their conditions, the rest hatch from eggs. */
    val wild get() = this == TIME || this == WEATHER || this == SEASON || this == HOME || this == LEGEND
}

/** The condition a wild species comes in. */
enum class Wild(val ru: String, val en: String, val days: Int = 0) {
    DAWN("Рассвет", "Sunrise"),
    GOLDEN("Золотой час", "Golden hour"),
    DUSK("Тёплые сумерки", "Warm dusk"),
    FULLMOON("Полнолуние, ночь, парк", "Full moon, night, park"),
    MIDNIGHT("После полуночи", "After midnight"),
    CLEAR_NIGHT("Ясная ночь", "Clear night"),
    RAIN("Дождь у воды", "Rain by water"),
    DRIZZLE("Морось", "Drizzle"),
    FOG("Туман", "Fog"),
    BLIZZARD("Метель", "Blizzard"),
    FROST("Мороз ниже −5", "Frost below −5"),
    WIND("Сильный ветер", "Strong wind"),
    HEAT("Жара за +28", "Heat above +28"),
    AFTER_STORM("Час после грозы", "The hour after a storm"),
    HAIL("Град", "Hail"),
    RAINBOW("Радуга", "Rainbow"),
    SPRING("Тёплая весна", "Warm spring"),
    POPLAR("Тополиный пух", "Poplar fluff"),
    AUTUMN("Листопад", "Leaf fall"),
    THAW("Оттепель", "Thaw"),
    HALF_DISTRICT("Половина района", "Half the district"),
    WORLD("40 075 км", "40,075 km"),
    // 1.8.0 (#45, #44, #33)
    SNOW("Снегопад", "Snowfall"),
    DEEP_FROST("Стужа под −20", "Bitter cold, −20"),
    ANY_RAIN("Дождь", "Rain"),
    CLEAR_DAY("Ясный день", "Clear day"),
    MORNING("Утро", "Morning"),
    NOON("Полдень", "Noon"),
    COLD_DUSK("Холодные сумерки", "Cold dusk"),
    NIGHT_WATER("Ночь у воды", "Night by water"),
    EQUINOX("Равноденствие", "Equinox"),
    SUMMER_SOLSTICE("Летнее солнцестояние", "Summer solstice"),
    WINTER_SOLSTICE("Зимнее солнцестояние", "Winter solstice"),
    FIVE_KM("Прогулка от 5 км", "A walk of 5 km"),
    TEN_THOUSAND("10 000 шагов за прогулку", "10,000 steps in a walk"),
    /** The home ground: a patch walked on that many different days. */
    DAYS_3("Место, где гуляли 3 дня", "A place walked on 3 days", 3),
    DAYS_5("Место, где гуляли 5 дней", "A place walked on 5 days", 5),
    DAYS_7("Место, где гуляли 7 дней", "A place walked on 7 days", 7),
    DAYS_10("Место, где гуляли 10 дней", "A place walked on 10 days", 10),
    DAYS_14("Место, где гуляли 14 дней", "A place walked on 14 days", 14),
    DAYS_20("Место, где гуляли 20 дней", "A place walked on 20 days", 20),
    DAYS_25("Место, где гуляли 25 дней", "A place walked on 25 days", 25),
    DAYS_30("Место, где гуляли 30 дней", "A place walked on 30 days", 30),
    DAYS_40("Место, где гуляли 40 дней", "A place walked on 40 days", 40),
    DAYS_50("Место, где гуляли 50 дней", "A place walked on 50 days", 50),
    DAYS_75("Место, где гуляли 75 дней", "A place walked on 75 days", 75),
    DAYS_100("Место, где гуляли 100 дней", "A place walked on 100 days", 100),
    HOME_KEEPER("Хозяин своей округи", "Keeper of the home ground"),
    FOUR_SEASONS("Четыре времени года", "All four seasons");

    val title get() = tr(ru, en)
}

class Form(val taste: Taste, val ru: String, val en: String) { val name get() = tr(ru, en) }

class Species(
    val id: String, val ru: String, val en: String, val group: Group,
    /** 0 slow, 1 stroll, 2 brisk. */
    val pace: Int,
    val forms: List<Form>,
    val wild: Wild?,
    val aboutRu: String, val aboutEn: String,
) {
    val name get() = tr(ru, en)
    val about get() = tr(aboutRu, aboutEn)
    /** Sheet cell of the grown form [i]. */
    fun formFrame(i: Int) = 2 + i.coerceIn(0, forms.size - 1)
}

object Catalog {
    val byId = SPECIES.associateBy { it.id }
    operator fun get(id: String): Species = byId[id] ?: SPECIES.first()
    fun of(g: Group) = SPECIES.filter { it.group == g }
    val starters get() = of(Group.STARTER)
    /** The first seventy: the districts' dwellers are drawn from them, so the ones already met keep counting. */
    private val first = SPECIES.take(70).map { it.id }.toSet()
    fun old(sp: Species) = sp.id in first
}

fun paceName(p: Int) = when (p) { 0 -> tr("неспешный", "slow"); 1 -> tr("прогулочный", "strolling"); else -> tr("бодрый", "brisk") }
