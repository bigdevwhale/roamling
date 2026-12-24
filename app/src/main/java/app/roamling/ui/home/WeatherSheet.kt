package app.roamling.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.roamling.domain.Catalog
import app.roamling.domain.Heavens
import app.roamling.domain.Now
import app.roamling.domain.SPECIES
import app.roamling.domain.Shop
import app.roamling.domain.Sky
import app.roamling.domain.Taste
import app.roamling.domain.Weather
import app.roamling.domain.Wild
import app.roamling.domain.tr
import app.roamling.explore.Live
import app.roamling.ui.Data
import app.roamling.ui.Nav
import app.roamling.ui.Screen
import app.roamling.ui.art.Ico
import app.roamling.ui.art.Pic
import app.roamling.ui.components.Btn
import app.roamling.ui.components.Section
import app.roamling.ui.components.Sheet
import app.roamling.ui.components.card
import app.roamling.ui.theme.C
import app.roamling.ui.theme.T
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

/** The conditions the weather sheet explains: what the hour, the sky and the season bring (#42). */
private val SKY_WILDS = listOf(Wild.DAWN, Wild.GOLDEN, Wild.DUSK, Wild.MIDNIGHT, Wild.CLEAR_NIGHT, Wild.FULLMOON, Wild.RAIN, Wild.DRIZZLE, Wild.FOG, Wild.BLIZZARD, Wild.FROST,
    Wild.WIND, Wild.HEAT, Wild.AFTER_STORM, Wild.HAIL, Wild.RAINBOW, Wild.SPRING, Wild.POPLAR, Wild.AUTUMN, Wild.THAW,
    Wild.MORNING, Wild.NOON, Wild.COLD_DUSK, Wild.NIGHT_WATER, Wild.CLEAR_DAY, Wild.ANY_RAIN, Wild.SNOW, Wild.DEEP_FROST, Wild.EQUINOX, Wild.SUMMER_SOLSTICE, Wild.WINTER_SOLSTICE,
    Wild.FIVE_KM, Wild.TEN_THOUSAND)

/** When a condition holds, in words: what to wait for. */
fun wildRule(w: Wild): String = when (w) {
    Wild.DAWN -> tr("за полчаса до восхода и три четверти часа после", "half an hour before sunrise to 45 min after")
    Wild.GOLDEN -> tr("последний час перед закатом", "the last hour before sunset")
    Wild.DUSK -> tr("первые 70 минут после заката, если не холоднее +12°", "70 min after sunset, at +12° or warmer")
    Wild.FULLMOON -> tr("полнолуние, ночь – и вы в парке или в лесу", "full moon, night – and you're in a park or a wood")
    Wild.MIDNIGHT -> tr("с полуночи до четырёх утра", "from midnight to 4 am")
    Wild.CLEAR_NIGHT -> tr("ночь и облаков меньше четверти неба", "night, and clouds cover less than a quarter of the sky")
    Wild.RAIN -> tr("ливень – и вы у воды", "rain – and you're by water")
    Wild.DRIZZLE -> tr("моросит", "drizzle")
    Wild.FOG -> tr("туман", "fog")
    Wild.BLIZZARD -> tr("снег с ветром от 9 м/с", "snow with wind from 9 m/s")
    Wild.FROST -> tr("мороз −5° и холоднее", "−5° and colder")
    Wild.WIND -> tr("ветер от 10 м/с", "wind from 10 m/s")
    Wild.HEAT -> tr("жара от +28°", "+28° and hotter")
    Wild.AFTER_STORM -> tr("полтора часа после грозы", "an hour and a half after a thunderstorm")
    Wild.HAIL -> tr("гроза с градом", "a thunderstorm with hail")
    Wild.RAINBOW -> tr("радуга после дождя, когда выглянет солнце", "a rainbow after rain, when the sun comes out")
    Wild.SPRING -> tr("весна и не холоднее +10°", "spring, at +10° or warmer")
    Wild.POPLAR -> tr("весь июнь", "all of June")
    Wild.AUTUMN -> tr("сентябрь и октябрь", "September and October")
    Wild.THAW -> tr("зима, а на улице от +1° до +6°", "winter, and it's +1° to +6° outside")
    Wild.HALF_DISTRICT -> tr("пройдена половина домашнего района", "half the home district walked")
    Wild.WORLD -> tr("100 км пешком", "100 km on foot")
    Wild.SNOW -> tr("идёт снег, можно и с метелью", "it's snowing, a blizzard counts too")
    Wild.DEEP_FROST -> tr("−20° и холоднее", "−20° and colder")
    Wild.ANY_RAIN -> tr("идёт дождь, вода рядом не нужна", "it's raining, no water needed nearby")
    Wild.CLEAR_DAY -> tr("солнце высоко, на небе почти ни облачка", "the sun is up and there's hardly a cloud")
    Wild.MORNING -> tr("с семи до десяти утра", "from 7 to 10 am")
    Wild.NOON -> tr("с полудня до двух", "from noon to 2 pm")
    Wild.COLD_DUSK -> tr("первые 70 минут после заката, если холоднее +5°", "70 min after sunset, colder than +5°")
    Wild.NIGHT_WATER -> tr("солнце зашло – и вы у воды", "the sun is down – and you're by water")
    Wild.EQUINOX -> tr("19–22 марта и 21–24 сентября", "19–22 March and 21–24 September")
    Wild.SUMMER_SOLSTICE -> tr("19–22 июня (в южном полушарии – в декабре)", "19–22 June (December in the south)")
    Wild.WINTER_SOLSTICE -> tr("20–23 декабря (в южном полушарии – в июне)", "20–23 December (June in the south)")
    Wild.FIVE_KM -> tr("прошли 5 км за одну прогулку", "5 km into a walk")
    Wild.TEN_THOUSAND -> tr("10 000 шагов за одну прогулку", "10,000 steps into a walk")
    Wild.HOME_KEEPER -> tr("${app.roamling.domain.Ground.KEEPER} клочков домашнего района, на каждом гуляли ${app.roamling.domain.Ground.KEEPER_DAYS} разных дней", "${app.roamling.domain.Ground.KEEPER} patches of the home district, each walked on ${app.roamling.domain.Ground.KEEPER_DAYS} different days")
    Wild.FOUR_SEASONS -> tr("прогулки зимой, весной, летом и осенью", "walks in winter, spring, summer and autumn")
    else -> if (w.days > 0) tr("клочок, где вы гуляли ${w.days} ${if (w.days == 3) "разных дня" else "разных дней"}", "a patch you walked on ${w.days} different days") else ""
}

private fun wind(w: Double): String = when {
    w < 2 -> tr("почти штиль", "almost still")
    w < 5 -> tr("лёгкий ветер", "a light breeze")
    w < 10 -> tr("ветрено", "windy")
    else -> tr("сильный ветер", "a strong wind")
}

private fun sentence(w: Weather): String {
    val t = w.temp.roundToInt()
    val feel = when {
        t <= -15 -> tr("очень холодно", "bitterly cold")
        t <= -5 -> tr("морозно", "frosty")
        t <= 3 -> tr("холодно", "cold")
        t <= 12 -> tr("прохладно", "cool")
        t <= 22 -> tr("тепло", "warm")
        t < 28 -> tr("жарковато", "rather hot")
        else -> tr("жарко", "hot")
    }
    val rest = when (w.sky) {
        Sky.RAIN -> tr("идёт дождь", "it's raining")
        Sky.DRIZZLE -> tr("моросит", "it's drizzling")
        Sky.STORM -> tr("гроза", "a thunderstorm")
        Sky.SNOW -> tr("идёт снег", "it's snowing")
        Sky.BLIZZARD -> tr("метёт", "a blizzard")
        Sky.FOG -> tr("туман", "foggy")
        Sky.CLEAR -> tr("ясно", "clear")
        else -> if (w.clouds >= 70) tr("пасмурно", "overcast") else tr("переменная облачность", "partly cloudy")
    }
    return "${feel.replaceFirstChar { it.uppercase() }}, $rest, ${wind(w.wind)}."
}

/**
 * The weather in words (#43, #42): the sky and the temperature, the wind, the hours ahead; what to put on the backpack's
 * three; and which wild ones the hour, the sky and the season may bring now – and when the others come.
 */
@Composable
fun WeatherSheet(d: Data, nav: Nav, live: Live) {
    val w = live.weather ?: app.roamling.domain.WeatherApi.last()
    val now = System.currentTimeMillis()
    val lat = live.fix?.lat ?: d.s.lastLat
    val (rise, set) = if (w != null && w.sunrise > 0) w.sunrise to w.sunset else Heavens.sun(now, lat, live.fix?.lon ?: d.s.lastLon)
    val hm = DateTimeFormatter.ofPattern("H:mm")
    fun at(ms: Long) = Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).format(hm)
    Sheet({ nav.sheet = null }) {
        Text(tr("Погода сейчас", "The weather now"), style = T.h2)
        if (w == null) {
            Text(tr("Погода ещё не пришла: нужен интернет и геолокация.", "No weather yet: it needs the internet and your location."), style = T.body, modifier = Modifier.padding(top = 8.dp))
        } else {
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Pic("stamp_${w.sky.stamp}", 72.dp)
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text("${w.sky.title}, ${w.temp.roundToInt()}°", style = T.h3)
                    Text(sentence(w), style = T.small)
                }
            }
            Text(tr("Ветер ${w.wind.roundToInt()} м/с · облака ${w.clouds}% · восход ${at(rise)}, закат ${at(set)}",
                "Wind ${w.wind.roundToInt()} m/s · clouds ${w.clouds}% · sunrise ${at(rise)}, sunset ${at(set)}"), style = T.small, modifier = Modifier.padding(top = 8.dp))
            // where the numbers come from and how old they are (#54)
            Text(tr("Open-Meteo, ${at(w.at)} – прогноз для вашего места, на улице может чуть отличаться.", "Open-Meteo, ${at(w.at)} – a forecast for where you are; it may differ a little outside."),
                style = T.tiny, modifier = Modifier.padding(top = 4.dp))
            // the hours ahead, as small stamps
            val ahead = w.nextCodes.zip(w.nextTemps).drop(1).take(6)
            if (ahead.isNotEmpty()) Row(Modifier.fillMaxWidth().padding(top = 10.dp).card(color = C.track).padding(vertical = 8.dp)) {
                ahead.forEachIndexed { i, (code, t) ->
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(at(now + (i + 1) * 3_600_000L).substringBefore(':') + ":00", style = T.tiny)
                        Pic("stamp_${Weather.skyOf(code, t, w.wind).stamp}", 30.dp)
                        Text("${t.roundToInt()}°", style = T.smallB)
                    }
                }
            }

            // what to put on (#43): the gear that helps in this sky
            Section(tr("Что надеть", "What to put on"))
            val fits = Shop.gear.filter { w.sky in it.sky }
            if (fits.isEmpty()) Text(tr("Под такую погоду особой одежды нет – подойдёт любая. Рюкзачок, компас и венок помогают в любую погоду.",
                "No gear is made for this weather – anything goes. The backpack, the compass and the flower crown help in any weather."), style = T.small)
            fits.forEach { g ->
                val owned = g.id in d.s.owned
                val wearer = d.pets.firstOrNull { it.gear == g.id }
                Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Pic("gear_${g.id}", 40.dp, grey = !owned)
                    Column(Modifier.weight(1f).padding(start = 10.dp)) {
                        Text(g.name, style = T.bodyB)
                        Text(g.help + " · " + when {
                            wearer != null -> tr("носит ${wearer.name}", "${wearer.name} wears it")
                            owned -> tr("лежит в логове – наденьте кому-нибудь", "in the den – put it on someone")
                            else -> tr("в лавке за ${g.price}", "in the shop for ${g.price}")
                        }, style = T.tiny)
                    }
                }
            }
            if (fits.any { it.id !in d.s.owned }) Btn(tr("В лавку", "To the shop"), Modifier.fillMaxWidth().padding(top = 10.dp), small = true) { nav.sheet = null; nav.push(Screen.Shop) }
        }

        // who may come (#42): what holds now, and when the rest come
        val n = Now(now, w, rise, set, live.taste, lat, d.s.rainbowUntil > now, d.s.stormAt, 0.0, d.km, live.walk?.meters ?: 0.0, live.walk?.steps ?: 0)
        val (yes, no) = SKY_WILDS.partition { n.holds(it) }
        fun who(x: Wild) = SPECIES.filter { it.wild == x }.joinToString(", ") { if (it.id in d.met) it.name else tr("кто-то незнакомый", "someone new") }
        Section(tr("Кто может прийти сейчас", "Who may come now"))
        if (yes.isEmpty()) Text(tr("Сейчас ни час, ни небо, ни время года никого из диких не зовут. Яйца находятся как всегда.",
            "Right now neither the hour, the sky nor the season calls any of the wild ones. Eggs turn up as always."), style = T.small)
        yes.forEach { x ->
            Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Ico("moon", 22.dp)
                Column(Modifier.weight(1f).padding(start = 8.dp)) {
                    Text(x.title, style = T.bodyB.copy(color = C.ok))
                    Text(who(x), style = T.tiny)
                }
            }
        }
        // the ones that need the place too: said, so it's clear why nobody came
        if (Wild.RAIN !in yes && w?.sky == Sky.RAIN) Text(tr("Дождь идёт – подойдите к воде, и может прийти тот, кто любит дождь у воды.", "It's raining – go to the water and the one who loves rain by water may come."), style = T.small.copy(color = C.acc), modifier = Modifier.padding(top = 6.dp))
        if (Wild.FULLMOON !in yes && Heavens.fullMoon(now) && !n.sunUp && live.taste != Taste.GREEN) Text(tr("Полнолуние – в парке ночью кто-то ждёт.", "Full moon – someone waits in the park tonight."), style = T.small.copy(color = C.acc), modifier = Modifier.padding(top = 6.dp))
        Section(tr("Когда приходят остальные", "When the others come"))
        no.forEach { x ->
            Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(x.title, style = T.smallB, modifier = Modifier.weight(.42f))
                Text(wildRule(x), style = T.tiny, modifier = Modifier.weight(.58f))
            }
        }
        Text(tr("Каждого дикого можно встретить раз в день; тучка с ним ждёт 25 минут.", "Each wild one can be met once a day; its cloud waits 25 minutes."),
            style = T.tiny, modifier = Modifier.fillMaxWidth().padding(top = 10.dp), textAlign = TextAlign.Center)
        Btn(tr("Понятно", "OK"), Modifier.fillMaxWidth().padding(top = 12.dp)) { nav.sheet = null }
    }
}
