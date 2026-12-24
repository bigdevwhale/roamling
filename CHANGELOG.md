# Changelog

<!--
Telegram: end each version's section with a hidden block for the StillCraft chat. Start it with a
line "<!-- tg", then 2-4 short lines in Russian for users (what is new, what is fixed), no markdown,
then close it like any HTML comment. The release notes carry it, and the chat bot posts those lines.
-->

## [1.8.0] - 2026-12-24

### Added
- **Home ground – 12 companions for those who walk one village or one district:** each comes to a patch you have walked on so many different days – from the third to the hundredth. No new streets needed; one newcomer a day. The bestiary has their own section and tells how long till the next.
- **30 more companions – 112 in all:** five each for the green, the water and the hills; new weather, time-of-day and season ones, two for long walks and two legends – the Hedgewarden for 30 home patches, each walked on ten days, and the Yearstag for all four seasons.
- **Marks on the map:** what each place feeds with – green, water, stone, height – so a form can be planned. The mountain button hides them.
- **The colour of the fog:** grey, blue, lilac, mint, sunset, ink (Settings → Look).
- **Squads:** save the companions you walk with under a name and take them all at once from the backpack.
- **Forms in the bestiary:** a separate page of every grown form with filters – have, not yet, by taste.
- **The walk on a real map:** a walk's page shows the route over streets; tap to open it full screen.
- **More cones:** for days in a row, for long walks, for new and known patches and for a new district. The shop tells where cones come from.

### Changed
- **The moon** over the rest stop has tonight's real phase.
- **Weather** is refreshed each time the app opens and every 15 minutes; its page says where the data comes from, how fresh it is and the exact conditions of each creature.
- **The night quest** counts from 22:00 to 7:00, including walks that set out earlier and ended after ten.

### Fixed
- **Finishing a walk** no longer hangs: it used to wait for the map server and Health Connect.
- **What a place feeds with** is learnt even when one of the OpenStreetMap servers is broken: the next one is asked, a server reachable from Russia now works on Android 13 and older too, and the questions are spaced out so the servers no longer turn the app away.
- **The weak GPS note** no longer hides behind the card at the bottom of the map.

<!-- tg
42 новых попутчика, теперь их 112. Двенадцать живут в «Своей округе»: приходят туда, где вы гуляете снова и снова, новые улицы для них не нужны.
На карте видно, чем кормит каждое место, а туману можно выбрать цвет.
Отряды в рюкзаке, все взрослые формы в бестиарии с фильтрами, прогулка на настоящей карте и больше шишек.
Прогулка теперь заканчивается сразу, а не через раз.
-->

## [1.7.0] - 2026-12-18

### Added
- **The weather in words (#43, #42):** tap the weather on the rest stop. The sky and the temperature in a sentence, the wind, the clouds, sunrise and sunset, the next six hours; «What to put on» – the gear that helps in this weather, who wears it, what's in the den or the shop; «Who may come now» – the conditions that hold right now (a thaw, poplar fluff, golden hour…) and, for the rest, when they come.
- **The hook (#38, #41):** a cloud or the scent's find across water or behind a fence is pulled in from up to 150 m past your reach – once a day, for 10 to 40 cones, the farther the dearer.
- **Name a walk, delete a walk (#10, #39):** on a walk's page. A deleted walk leaves the diary with its route and kilometres; the fog it cleared, the finds and the companions' growth stay.
- **Companions by hearts (#37):** a new order in «Mine», each with its hearts shown.

### Fixed
- **Clouds at sea (#36, #40):** a cloud now shows up only on a path walked before or on the walk's own trail – ahead first, then to the sides, then behind; with nothing walked around it doesn't come, and a lure isn't spent.

<!-- tg
Нажмите на погоду на привале: она расписана словами, видно, что надеть и кто из диких может прийти – оттепель, тополиный пух и прочее.
Появился крюк: тучку или находку за водой и забором можно достать раз в день за шишки. Тучки больше не появляются в море – только на хоженых дорожках.
Прогулки можно называть и удалять, а попутчиков – сортировать по сердечкам.
-->

## [1.6.1] - 2026-12-13

### Fixed
- **A purple sky over the bench (#34, #35):** the new spring, autumn and winter scenes kept their magenta background instead of letting the real sky through – the cutter read the background from all four corners, and a scene's bottom corners are ground. It reads only the magenta ones now; the three seasonal pictures are cut again and the weather's sky shows above the bench.

<!-- tg
Небо над лавочкой снова настоящее: в зимней, весенней и осенней сцене вместо неба была пурпурная заливка
-->

## [1.6.0] - 2026-12-12

### Added
- **The bench in every season (#31):** the rest stop has its spring (flowers, first green), autumn (yellow grass, leaves, mushrooms) and winter (snow, frost, bare branches) – by the month where you are (the south the other way round), and winter on any snowy day. The backpack postcard follows the season too.
- **Fog density, as in Fogwalk (#32):** Settings → View → «Fog on the map»: dense, normal, light or haze – the lighter, the better the streets show under it. Walked ground stays open always.
- **Filters and order in «Mine» (#26, #27):** all, the backpack, the den, out on the map – with counts – and by kind (twins side by side under a header), by growth or the newest first. Each companion carries a mark: leader, in the backpack or on the map.

### Fixed
- **Back to the backpack (#30):** a companion opened from the backpack returns there with «back», not to the meadow.
- **Endless fireflies (#28):** a wild one you don't have yet now comes far more often than one you have; the more you have of a kind, the rarer it comes, and a kind with three companions and every form grown stops coming by itself (a lure still calls it).

<!-- tg
Лавочка на привале теперь меняется по сезонам: весной цветы, осенью листья, зимой снег
Туман на карте можно сделать легче – в настройках, как в Fogwalk
В бестиарии «Мои» – фильтры (рюкзак, логово, на карте) и сортировка по видам и росту; видно, кто живёт на карте
Светлячки больше не приходят без конца: новые виды появляются чаще, а «назад» из попутчика возвращает в рюкзак
-->

## [1.5.0] - 2026-12-08

### Added
- **Hearts mean something (idea from the chat):** every two of the leader's hearts part the fog 5% wider (up to 25% at ten), and a grown companion with all ten hearts changes its form without a branch stone. The passport says what the hearts give now and what the next step brings.
- **More to spend cones on:** an egg from the stall (120 cones, into a free pocket – whose it is, you see at the hatching), and weather gear can be sewn up twice: ×1.45 for 100 cones, then ×1.6 for 200 more.
- **The walk says when GPS fails (#21, #19):** a note on the walk panel – a weak signal (with its ± metres), no signal at all, or riding too fast – instead of the fog just standing still. Reaching a cloud now allows for the GPS's own slack, as Fogwalk does.

### Fixed
- **A see-through leader (#25):** purple parts of the creatures were cut away as the magenta background. The cutter now keys only the background joined to the sheet's edge and its own colour; the lilac bunny and a dozen others (the dovefox's wings, the graffiti lizard's stripes, the dawn bird) have their colours back.
- **Upside down on a turned map (#24):** companions, clouds with their «?», places and district badges stand upright when the map is turned, and taps on them land again.

<!-- tg
Вожак больше не просвечивает: фиолетовые зверьки (сирень, голубелис и другие) снова целиком в цвете
На повёрнутой карте зверьки и тучки больше не стоят вверх ногами
Если GPS ловит плохо или пропал – на прогулке появится подсказка, а не просто стоящий туман
Шишки есть куда тратить: яйцо из лавки и «подшить» снаряжение; сердечки вожака раздвигают туман шире, а с десятью форма меняется без камня
-->

## [1.4.0] - 2026-12-04

### Added
- **Where am I (#18):** a target button on the map brings it back to you, close enough to see the street, and follows you again.
- **Tasks waiting to be claimed light up (#17):** when a task is done but its cones aren't taken, the Tasks tile on the rest stop glows gold with "to claim: N", the finished cards are framed in gold and the tab gets a dot.
- **Finds can be given (#16):** a companion's page has a Gifts block – one find a day; a find of the taste it loves warms it by a whole heart, any other by half. The journal shows who each find was given to.
- **Swipe through companions (#15):** swipe the picture on a companion's page, or tap the names below it, to go to the next one from the den (or the backpack) – pat them all in turn.

<!-- tg
На карте появилась кнопка «где я» – она возвращает карту к вам.
Выполненные, но не забранные задания теперь подсвечиваются золотом.
Находки можно дарить зверятам – раз в день, любимое греет сильнее.
На странице зверька можно свайпать к следующему, чтобы погладить всех по очереди.
-->

## [1.3.1] - 2026-11-29

### Fixed
- **The village from Google Play sees this app:** Lingvale installed from Google Play is signed with Google's key, and the bridge answered only the one from GitHub, so its house stood with "signed differently". Now both are answered.

<!-- tg
Lingvale из Google Play теперь видит это приложение: раньше дом в деревне стоял с пометкой «собран другим ключом».
-->

## [1.3.0] - 2026-11-25

### Added
- **Twins have a use (#7, #11):** a second one of a kind says which grown forms of its species you don't have yet and what to feed it to grow into one – in the news when it comes and in its card.
- **Let a twin live on the map (#6, #7, #11):** on a walk, a twin can be let go to settle where you stand – 10 cones per stage at once. It shows on the map, and once a week, walking by, it brings a find and 8 cones (16 where the place is to its taste) and gains a heart. It stays yours and in the bestiary; call it home any time.
- **Older leaders part more fog (#13):** the fog clears 25 m around you with a baby leading, 30 m with a teen, 35 m with a grown one.
- **Bottled breeze (#13):** a new thing in the shop, 40 cones – let it out on a walk and for half an hour the fog parts twice as wide.

### Changed
- **«Give a pat» is a real button (#12):** it used to be only a hint – pressing it did nothing. Now it makes the companion jump for joy, and the first pat of the day adds a quarter of a heart.
- On a walk, the breeze and the lure get a row of their own when both are in the backpack, so no button is cut short.

### Fixed
- **Nobody sits on anybody in the den (#14):** companions stand in staggered rows on the floor, the far ones smaller and behind; before, the second row sat in the first one's lap and the back row was drawn over the front.

<!-- tg
Двойников теперь можно отпустить жить на карте: раз в неделю, проходя мимо, получите от него находку и шишки. А в карточке двойника видно, в какую ещё не открытую форму его можно вырастить
Чем старше вожак, тем шире расходится туман, а в лавке появился «Ветерок в бутылке» – полчаса туман тает вдвое шире
Кнопка «Погладить» теперь работает: раз в день добавляет четверть сердечка
Исправлено: в логове зверьки больше не сидят друг на друге
-->

## [1.2.1] - 2026-11-22

### Changed
- **Who wears what (#9):** in a companion's gear list, a piece another companion wears says so – «Shurshik wears it now». Put it on anyway and you're told who goes without it, so nobody is left bare in the frost by accident.

<!-- tg
В снаряжении видно, на ком уже надета вещь, – и если переодеть её на другого спутника, приложение скажет, кто остался без неё
-->

## [1.2.0] - 2026-11-20

### Added
- **Swap a daily task:** one that can't be done today (a walk by the water with no water near) can be traded once for another of a different kind, for 15 cones (#8).
- **The map turns with two fingers**, as in Fogwalk, once they plainly twist; the compass button sets north back up (#3).
- **Totals open up:** in the journal's Totals, the companions and the finds unfold into lists – who walked how far with you, what was found where and when (#4).

### Changed
- **Shadows stand on pavements:** a shadow still appears where it did, but when a way you've walked before passes within 80 m, it stands on it, not inside a fenced school yard (#3).
- **The nose explained:** the leader's first scent says to tap it, and the tap opens the nose; the nose tells what the arrow and the map's find icon mean; the hint about food says plainly that new places feed best (#4).
- **Weak GPS said plainly:** with an accuracy worse than ±35 m the map says that fog and steps don't count until it sharpens (#2).

### Fixed
- The den's picture reaches the bottom on shorter screens; the night sky no longer shows in a stripe under it (#5).

<!-- tg
Дневное задание теперь можно сменить на другое за 15 шишек, а карту – поворачивать двумя пальцами, как в Fogwalk
Тучки встают на тротуары, по которым вы уже ходили, а не во дворы школ
Понятнее про «Нюх» и еду, в «Итогах» раскрываются попутчики и находки, при слабом GPS карта так и пишет
Исправлено: под картинкой логова больше нет фиолетовой полосы
-->

## [1.1.0] - 2026-11-18

### Added
- **Moving with Lingvale:** Lingvale can now gather the backups of all the family's apps into one file and load them on a new phone. Roamling hands it the same file the settings save and loads it back the same way, only when you confirm it in Lingvale. A walk in progress has to be finished first.

<!-- tg
Попутчики переезжают вместе со всей деревней: Lingvale собирает копии всех приложений в один файл и загружает их на новом телефоне.
-->

## [1.0.1] - 2026-11-18

### Added
- **Postcards:** your road so far, the backpack, each companion in its own world, a walk with its route and weather stamp, the bestiary, the weather stamps, the den and the Great Map. Swipe between them and share. The button is in the Journal's banner, on a companion's page and on a walk's page.
- **Moving to another phone:** Settings → Walks → save all the progress to one file (companions, eggs, walks with routes, the fog, finds, cones) and load it on the new phone.

### Fixed
- **Too many eggs in the pockets (5/2):** when the phone delivered a burst of GPS points at once (after the screen was off), each of them could find the pockets free and the same patch new. Points are now taken strictly one by one. Eggs already over the limit simply hatch; new ones come when there is room.
- **Grown companions in Lingvale:** the village showed every grown companion in its species' first form. Now it gets the form each one grew into.

<!-- tg
Попутчики 1.0.1: открытки и перенос на другой телефон.
Открытки – итоги пути, рюкзак, каждый попутчик, прогулка с маршрутом, бестиарий, марки погоды, логово и Большая карта. Кнопка – в Дневнике, на странице попутчика и прогулки.
Весь прогресс можно сохранить в файл и загрузить на новом телефоне: Настройки → Прогулки.
Исправлено: в карманах больше не набирается лишних яиц.
-->

## [1.0.0] - 2026-11-18

First release.

- **70 species, nearly 200 grown forms.** Companions hatch from eggs found in the fog or come by themselves in their weather and hour. A teen grows into the form of what it ate: green, water, stone, height, dusk or sky.
- **Fog over a real map** (GPS handling from Fogwalk): new patches feed five times more than steps; districts, their kind and their sleeping spirit are on the map.
- **The story:** districts as chapters, spirits that wake and seal the Great Map, twelve letters of the First Walker, and the Keeper of the fog.
- **Real weather** from Open-Meteo: the sky over the rest stop, weather stamps, wild companions of rain, fog, snow, heat and rainbows.
- **The nose** to real places from OpenStreetMap, three daily and three weekly tasks, the leader's wish, a backpack for three with eggs in its pockets, the den, a shop with gear and decor.
- **Steps only on walks:** the phone's sensor, plus Health Connect for the walk's window if you turn it on.
- An onboarding you can play: wipe the fog with a finger and watch a spirit wake; short hints on every screen.
- Light and dark themes, Russian and English. Lingvale bridge.

<!-- tg
Новое приложение – «Попутчики»: ходилка с питомцами.
Вы гуляете по городу – туман на карте тает, а маленькие попутчики растут. 70 видов, и каждый вырастает по-своему: смотря где вы гуляли – в парке, у воды, по дворам, ночью или под дождём.
Есть сюжет: районы просыпаются, а на тропах находятся письма того, кто укрыл город туманом.
-->
