package app.roamling.ui.journal

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.roamling.container
import app.roamling.data.Walk
import app.roamling.data.Waypoint
import app.roamling.data.parseMap
import app.roamling.domain.Deeds
import app.roamling.domain.Finds
import app.roamling.domain.Sky
import app.roamling.domain.Taste
import app.roamling.domain.dayOf
import app.roamling.domain.dayShort
import app.roamling.domain.dur
import app.roamling.domain.fmt
import app.roamling.domain.fmt1
import app.roamling.domain.fmtDayYear
import app.roamling.domain.hourOf
import app.roamling.domain.relDay
import app.roamling.domain.tr
import app.roamling.geo.Grid
import app.roamling.ui.Data
import app.roamling.ui.Nav
import app.roamling.ui.Screen
import app.roamling.ui.art.Ico
import app.roamling.ui.art.Pic
import app.roamling.ui.components.Bars
import app.roamling.ui.components.Btn
import app.roamling.ui.components.Empty
import app.roamling.ui.components.Meter
import app.roamling.ui.components.Page
import app.roamling.ui.components.PixTiles
import app.roamling.ui.components.Section
import app.roamling.ui.components.Segments
import app.roamling.ui.components.card
import app.roamling.ui.theme.C
import app.roamling.ui.theme.T
import kotlin.math.max
import kotlin.math.roundToInt

private fun skyOf(w: Walk) = runCatching { Sky.valueOf(w.sky) }.getOrNull()

@Composable
fun JournalScreen(d: Data, nav: Nav) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 16.dp)) {
        app.roamling.ui.art.Banner("banner_journal", tr("Дневник", "Journal"),
            tr("${fmt1(d.km)} км · прогулок ${d.walks.size} · марок ${d.stamps.size}/12", "${fmt1(d.km)} km · ${d.walks.size} walks · ${d.stamps.size}/12 stamps"), Modifier.padding(top = 8.dp)) {
            Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(40.dp).clip(androidx.compose.foundation.shape.CircleShape).background(Color(0xCCFBF5E4)).clickable { nav.sheet = "cards" }, contentAlignment = Alignment.Center) {
                    app.roamling.ui.components.Icon(app.roamling.ui.components.Icons.SHARE, Color(0xFF2E2618), 22.dp) }
                Box(Modifier.size(40.dp).clip(androidx.compose.foundation.shape.CircleShape).background(Color(0xCCFBF5E4)).clickable { nav.push(Screen.Settings) }, contentAlignment = Alignment.Center) {
                    app.roamling.ui.components.Icon(app.roamling.ui.components.Icons.GEAR, Color(0xFF2E2618), 24.dp) }
            }
        }
        Segments(listOf(tr("Летопись", "Chronicle"), tr("Прогулки", "Walks"), tr("Марки", "Stamps"), tr("Подвиги", "Deeds"), tr("Итоги", "Totals")), tab, Modifier.padding(top = 6.dp)) { tab = it }
        val c = androidx.compose.ui.platform.LocalContext.current.let { (it.applicationContext as app.roamling.RoamlingApp).container }
        val live by c.walker.live.collectAsState()
        val here = live.fix?.takeIf { it.time > 0 }?.let { app.roamling.domain.Story.sectorOf(it.lat, it.lon) }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            when (tab) {
                0 -> Chronicle(d, here)
                1 -> Walks(d, nav)
                2 -> Stamps(d)
                3 -> DeedsList(d)
                else -> Totals(d)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun Walks(d: Data, nav: Nav) {
    if (d.walks.isEmpty()) { Empty(tr("Прогулок ещё не было. Нажмите «Гулять» внизу.", "No walks yet. Press «Walk» below.")); return }
    var last = -1L
    d.walks.forEach { w ->
        val day = dayOf(w.start)
        if (day != last) { Section(relDay(day)); last = day }
        Row(Modifier.fillMaxWidth().padding(bottom = 8.dp).card().clickable { nav.push(Screen.WalkInfo(w.id)) }.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Pic("stamp_${(skyOf(w) ?: Sky.CLOUDS).stamp}", 46.dp)
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                if (w.name.isNotBlank()) Text(w.name, style = T.bodyB, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${fmt1(w.meters / 1000)} ${tr("км", "km")} · ${dur(((w.end - w.start) / 1000).toInt())}", style = if (w.name.isNotBlank()) T.small else T.bodyB)
                Text(tr("новых клочков: ${w.patches}", "new patches: ${w.patches}") + (if (w.finds > 0) tr(" · находок: ${w.finds}", " · finds: ${w.finds}") else "") +
                    (skyOf(w)?.let { " · " + it.title.lowercase() } ?: ""), style = T.small, maxLines = 1, overflow = TextOverflow.Ellipsis)
                TasteStripe(parseMap(w.tastes), Modifier.padding(top = 5.dp))
            }
        }
    }
}

@Composable
fun TasteStripe(m: Map<String, Double>, modifier: Modifier = Modifier) {
    val total = m.filterKeys { k -> Taste.entries.any { it.name == k } }.values.sum()
    if (total <= 0) return
    Row(modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50))) {
        Taste.entries.forEach { t -> val v = m[t.name] ?: 0.0; if (v > 0) Box(Modifier.weight((v / total).toFloat()).fillMaxSize().background(Color(0xFF000000 or t.color))) }
    }
}

/** The stamp album: every weather walked in, the ones not yet met as empty places. */
@Composable
private fun Stamps(d: Data) {
    Text(tr("Каждая прогулка получает марку своей погоды. Соберите все двенадцать.", "Each walk gets a stamp of its weather. Collect all twelve."), style = T.small, modifier = Modifier.padding(top = 10.dp))
    Sky.entries.chunked(3).forEach { row ->
        Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            row.forEach { sky ->
                val n = d.stamps[sky] ?: 0
                Column(Modifier.weight(1f).card().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(84.dp), contentAlignment = Alignment.Center) {
                        if (n > 0) Pic("stamp_${sky.stamp}", 84.dp) else Box(Modifier.size(70.dp).clip(RoundedCornerShape(6.dp)).background(C.track))
                    }
                    Text(sky.title, style = T.smallB, maxLines = 1)
                    Text(if (n > 0) "×$n" else "—", style = T.tiny)
                }
            }
        }
    }
}

/** Numbers for the ladders. */
fun deedValue(d: Data, id: String): Int = when (id) {
    "km" -> d.km.toInt()
    "patches" -> d.patches
    "hatched" -> d.pets.count { it.stage > 0 && !app.roamling.domain.Catalog[it.species].group.wild } - 1
    "species" -> d.met.size
    "forms" -> d.forms.size
    "stamps" -> d.stamps.size
    "scents" -> d.finds.count { it.ref.startsWith("scent:") && !it.ref.endsWith(":pack") }
    "wild" -> d.pets.count { it.stage > 0 && app.roamling.domain.Catalog[it.species].group.wild }
    "days" -> d.walks.map { dayOf(it.start) }.toSet().size
    else -> 0
}.coerceAtLeast(0)

@Composable
private fun DeedsList(d: Data) {
    Spacer(Modifier.height(8.dp))
    Deeds.ladders.forEach { l ->
        val v = deedValue(d, l.id)
        val done = l.steps.count { v >= it }
        val next = l.steps.firstOrNull { v < it }
        Row(Modifier.fillMaxWidth().padding(vertical = 5.dp).card().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Ico(l.icon, 36.dp)
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(l.title, style = T.bodyB, modifier = Modifier.weight(1f))
                    Text("★".repeat(done) + "☆".repeat(l.steps.size - done), style = T.tiny.copy(color = C.gold))
                }
                Meter(if (next == null) 1f else v / next.toFloat(), Modifier.padding(top = 5.dp), color = C.gold, h = 6.dp)
                Text(if (next == null) tr("Все ступени пройдены: ${fmt(v)}", "Every step done: ${fmt(v)}") else "${fmt(v)} / ${fmt(next)}", style = T.tiny, modifier = Modifier.padding(top = 2.dp))
            }
        }
    }
}

@Composable
private fun Totals(d: Data) {
    Spacer(Modifier.height(10.dp))
    val steps = d.days.sumOf { it.steps.toLong() }
    PixTiles(listOf(
        Triple(fmt1(d.km), tr("км прогулок", "km walked"), "boots"),
        Triple(fmt(steps), tr("шагов всего", "steps in all"), "paw"),
        Triple(fmt(d.patches), tr("клочков открыто", "patches cleared"), "map"),
        Triple(fmt(d.walks.size), tr("прогулок", "walks"), "scroll"),
        Triple(fmt(d.pets.count { it.stage > 0 }), tr("попутчиков", "companions"), "heart"),
        Triple(fmt(d.finds.size), tr("находок", "finds"), "gift"),
    ))
    // who walks along and what was found, opened by a tap (#4)
    var open by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf("") }
    val pets = d.pets.filter { it.stage > 0 }
    Row(Modifier.fillMaxWidth().padding(top = 10.dp).card().clickable { open = if (open == "pets") "" else "pets" }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Ico("heart", 22.dp); Text(tr("Попутчики · ${pets.size}", "Companions · ${pets.size}"), style = T.bodyB, modifier = Modifier.weight(1f).padding(start = 8.dp))
        Text(if (open == "pets") "▲" else "▼", style = T.small)
    }
    if (open == "pets") pets.sortedByDescending { it.meters }.forEach { p ->
        Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            app.roamling.ui.art.PetArt(p, 40.dp)
            Column(Modifier.weight(1f).padding(start = 8.dp)) {
                Text(p.name, style = T.smallB); Text(app.roamling.domain.Catalog[p.species].name + " · " + fmt1(p.meters / 1000) + tr(" км вместе", " km together"), style = T.tiny)
            }
        }
    }
    Row(Modifier.fillMaxWidth().padding(top = 8.dp).card().clickable { open = if (open == "finds") "" else "finds" }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Ico("gift", 22.dp); Text(tr("Находки · ${d.finds.size}", "Finds · ${d.finds.size}"), style = T.bodyB, modifier = Modifier.weight(1f).padding(start = 8.dp))
        Text(if (open == "finds") "▲" else "▼", style = T.small)
    }
    val refs = if (open == "finds") d.entries.map { it.ref } else emptyList()
    if (open == "finds") d.finds.sortedByDescending { it.at }.forEach { f ->
        val to = app.roamling.domain.Finds.givenTo(refs, f.id)?.let { d.byId[it] }
        Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Pic("find_${f.item}", 32.dp)
            Column(Modifier.weight(1f).padding(start = 8.dp)) {
                Text(app.roamling.domain.Finds.name(f.item), style = T.smallB)
                Text(listOfNotNull(app.roamling.domain.bi(f.place).takeIf { it.isNotBlank() && f.place != "gift" }, fmtDayYear(dayOf(f.at)),
                    to?.let { tr("подарено: ${it.name}", "given to ${it.name}") }).joinToString(" · "), style = T.tiny)
            }
        }
    }
    Section(tr("Шаги за 14 дней", "Steps over 14 days"))
    val days = (13 downTo 0).map { d.today - it }
    Bars(days.map { day -> dayShort(java.time.LocalDate.ofEpochDay(day).dayOfWeek.value - 1) to (d.days.firstOrNull { it.day == day }?.steps ?: 0).toDouble() }, hi = 13)
    Section(tr("Что ели попутчики", "What the companions ate"))
    val eaten = d.walks.fold(HashMap<String, Double>()) { m, w -> parseMap(w.tastes).forEach { (k, v) -> m[k] = (m[k] ?: 0.0) + v }; m }
    TasteStripe(eaten)
    Taste.entries.forEach { t ->
        Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Ico(t.icon, 20.dp); Text(t.title, style = T.smallB, modifier = Modifier.weight(1f).padding(start = 8.dp))
            Text("${fmt1((eaten[t.name] ?: 0.0) / 1000)} ${tr("км", "km")}", style = T.small)
        }
    }
    Section(tr("Когда гуляете", "When you walk"))
    val hours = IntArray(24); d.walks.forEach { hours[hourOf(it.start)]++ }
    Bars((0 until 24 step 2).map { h -> "$h" to (hours[h] + hours[h + 1]).toDouble() })
}

@Composable
fun WalkPage(id: Long, d: Data, nav: Nav) {
    val c = LocalContext.current.container
    val w = d.walks.firstOrNull { it.id == id } ?: run { nav.pop(); return }
    val route by produceState<List<Waypoint>>(emptyList(), id) { value = c.dao.route(id) }
    val finds = d.finds.filter { it.at in w.start..w.end }
    // a name of its own (#10) and a way out of the diary (#39)
    var naming by remember { mutableStateOf(false) }
    var forgetting by remember { mutableStateOf(false) }
    var big by remember { mutableStateOf(false) }
    val walking = d.s.walking && d.walks.firstOrNull()?.id == w.id
    Page(w.name.ifBlank { fmtDayYear(dayOf(w.start)) }, { nav.pop() }, action = { ShareButton { nav.sheet = "cards:walk:${w.id}" } }) {
        if (w.name.isNotBlank()) Text(fmtDayYear(dayOf(w.start)), style = T.small, modifier = Modifier.padding(bottom = 6.dp))
        Box(Modifier.fillMaxWidth().height(240.dp).card(), contentAlignment = Alignment.Center) {
            if (route.size < 2) Empty(tr("Маршрута нет", "No route"))
            else if (app.roamling.BuildConfig.SHOTS || android.os.Build.FINGERPRINT == "robolectric") Route(route, Modifier.fillMaxSize().padding(16.dp))
            else {
                app.roamling.ui.map.RouteMap(route, false, Modifier.fillMaxSize().padding(3.dp).clip(RoundedCornerShape(8.dp)))
                // the still map gives its touches to the page: a tap opens the big one
                Box(Modifier.fillMaxSize().clickable { big = true })
                Text("© OpenStreetMap", style = T.tiny.copy(color = Color(0xFF2E2618)), modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp).background(Color(0xAAFFFFFF)).padding(horizontal = 4.dp))
            }
            Pic("stamp_${(skyOf(w) ?: Sky.CLOUDS).stamp}", 60.dp, Modifier.align(Alignment.TopEnd).padding(8.dp))
        }
        Row(Modifier.padding(top = 12.dp)) {
            listOf(fmt1(w.meters / 1000) to tr("км", "km"), dur(((w.end - w.start) / 1000).toInt()) to tr("в пути", "out"), fmt(w.patches) to tr("новых клочков", "new patches"))
                .forEach { (v, l) -> Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) { Text(v, style = T.num); Text(l, style = T.tiny, textAlign = TextAlign.Center) } }
        }
        if (w.temp > -200) Text(tr("Погода: ", "Weather: ") + (skyOf(w)?.title?.lowercase() ?: "—") + ", ${w.temp.roundToInt()}°", style = T.small, modifier = Modifier.padding(top = 10.dp))
        // what the walk itself brought (#52)
        val earned = d.entries.filter { it.cones > 0 && it.at in w.start..w.end && !it.ref.startsWith("quest:") && !it.ref.startsWith("release:") }.sumOf { it.cones }
        if (earned > 0) Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) { Ico("cone", 20.dp)
            Text(tr("Собрано на прогулке: ", "Gathered on the walk: ") + app.roamling.domain.count(earned, "шишка", "шишки", "шишек", "cone", "cones"), style = T.smallB, modifier = Modifier.padding(start = 6.dp)) }
        Section(tr("Что ели", "What they ate"))
        val m = parseMap(w.tastes)
        TasteStripe(m)
        Taste.entries.filter { (m[it.name] ?: 0.0) > 0 }.forEach { t ->
            Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Ico(t.icon, 20.dp); Text(t.title, style = T.smallB, modifier = Modifier.weight(1f).padding(start = 8.dp)); Text("${fmt((m[t.name] ?: 0.0).roundToInt())} ${tr("м", "m")}", style = T.small)
            }
        }
        if (finds.isNotEmpty()) {
            Section(tr("Находки", "Finds"))
            finds.forEach { f -> Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) { Pic("find_${f.item}", 36.dp); Text(Finds.name(f.item), style = T.bodyB, modifier = Modifier.padding(start = 10.dp)) } }
        }
        Row(Modifier.fillMaxWidth().padding(top = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            app.roamling.ui.components.Ghost(if (w.name.isBlank()) tr("Назвать", "Name it") else tr("Переименовать", "Rename"), Modifier.weight(1f)) { naming = true }
            if (!walking) app.roamling.ui.components.Ghost(tr("Удалить", "Delete"), Modifier.weight(1f), color = C.bad) { forgetting = true }
        }
    }
    if (naming) {
        var name by remember { mutableStateOf(w.name) }
        app.roamling.ui.components.Popup({ naming = false }) {
            Text(tr("Название прогулки", "The walk's name"), style = T.h2)
            app.roamling.ui.components.Field(name, { name = it.take(60) }, tr("К маяку, вдоль реки, первый снег…", "To the lighthouse, along the river, first snow…"), Modifier.fillMaxWidth().padding(top = 10.dp))
            Btn(tr("Сохранить", "Save"), Modifier.fillMaxWidth().padding(top = 14.dp)) { val n = name.trim(); c.write { dao.renameWalk(w.id, n) }; naming = false }
        }
    }
    if (big) androidx.compose.ui.window.Dialog({ big = false }, androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(C.bg)) {
            app.roamling.ui.map.RouteMap(route, true, Modifier.fillMaxSize())
            Text("© OpenStreetMap", style = T.tiny.copy(color = Color(0xFF2E2618)), modifier = Modifier.align(Alignment.BottomStart).padding(8.dp).background(Color(0xAAFFFFFF)).padding(horizontal = 4.dp))
            Btn(tr("Закрыть", "Close"), Modifier.align(Alignment.BottomCenter).padding(bottom = 28.dp)) { big = false }
        }
    }
    if (forgetting) app.roamling.ui.components.Popup({ forgetting = false }) {
        Text(tr("Удалить прогулку?", "Delete the walk?"), style = T.h2)
        Text(tr("Она уйдёт из дневника вместе с маршрутом, её километры – из статистики. Открытый туман, находки и рост попутчиков останутся.",
            "It leaves the diary with its route, and its kilometres leave the stats. The fog it cleared, the finds and the companions' growth stay."), style = T.body, modifier = Modifier.padding(top = 6.dp))
        Btn(tr("Удалить", "Delete"), Modifier.fillMaxWidth().padding(top = 14.dp), color = C.bad) { forgetting = false; nav.pop(); c.write { dao.forgetWalk(w.id) } }
        app.roamling.ui.components.Ghost(tr("Оставить", "Keep it"), Modifier.fillMaxWidth().padding(top = 8.dp)) { forgetting = false }
    }
}

/** A walk's line, fitted into the box with north up. */
@Composable
private fun Route(pts: List<Waypoint>, modifier: Modifier) {
    val ink = if (C.dark) C.gold else C.wood
    Canvas(modifier) {
        val xs = pts.map { Grid.mx(it.lon) }; val ys = pts.map { Grid.my(it.lat) }
        val x0 = xs.min(); val x1 = xs.max(); val y0 = ys.min(); val y1 = ys.max()
        val k = minOf(size.width / max(x1 - x0, 1e-12), size.height / max(y1 - y0, 1e-12)).toFloat()
        val ox = (size.width - (x1 - x0).toFloat() * k) / 2; val oy = (size.height - (y1 - y0).toFloat() * k) / 2
        fun o(i: Int) = Offset(ox + (xs[i] - x0).toFloat() * k, oy + (ys[i] - y0).toFloat() * k)
        val p = Path().apply { pts.indices.forEach { if (it == 0) moveTo(o(it).x, o(it).y) else lineTo(o(it).x, o(it).y) } }
        drawPath(p, ink, style = Stroke(4.dp.toPx(), cap = StrokeCap.Round))
        drawCircle(Color(0xFF4F8A5B), 6.dp.toPx(), o(0)); drawCircle(Color(0xFFC4533A), 6.dp.toPx(), o(pts.lastIndex))
    }
}

/** The postcard button in a page's top bar. */
@Composable
fun ShareButton(onClick: () -> Unit) {
    Box(Modifier.size(44.dp).clip(androidx.compose.foundation.shape.CircleShape).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        app.roamling.ui.components.Icon(app.roamling.ui.components.Icons.SHARE, C.ink, 22.dp)
    }
}
