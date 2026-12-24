package app.roamling.ui.beasts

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.roamling.container
import app.roamling.domain.Catalog
import app.roamling.domain.Finds
import app.roamling.domain.Group
import app.roamling.domain.Growth
import app.roamling.domain.SPECIES
import app.roamling.domain.Shop
import app.roamling.domain.Species
import app.roamling.domain.Taste
import app.roamling.domain.fmt
import app.roamling.domain.fmt1
import app.roamling.domain.fmtDayYear
import app.roamling.domain.dayOf
import app.roamling.domain.paceName
import app.roamling.domain.tr
import app.roamling.ui.Data
import app.roamling.ui.Nav
import app.roamling.ui.Screen
import app.roamling.ui.art.Creature
import app.roamling.ui.art.Ico
import app.roamling.ui.art.Mini
import app.roamling.ui.art.PetArt
import app.roamling.ui.art.Pic
import app.roamling.ui.art.Pose
import app.roamling.ui.components.Btn
import app.roamling.ui.components.Field
import app.roamling.ui.components.Ghost
import app.roamling.ui.components.Meter
import app.roamling.ui.components.Page
import app.roamling.ui.components.Popup
import app.roamling.ui.components.Section
import app.roamling.ui.components.Segments
import app.roamling.ui.components.card
import app.roamling.ui.home.PetRow
import app.roamling.ui.theme.C
import app.roamling.ui.theme.T

private val forms = SPECIES.sumOf { it.forms.size }

@Composable
fun BestiaryScreen(d: Data, nav: Nav) {
    var tab by rememberSaveable { mutableIntStateOf(app.roamling.ui.Start.sub.also { app.roamling.ui.Start.sub = 0 }) }
    var where by rememberSaveable { mutableIntStateOf(0) }
    var order by rememberSaveable { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 16.dp)) {
        app.roamling.ui.art.Banner("banner_bestiary", tr("Бестиарий", "Bestiary"),
            tr("Видов ${d.met.size} из ${SPECIES.size} · форм ${d.forms.size} из $forms", "Species ${d.met.size} of ${SPECIES.size} · forms ${d.forms.size} of $forms"), Modifier.padding(top = 8.dp),
            stage = {
                // your own companions stand on the meadow: one of each species met, the most grown first
                val shown = d.pets.filter { it.stage > 0 }.sortedByDescending { it.stage }.distinctBy { it.species }.take(4)
                Row(Modifier.align(Alignment.BottomEnd).padding(end = 6.dp, bottom = 4.dp), verticalAlignment = Alignment.Bottom) {
                    shown.forEachIndexed { i, p -> PetArt(p, if (i == 0) 70.dp else 56.dp, phase = i * .3f, flip = i % 2 == 1) }
                }
            })
        Segments(listOf(tr("Все виды", "All species"), tr("Формы", "Forms"), tr("Мои · ${d.pets.count { it.stage > 0 }}", "Mine · ${d.pets.count { it.stage > 0 }}")), tab, Modifier.padding(top = 10.dp)) { tab = it }
        if (tab == 1) Forms(d, nav, Modifier.weight(1f)) else Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            if (tab == 0) Group.entries.forEach { g ->
                val list = Catalog.of(g)
                Section(g.title + " · " + list.count { it.id in d.met } + "/" + list.size)
                if (g == Group.HOME) Text(homeLine(d), style = T.small, modifier = Modifier.padding(bottom = 8.dp))
                list.chunked(4).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                        row.forEach { sp -> SpeciesTile(sp, sp.id in d.met, Modifier.weight(1f)) { nav.push(Screen.SpeciesInfo(sp.id)) } }
                        repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            } else Mine(d, nav, where, { where = it }, order, { order = it })
            Spacer(Modifier.height(20.dp))
        }
    }
}

/**
 * Your own companions (#26, #27): who is where – all, the backpack, the den, out on the map – and in what order:
 * by kind and age, so twins lie side by side and the spare ones are easy to let go, or by growth, or the newest first.
 */
@Composable
private fun Mine(d: Data, nav: Nav, where: Int, onWhere: (Int) -> Unit, order: Int, onOrder: (Int) -> Unit) {
    val all = d.pets.filter { it.stage > 0 }
    val inTeam = d.team.map { it.id }.toSet()
    fun place(p: app.roamling.data.Pet) = when { p.id in d.residents -> 3; p.id in inTeam -> 1; else -> 2 }
    val counts = (1..3).associateWith { k -> all.count { place(it) == k } }
    androidx.compose.foundation.layout.FlowRow(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(tr("Все · ${all.size}", "All · ${all.size}"), tr("В рюкзаке · ${counts[1]}", "Backpack · ${counts[1]}"), tr("В логове · ${counts[2]}", "Den · ${counts[2]}"), tr("На карте · ${counts[3]}", "On the map · ${counts[3]}"))
            .forEachIndexed { i, label -> if (i == 0 || counts[i]!! > 0 || where == i) app.roamling.ui.components.Chip(label, where == i) { onWhere(i) } }
    }
    // wraps whole words to the next line instead of squeezing the last one into a column (#55)
    androidx.compose.foundation.layout.FlowRow(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.Center) {
        Text(tr("Порядок:", "Order:"), style = T.small, modifier = Modifier.padding(end = 4.dp, top = 4.dp))
        listOf(tr("по видам", "by kind"), tr("по росту", "by growth"), tr("по сердечкам", "by hearts"), tr("новые", "newest")).forEachIndexed { i, label ->
            Text(label, style = T.smallB.copy(color = if (order == i) C.acc else C.mute), maxLines = 1, softWrap = false, modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { onOrder(i) }.padding(horizontal = 6.dp, vertical = 4.dp))
        }
    }
    val shown = all.filter { where == 0 || place(it) == where }
    fun mark(p: app.roamling.data.Pet) = when (place(p)) { 3 -> tr("на карте", "on the map"); 1 -> if (d.s.team.firstOrNull() == p.id) tr("вожак", "leader") else tr("в рюкзаке", "backpack"); else -> null }
    if (shown.isEmpty()) Text(tr("Здесь пока никого.", "Nobody here yet."), style = T.small, modifier = Modifier.padding(top = 12.dp))
    when (order) {
        0 -> shown.groupBy { it.species }.entries.sortedWith(compareBy({ -it.value.size }, { Catalog[it.key].name })).forEach { (sp, list) ->
            // a kind with twins gets a header, so the spare ones stand out
            if (list.size > 1) Section(Catalog[sp].name + " · " + list.size)
            list.sortedWith(compareBy({ -it.stage }, { it.id })).forEach { p -> PetRow(p, onClick = { nav.push(Screen.PetInfo(p.id)) }, mark = mark(p)) }
        }
        1 -> shown.sortedWith(compareBy({ -it.stage }, { -Growth.progress(it) }, { it.id })).forEach { p -> PetRow(p, onClick = { nav.push(Screen.PetInfo(p.id)) }, mark = mark(p)) }
        // the closest friends first (#37)
        2 -> shown.sortedWith(compareBy({ -it.bond }, { -it.stage }, { it.id })).forEach { p ->
            PetRow(p, onClick = { nav.push(Screen.PetInfo(p.id)) }, mark = mark(p)) {
                Row(verticalAlignment = Alignment.CenterVertically) { app.roamling.ui.art.Ico("heart", 18.dp, dim = p.bond < 1); Text(" ${p.bond.toInt()}", style = T.numS) }
            }
        }
        else -> shown.sortedByDescending { it.born }.forEach { p -> PetRow(p, onClick = { nav.push(Screen.PetInfo(p.id)) }, mark = mark(p)) }
    }
}

@Composable
private fun SpeciesTile(sp: Species, met: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Column(modifier.card().clickable(onClick = onClick).padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Mini(sp.id, 56.dp, dim = !met, silhouette = true)
        Text(if (met) sp.name else "???", style = T.tiny.copy(color = if (met) C.ink else C.mute), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = 4.dp))
    }
}

/** Every grown form in one place (#49): all, the ones you have or still miss, and by the taste they grow from. */
@Composable
private fun Forms(d: Data, nav: Nav, modifier: Modifier) {
    var have by rememberSaveable { mutableIntStateOf(0) }
    var taste by rememberSaveable { mutableIntStateOf(-1) }
    val all = androidx.compose.runtime.remember { SPECIES.flatMap { sp -> sp.forms.indices.map { sp to it } } }
    fun got(sp: Species, i: Int) = "${sp.id}:$i" in d.forms
    val shown = all.filter { (sp, i) -> (taste < 0 || sp.forms[i].taste.ordinal == taste) && (have == 0 || got(sp, i) == (have == 1)) }
    Column(modifier) {
        Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(tr("Все", "All"), tr("Есть", "Mine"), tr("Ещё нет", "Missing")).forEachIndexed { i, s -> app.roamling.ui.components.Chip(s, have == i) { have = i } }
        }
        Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Taste.entries.forEach { t ->
                val on = taste == t.ordinal
                Box(Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).background(if (on) C.acc else C.card2).clickable { taste = if (on) -1 else t.ordinal }.padding(vertical = 5.dp), contentAlignment = Alignment.Center) { Ico(t.icon, 24.dp) }
            }
        }
        Text((if (taste >= 0) Taste.entries[taste].title + ": " else "") + tr("${shown.count { got(it.first, it.second) }} из ${shown.size}", "${shown.count { got(it.first, it.second) }} of ${shown.size}") +
            tr(" · подросток станет той, чьей еды ел больше", " · a teen grows into the one it was fed for"), style = T.tiny, modifier = Modifier.padding(vertical = 6.dp))
        androidx.compose.foundation.lazy.grid.LazyVerticalGrid(androidx.compose.foundation.lazy.grid.GridCells.Fixed(3), Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 20.dp)) {
            items(shown.size, key = { shown[it].first.id + shown[it].second }) { n ->
                val (sp, i) = shown[n]; val f = sp.forms[i]; val mine = got(sp, i)
                Column(Modifier.card().clickable { nav.push(Screen.SpeciesInfo(sp.id)) }.padding(vertical = 8.dp, horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Mini(sp.id, 72.dp, dim = !mine, frame = sp.formFrame(i), silhouette = true)
                    Text(if (mine) f.name else "???", style = T.smallB.copy(color = if (mine) C.ink else C.mute), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Ico(f.taste.icon, 14.dp)
                        Text(if (sp.id in d.met) sp.name else "???", style = T.tiny, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 3.dp))
                    }
                }
            }
        }
    }
}

/** Who the well-walked places wait for, and how far it is. */
private fun homeLine(d: Data): String {
    val best = app.roamling.domain.Ground.best(d.patchRows)
    val next = app.roamling.domain.Ground.next(d.met)?.wild?.days ?: return tr("Все, кто живёт на хоженых местах, уже с вами.", "Everyone from the well-walked places is with you.")
    val so = if (best < next) tr("Самое хоженое место – ${app.roamling.domain.count(best, "день", "дня", "дней", "day", "days")}, следующий ждёт $next.", "Your best walked place: ${app.roamling.domain.count(best, "день", "дня", "дней", "day", "days")}; the next one waits for $next.")
        else tr("Следующий уже ждёт: пройдите по самым хоженым местам.", "The next one is waiting: walk your best-walked places.")
    return tr("Приходят туда, где вы гуляете снова и снова. Новые улицы не нужны. ", "They come where you walk again and again. No new streets needed. ") + so
}

/** How a species is come by. */
fun howToMeet(sp: Species): String = when {
    sp.group == Group.STARTER -> tr("Стартовый: выбирается в начале; иногда попадается в любом яйце.", "A starter: picked at the start; now and then in any egg.")
    sp.group == Group.LEGEND -> tr("Легендарный: приходит сам. Условие – ", "Legendary: comes by itself. What it takes: ") + app.roamling.ui.home.wildRule(sp.wild!!) + "."
    sp.group == Group.HOME -> tr("Живёт в своей округе. Придёт на место, где вы гуляли ${sp.wild!!.days} ${if (sp.wild.days == 3) "разных дня" else "разных дней"}: ищите тучку на карте во время прогулки.",
        "Lives on the home ground. Comes to a place you have walked on ${sp.wild!!.days} different days: look for a cloud on the map during a walk.")
    sp.wild != null -> tr("Дикий: приходит сам. ${sp.wild.title}: ", "Wild: comes by itself. ${sp.wild.title}: ") + app.roamling.ui.home.wildRule(sp.wild) + tr(". Ищите тучку на карте во время прогулки.", ". Look for a cloud on the map during a walk.")
    else -> {
        val t = when (sp.group) { Group.WATER -> Taste.WATER; Group.STONE -> Taste.STONE; Group.HEIGHT -> Taste.HEIGHT; else -> Taste.GREEN }
        tr("Из яйца: такие лежат в тумане на клочках со вкусом «${t.title}».", "From an egg: these lie in the fog on patches tasting of «${t.title}».")
    }
}

@Composable
fun SpeciesPage(id: String, d: Data, nav: Nav) {
    val sp = Catalog[id]
    val met = id in d.met
    val mine = d.pets.filter { it.species == id && it.stage > 0 }
    Page(if (met) sp.name else "???", { nav.pop() }) {
        Box(Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(16.dp)).background(C.card2), contentAlignment = Alignment.Center) {
            Creature(sp.id, if (mine.isNotEmpty()) Growth.frame(mine.maxBy { it.stage }) else 0, 170.dp, look = if (met) app.roamling.ui.art.Look.FULL else app.roamling.ui.art.Look.SILHOUETTE)
        }
        Text(sp.group.title + " · " + tr("любит темп: ", "likes a pace: ") + paceName(sp.pace), style = T.small, modifier = Modifier.padding(top = 10.dp))
        if (met && sp.about.isNotEmpty()) Text(sp.about, style = T.body, modifier = Modifier.padding(top = 4.dp))
        Text(howToMeet(sp), style = T.body, modifier = Modifier.padding(top = 6.dp))
        Section(tr("Стадии", "Stages"))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StageTile(sp.id, 0, tr("Малыш", "Baby"), null, met, Modifier.weight(1f))
            StageTile(sp.id, 1, tr("Подросток", "Teen"), null, mine.any { it.stage >= 2 }, Modifier.weight(1f))
        }
        Section(tr("Взрослые формы", "Grown forms"))
        Text(tr("Какой вырастет подросток, решает, где вы с ним гуляли.", "What a teen grows into depends on where you walked it."), style = T.small)
        sp.forms.chunked(2).forEachIndexed { r, row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                row.forEachIndexed { k, f ->
                    val i = r * 2 + k
                    StageTile(sp.id, sp.formFrame(i), if ("${sp.id}:$i" in d.forms) f.name else "???", f.taste, "${sp.id}:$i" in d.forms, Modifier.weight(1f))
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        if (mine.isNotEmpty()) {
            Section(tr("Ваши", "Yours"))
            mine.forEach { p -> PetRow(p, onClick = { nav.push(Screen.PetInfo(p.id)) }) }
        }
    }
}

/**
 * A twin is not a spare (#7): it can grow into a form of its kind nobody of yours has yet – the card says which and
 * what to feed it – or be let go to live at a place on the map.
 */
@Composable
private fun TwinCard(p: app.roamling.data.Pet, sp: Species, d: Data, others: Int, onRelease: () -> Unit) {
    val missing = Growth.formsMissing(sp.id, d.pets)
    Column(Modifier.fillMaxWidth().padding(top = 12.dp).card(color = C.goldSoft).padding(12.dp)) {
        Text(tr("Двойник", "A twin"), style = T.h3)
        Text(when {
            p.stage < 3 && missing.isNotEmpty() -> tr("${sp.name} у вас уже есть ($others). Этого можно вырастить в форму, которой ещё нет:", "You already have a ${sp.name} ($others). This one can grow into a form you don't have yet:")
            missing.isNotEmpty() -> tr("Ещё нет форм:", "Forms still missing:")
            else -> tr("Все формы вида у вас уже есть.", "You have every form of its kind.")
        }, style = T.small, modifier = Modifier.padding(top = 4.dp))
        missing.forEach { i ->
            val f = sp.forms[i]
            Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Mini(sp.id, 36.dp, dim = "${sp.id}:$i" !in d.forms, frame = sp.formFrame(i), silhouette = true)
                Ico(f.taste.icon, 16.dp, Modifier.padding(start = 6.dp))
                Text(tr("${if ("${sp.id}:$i" in d.forms) f.name else "???"} – ${if (p.stage < 3) "кормите" else "любит"}: ${f.taste.title.lowercase()}", "${if ("${sp.id}:$i" in d.forms) f.name else "???"} – ${if (p.stage < 3) "feed it" else "loves"}: ${f.taste.title.lowercase()}"),
                    style = T.small.copy(color = C.ink), modifier = Modifier.padding(start = 4.dp))
            }
        }
        Text(tr("Или отпустите его жить на карте: он будет ждать вас там с подарками.", "Or let it live on the map: it will wait for you there with gifts."), style = T.small, modifier = Modifier.padding(top = 8.dp))
        Ghost(tr("Отпустить жить здесь", "Let it live here"), Modifier.fillMaxWidth().padding(top = 8.dp), small = true, onClick = onRelease)
    }
}

@Composable
private fun StageTile(kind: String, frame: Int, title: String, taste: Taste?, seen: Boolean, modifier: Modifier) {
    Column(modifier.card().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Mini(kind, 80.dp, dim = !seen, frame = frame, silhouette = true)
        Text(title, style = T.smallB, textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (taste != null) Row(verticalAlignment = Alignment.CenterVertically) { Ico(taste.icon, 16.dp); Text(taste.title, style = T.tiny, modifier = Modifier.padding(start = 3.dp)) }
    }
}

@Composable
fun PetPage(id: Long, d: Data, nav: Nav) {
    val c = LocalContext.current.container
    // a swipe on the picture goes to the next one of the same company: the den, the backpack or all of them (#15)
    var cur by rememberSaveable(id) { androidx.compose.runtime.mutableLongStateOf(id) }
    val p = d.byId[cur] ?: d.byId[id] ?: run { nav.pop(); return }
    val ring = when {
        d.den.any { it.id == p.id } -> d.den
        d.team.any { it.id == p.id } -> d.team
        else -> d.pets.filter { it.stage > 0 }
    }.takeIf { r -> r.any { it.id == p.id } } ?: listOf(p)
    val at = ring.indexOfFirst { it.id == p.id }
    fun go(step: Int) { cur = ring[(at + step + ring.size) % ring.size].id }
    val sp = Catalog[p.species]
    var give by rememberSaveable { mutableStateOf(false) }
    var rename by rememberSaveable { mutableStateOf(false) }
    var reform by rememberSaveable { mutableStateOf(false) }
    var gear by rememberSaveable { mutableStateOf(false) }
    var release by rememberSaveable { mutableStateOf(false) }
    val inTeam = p.id in d.s.team
    Page(p.name, { nav.pop() }, action = {
        if (p.stage > 0) app.roamling.ui.journal.ShareButton { nav.sheet = "cards:pet:${p.id}" }
        Text(tr("Имя", "Name"), style = T.smallB.copy(color = C.acc), modifier = Modifier.clickable { rename = true }.padding(12.dp)) }) {
        val stage = listOf(tr("Яйцо", "Egg"), tr("Малыш", "Baby"), tr("Подросток", "Teen"), sp.forms[p.form.coerceAtLeast(0)].name)[p.stage]
        Box(Modifier.pointerInput(ring.size) {
            var dx = 0f
            detectHorizontalDragGestures(onDragStart = { dx = 0f }, onDragEnd = { if (ring.size > 1 && kotlin.math.abs(dx) > 60.dp.toPx()) go(if (dx < 0) 1 else -1) }) { _, x -> dx += x }
        }) {
            androidx.compose.runtime.key(p.id) { PetHero(p, sp, stage, d.entries.any { it.ref == "pat:${p.id}:${d.today}" }) { nav.push(Screen.SpeciesInfo(sp.id)) } }
        }
        if (ring.size > 1) Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            val prev = ring[(at - 1 + ring.size) % ring.size]; val next = ring[(at + 1) % ring.size]
            Text("‹ " + prev.name, style = T.smallB.copy(color = C.acc), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f).clickable { go(-1) }.padding(vertical = 8.dp))
            Text("${at + 1} / ${ring.size}", style = T.tiny)
            Text(next.name + " ›", style = T.smallB.copy(color = C.acc), maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.End, modifier = Modifier.weight(1f).clickable { go(1) }.padding(vertical = 8.dp))
        }
        if (p.stage > 0) Gifts(p, d) { give = true }
        if (p.stage > 0) EvolutionTree(p, sp, d)
        Passport(p, sp, d)
        val resident = d.residents[p.id]
        val twins = Growth.twinsOf(p, d.pets.filter { it.id !in d.residents })
        if (resident == null && p.stage > 0 && twins.isNotEmpty()) TwinCard(p, sp, d, twins.size) { release = true }
        if (resident != null) {
            Section(tr("Живёт на карте", "Lives on the map"))
            val here = d.s.lastLat.takeIf { it != 0.0 }?.let { app.roamling.geo.Grid.distance(it, d.s.lastLon, resident.lat, resident.lon) }
            val visited = d.entries.any { it.ref == "visit:${p.id}:${d.monday}" }
            Text(tr("Поселился ${fmtDayYear(dayOf(resident.at))}${if (resident.home) " – место ему по вкусу" else ""}. ", "Settled ${fmtDayYear(dayOf(resident.at))}${if (resident.home) " – a place to its taste" else ""}. ") +
                (when { visited -> tr("На этой неделе вы уже виделись.", "You've met this week already."); System.currentTimeMillis() - resident.at < Growth.SETTLE_MS -> tr("Обживается – первый подарок будет завтра.", "Settling in – the first gift comes tomorrow."); else -> tr("Пройдите мимо – и он вынесет подарок.", "Walk by and it will bring a gift.") }) +
                (here?.let { tr(" До него ~${fmt(it.toInt())} м.", " ~${fmt(it.toInt())} m away.") } ?: ""), style = T.small)
            Ghost(tr("Позвать домой", "Call it home"), Modifier.fillMaxWidth().padding(top = 8.dp), small = true) { c.write { callHome(p); say(tr("${p.name} вернулся в логово", "${p.name} is back in the den")) } }
        } else {
        Section(tr("Рюкзак", "Backpack"))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            when {
                d.s.team.firstOrNull() == p.id -> Text(tr("Вожак рюкзака", "Leads the backpack"), style = T.bodyB, modifier = Modifier.weight(1f).padding(vertical = 10.dp))
                inTeam -> { Btn(tr("Сделать вожаком", "Make leader"), Modifier.weight(1f), small = true) { c.write { toTeam(p.id, 0) } }
                    Ghost(tr("В логово", "To the den"), Modifier.weight(1f), small = true) { c.write { toDen(p.id) } } }
                p.stage > 0 -> { Btn(tr("В рюкзак", "Take along"), Modifier.weight(1f), small = true) { c.write { toTeam(p.id, if (d.team.size < 3) d.team.size else 2) } }
                    Ghost(tr("Вожаком", "As leader"), Modifier.weight(1f), small = true) { c.write { toTeam(p.id, 0) } } }
            }
        }
        if (p.stage > 0) Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Ghost(if (p.gear.isEmpty()) tr("Надеть снаряжение", "Put on gear") else Shop.byId[p.gear]?.name ?: p.gear, Modifier.weight(1f), small = true) { gear = true }
            if (p.stage == 3 && sp.forms.size > 1) Ghost(if (p.bond >= Growth.FREE_FORM_BOND) tr("Сменить форму", "Change form") else tr("Камень ветвления · ${d.s.stones}", "Branch stone · ${d.s.stones}"), Modifier.weight(1f), small = true) { reform = true }
        }
        }
    }
    if (release) Popup({ release = false }) {
        Text(tr("Отпустить жить здесь?", "Let it live here?"), style = T.h2)
        Text(tr("${p.name} поселится там, где вы сейчас стоите, и будет на карте. Сейчас – ${Growth.RELEASE_CONES * p.stage} шишек. " +
            "Раз в неделю, проходя мимо, получите находку и шишки – вдвое больше, если место ему по вкусу (${Growth.loves(p).title.lowercase()}). " +
            "Он останется вашим и в бестиарии, позвать домой можно в любой момент.",
            "${p.name} will settle where you stand now and show on the map. Now – ${Growth.RELEASE_CONES * p.stage} cones. " +
            "Once a week, walking by, you get a find and cones – twice as many if the place is to its taste (${Growth.loves(p).title.lowercase()}). " +
            "It stays yours and in the bestiary; you can call it home any time."), style = T.small, modifier = Modifier.padding(top = 6.dp))
        Btn(tr("Отпустить", "Let it go"), Modifier.fillMaxWidth().padding(top = 12.dp)) {
            c.write { val why = release(p); say(why ?: tr("${p.name} поселился здесь. Заходите в гости!", "${p.name} settled here. Drop by!")) }; release = false
        }
    }
    if (give) Popup({ give = false }) {
        val loves = Growth.loves(p)
        val refs = d.entries.map { it.ref }
        val free = d.finds.filter { Finds.givenTo(refs, it.id) == null }
        Text(tr("Подарить находку", "Give a find"), style = T.h2)
        Text(tr("${p.name} любит ${loves.title.lowercase()}: такое согреет вдвое сильнее. Находка останется у него.",
            "${p.name} loves ${loves.title.lowercase()}: that warms it twice as much. The find stays with it."), style = T.small, modifier = Modifier.padding(top = 4.dp, bottom = 4.dp))
        if (free.isEmpty()) Text(tr("Свободных находок нет – они появятся на прогулках.", "No finds to give – they turn up on walks."), style = T.body, modifier = Modifier.padding(top = 8.dp))
        free.groupBy { it.item }.entries.sortedWith(compareByDescending<Map.Entry<String, List<app.roamling.data.Find>>> { Finds.taste(it.key) == loves }.thenBy { Finds.name(it.key) }).forEach { (item, list) ->
            val loved = Finds.taste(item) == loves
            Row(Modifier.fillMaxWidth().padding(top = 8.dp).card(edge = if (loved) C.gold else null).clickable {
                val f = list.minBy { it.at }
                c.write { give(p, f)?.let { w -> say(if (w >= Finds.GIFT_LOVED) tr("${p.name} в восторге от подарка · +1 сердечко", "${p.name} adores it · +1 heart") else tr("${p.name} рад подарку · +½ сердечка", "${p.name} is glad of it · +½ heart")) } }
                give = false
            }.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Pic("find_$item", 40.dp)
                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                    Text(Finds.name(item) + if (list.size > 1) " ×${list.size}" else "", style = T.bodyB)
                    Text(Finds.taste(item).title + if (loved) tr(" · любимое", " · a favourite") else "", style = T.small.copy(color = if (loved) C.gold else C.mute))
                }
                if (loved) Ico("heart", 22.dp)
            }
        }
    }
    if (rename) {
        var name by rememberSaveable { mutableStateOf(p.name) }
        Popup({ rename = false }) {
            Text(tr("Как зовут?", "What's its name?"), style = T.h2)
            Field(name, { name = it.take(20) }, tr("Имя", "Name"), Modifier.fillMaxWidth().padding(top = 10.dp))
            Btn(tr("Сохранить", "Save"), Modifier.fillMaxWidth().padding(top = 12.dp)) { c.write { rename(p, name) }; rename = false }
        }
    }
    if (gear) Popup({ gear = false }) {
        Text(tr("Снаряжение", "Gear"), style = T.h2)
        val owned = Shop.gear.filter { it.id in d.s.owned }
        if (owned.isEmpty()) Text(tr("Пока ничего нет – загляните в лавку.", "Nothing yet – have a look in the shop."), style = T.body, modifier = Modifier.padding(top = 8.dp))
        owned.forEach { th ->
            // who wears it now, so nobody is left bare in the frost by accident (#9)
            val on = d.pets.firstOrNull { it.gear == th.id && it.id != p.id }
            Row(Modifier.fillMaxWidth().padding(top = 8.dp).card().clickable {
                c.write { wear(p, if (p.gear == th.id) "" else th.id); if (on != null && p.gear != th.id) say(tr("${th.name} надет. ${on.name} теперь без него", "${th.name} is on. ${on.name} goes without it now")) }; gear = false
            }.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Pic("gear_${th.id}", 40.dp)
                Column(Modifier.weight(1f).padding(start = 10.dp)) { Text(th.name, style = T.bodyB); Text(th.help, style = T.small)
                    if (on != null) Text(tr("Сейчас носит ${on.name}", "${on.name} wears it now"), style = T.small.copy(color = C.gold)) }
                if (p.gear == th.id) Text("✓", style = T.h2.copy(color = C.ok))
            }
        }
    }
    if (reform) Popup({ reform = false }) {
        val free = p.bond >= Growth.FREE_FORM_BOND
        Text(if (free) tr("Сменить форму", "Change form") else tr("Камень ветвления", "Branch stone"), style = T.h2)
        Text(if (free) tr("${p.name} доверяет вам на все десять сердечек – и станет любой формой своего вида без камня, когда захотите.", "${p.name} trusts you with all ten hearts – and takes any form of its kind without a stone, whenever you like.")
            else tr("Превращает взрослого в другую форму его вида. Камней: ${d.s.stones}. Купить можно в лавке. С десятью сердечками – без камня.", "Turns a grown one into another form of its species. Stones: ${d.s.stones}. They're sold in the shop. With ten hearts – no stone needed."), style = T.small)
        sp.forms.forEachIndexed { i, f ->
            Row(Modifier.fillMaxWidth().padding(top = 8.dp).card().clickable(enabled = (free || d.s.stones > 0) && i != p.form) { c.write { if (reform(p, i)) say(tr("Теперь – ${f.name}", "Now a ${f.name}")) }; reform = false }.padding(8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Mini(sp.id, 52.dp, frame = sp.formFrame(i), dim = "${sp.id}:$i" !in d.forms && i != p.form)
                Text(f.name, style = T.bodyB, modifier = Modifier.weight(1f).padding(start = 10.dp))
                if (i == p.form) Text("✓", style = T.h2.copy(color = C.ok))
            }
        }
    }
}

/** What it has been given, and a button to give one more find a day (#16). */
@Composable
private fun Gifts(p: app.roamling.data.Pet, d: Data, onGive: () -> Unit) {
    val mine = d.entries.filter { it.ref.startsWith("given:") && it.ref.endsWith(":${p.id}") }
        .mapNotNull { e -> e.ref.split(':').getOrNull(1)?.toLongOrNull()?.let { fid -> d.finds.firstOrNull { it.id == fid } } }
    val today = d.entries.any { it.ref == Finds.treatRef(p.id, d.today) }
    Column(Modifier.fillMaxWidth().padding(top = 12.dp).card().padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tr("Подарки", "Gifts") + if (mine.isNotEmpty()) " · ${mine.size}" else "", style = T.h3, modifier = Modifier.weight(1f))
            if (today) Text(tr("сегодня уже дарили", "given one today"), style = T.tiny)
            else Btn(tr("Подарить находку", "Give a find"), small = true, onClick = onGive)
        }
        if (mine.isEmpty()) Text(tr("Находки с прогулок можно дарить – по одной в день. Любимое согревает сильнее.",
            "Finds from walks can be given – one a day. A favourite warms it more."), style = T.small, modifier = Modifier.padding(top = 4.dp))
        else Row(Modifier.padding(top = 6.dp).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            mine.reversed().forEach { Pic("find_${it.item}", 34.dp) }
        }
    }
}
