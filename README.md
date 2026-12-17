<div align="center">

<img src="src/main/resources/assets/blizzard/textures/preview/logo.png" alt="SnowBlizzard" width="820">

<img src="src/main/resources/assets/blizzard/textures/preview/icon.png" alt="SnowBlizzard" width="96">

# SnowBlizzard

**Четвёртое состояние погоды для Minecraft 1.12.2 · A fourth weather state for Minecraft 1.12.2**

![Minecraft](https://img.shields.io/badge/Minecraft-1.12.2-3fb950?style=flat-square)
![Forge](https://img.shields.io/badge/Forge-1.12.2-orange?style=flat-square)
![Version](https://img.shields.io/badge/version-1.3.0-4a90d9?style=flat-square)
![License](https://img.shields.io/badge/license-PolyForm%20Shield%201.0.0-8a2be2?style=flat-square)

[English](#english) · [Русский](#русский)

</div>

---

## English

**SnowBlizzard** adds a real fourth weather state to Minecraft 1.12.2 — `blizzard`. It is not a client-side trick: the state lives in the world save next to rain and thunder, is patched into `WorldInfo`/`World`/`WorldServer`/`WorldClient` by a CoreMod (ASM) and is synced to every client, so the storm is the same for everyone on the server.

### Features

- **Fourth weather state** — `blizzard` is stored in `level.dat`, survives restarts and is queried through the normal weather API; `/weather status` shows the raw state.
- **Cold instead of just damage** — exposure is checked by a railcast to the sky: under the open sky the cold meter fills, in shelter or near heat it drains. In water it fills several times faster.
- **Frost on the HUD** — cold is drawn over the vanilla hearts, so you see how close you are to freezing without opening any GUI.
- **Procedural snowdrifts** — during a storm snow accumulates in three octaves of value noise, so drifts form real ridges instead of flat layers; maximum steepness is configurable.
- **Freezing water** — surface water near players turns to ice while the blizzard lasts.
- **Snow and ice at chunk load** — snow cover and ice are placed as chunks generate, with an option to disable vanilla melt-from-light.
- **Visuals driven by the server** — fog, sky colour, snowfall density and wind sound follow the blizzard strength; the server pushes these settings to clients, and `/blizzard reload` re-syncs them live.
- **Thermo tea packs I–V** — forged on a vanilla anvil, carry an exact cold-protection percentage in NBT and show it in the tooltip; `/blizzard plate <percent> [player]` gives an operator-made pack with any value.
- **Everything is configurable** — cold rates, heat sources, blizzard damage, visuals, world generation, accumulation and thermo packs each have their own config category.

### Survival guide

1. Build a shelter — blocks around you is the difference between freezing and not.
2. Keep a heat source close, or carry a thermo tea pack before you leave the base.
3. Watch the hearts: frost creeping over them means the cold meter is filling.
4. Do not swim during a blizzard — water multiplies the cold gain and adds damage over time.
5. Wait it out: the storm has a limited duration and its strength fades smoothly.

### Commands

| Command | What it does | Permission |
| --- | --- | --- |
| `/weather clear\|rain\|thunder\|blizzard [duration]` | Sets weather for `duration` ticks (default `6000`, Overworld only). Switching away from a blizzard fades it out smoothly instead of cutting it. | 2 |
| `/weather status` | Prints the current state: blizzard flag, time left, strength, vanilla rain/thunder and the raw `WorldInfo` fields. | 2 |
| `/blizzard reload` | Re-reads `config/blizzard.cfg` and pushes visual settings to all players. Anvil recipes are rebuilt only on restart. | 2 |
| `/blizzard plate <percent> [player]` | Gives a thermo tea pack with an exact protection value from `0` to `100`. | 2 |

### Configuration

File: `config/blizzard.cfg`. Categories (names are bilingual, comments are in Russian):

| Category | Contents |
| --- | --- |
| Cold / Холод | cold gain and drain per tick, water multiplier, damage interval |
| Heat / Тепло | heat sources and their strength |
| Blizzard / Метель | storm state and storm damage |
| Visual / Визуал | fog, sky, snowflakes — client options forced by the server |
| Snow / Снег | snow cover and ice placement at chunk load, melt-from-light toggle |
| Accumulation / Накопление снега | drift shape (noise scale, seed, max neighbour difference), water freezing |
| Thermoplate / Термопластина | tea pack tiers, anvil rules and crafting recipes |

### How it works

A CoreMod (`com.blizzard.asm`, `IFMLLoadingPlugin`) transforms four vanilla classes at load time: `WorldInfo` gets the blizzard flag, remaining time and strength (written to NBT together with the world), `World`/`WorldServer`/`WorldClient` expose them through methods. Player cold is a Forge capability, exposure comes from a sky railcast, and the visual state travels over the mod's own packets, so a dedicated server stays authoritative. The same transformer patches vanilla `CommandWeather`, so `/weather` (including the mod's `blizzard` and `status` sub-commands) also works on hybrid cores like CatServer/Mohist, where player commands bypass Forge command registration.

### Installation

1. Install Minecraft Forge for **1.12.2**.
2. Drop `SnowBlizzard-1.3.0.jar` into the `mods` folder — on the client **and** on the server.
3. Launch the game; the config appears as `config/blizzard.cfg`.

### Building from source

The project uses RetroFuturaGradle (GregTechCEu Buildscripts) with modern Java syntax via Jabel, so a **JDK 17** is required.

```
gradlew build        # Windows
./gradlew build      # Linux / macOS
```

The jar lands in `build/libs/SnowBlizzard-<version>.jar`.

### Compatibility

- Requires Forge for 1.12.2 on both sides; there is no client-only or server-only mode.
- The mod is a CoreMod: it patches vanilla weather classes, so another weather/season CoreMod may conflict.
- Weather state is world data — back up `level.dat` before testing heavy config changes.

### License

Source-available under **PolyForm Shield 1.0.0** — free to use, study, modify and ship in modpacks, but not to build a competing product. See [LICENSE](LICENSE).

---

## Русский

**SnowBlizzard** добавляет в Minecraft 1.12.2 настоящее четвёртое состояние погоды — `blizzard` (метель). Это не эффект на клиенте: состояние живёт в сохранении мира рядом с дождём и грозой, прописывается в `WorldInfo`/`World`/`WorldServer`/`WorldClient` CoreMod'ом (ASM) и синхронизируется всем игрокам, поэтому на сервере метель одинаковая у всех.

### Возможности

- **Четвёртое состояние погоды** — `blizzard` хранится в `level.dat`, переживает перезапуск и читается через обычный weather-API; `/weather status` показывает состояние как есть.
- **Холод вместо простого урона** — открытость проверяется рейкастом до неба: под открытым небом шкала холода заполняется, в укрытии и у тепла — спадает. В воде копится в несколько раз быстрее.
- **Изморозь на HUD** — холод рисуется поверх ванильных сердечек, так что видно, насколько ты близок к обморожению, без открытия интерфейсов.
- **Процедурные сугробы** — во время метели снег накапливается тремя октавами value-шума, поэтому получаются настоящие гряды, а не ровные слои; максимальная крутизна настраивается.
- **Замерзающая вода** — поверхностная вода рядом с игроками превращается в лёд, пока идёт метель.
- **Снег и лёд при прогрузке чанков** — снежный покров и лёд ставятся при генерации, есть переключатель ванильного таяния от света.
- **Визуал от сервера** — туман, цвет неба, плотность снежинок и звук ветра зависят от силы метели; сервер принудительно рассылает эти настройки клиентам, а `/blizzard reload` пересылает их на лету.
- **Термочайные пакеты I–V** — куются на ванильной наковальне, хранят точный процент защиты от холода в NBT и показывают его в подсказке; `/blizzard plate <процент> [игрок]` выдаёт пакет с любым значением.
- **Всё настраивается** — скорость холода, источники тепла, урон метели, визуал, генерация, накопление и термопластина в отдельных категориях конфига.

### Как выживать

1. Построй укрытие — блоки вокруг решают, замёрзнешь ты или нет.
2. Держи рядом источник тепла или возьми термочайный пакет перед выходом из базы.
3. Следи за сердечками: изморозь на них — шкала холода заполняется.
4. Не плавай в метель — вода умножает набор холода и добавляет периодический урон.
5. Пережди: у метели ограниченная длительность, и сила плавно затухает.

### Команды

| Команда | Что делает | Права |
| --- | --- | --- |
| `/weather clear\|rain\|thunder\|blizzard [длительность]` | Ставит погоду на `длительность` тиков (по умолчанию `6000`, только Overworld). Уход от метели — плавное затухание, а не мгновенный сброс. | 2 |
| `/weather status` | Печатает состояние: флаг метели, остаток времени, сила, ванильные дождь/гроза и «сырые» поля `WorldInfo`. | 2 |
| `/blizzard reload` | Перечитывает `config/blizzard.cfg` и рассылает визуальные настройки всем игрокам. Рецепты наковальни пересобираются только при перезапуске. | 2 |
| `/blizzard plate <процент> [игрок]` | Выдаёт термочайный пакет с точной защитой от `0` до `100`. | 2 |

### Конфиг

Файл: `config/blizzard.cfg`. Категории (названия двуязычные, комментарии на русском):

| Категория | Содержимое |
| --- | --- |
| Холод (Cold) | набор и убывание холода за тик, множитель в воде, интервал урона |
| Тепло (Heat) | источники тепла и их сила |
| Метель (Blizzard) | состояние метели и урон от неё |
| Визуал (Visual) | туман, небо, снежинки — клиентские настройки, которые задаёт сервер |
| Снег (Snow) | снежный покров и лёд при прогрузке чанков, отключение таяния от света |
| Накопление снега (Accumulation) | форма сугробов (масштаб и сид шума, макс. перепад), заморозка воды |
| Термопластина (Thermoplate) | уровни пакетов, правила наковальни и рецепты |

### Как это устроено

CoreMod (`com.blizzard.asm`, `IFMLLoadingPlugin`) трансформирует четыре ванильных класса при загрузке: в `WorldInfo` появляются флаг метели, остаток времени и сила (пишутся в NBT вместе с миром), `World`/`WorldServer`/`WorldClient` отдают их через методы. Холод игрока — Forge-capability, открытость считается рейкастом до неба, а визуальное состояние ходит собственными пакетами мода, так что выделенный сервер остаётся главным. Тот же трансформер патчит ванильный `CommandWeather`, поэтому `/weather` (включая подкоманды мода `blizzard` и `status`) работает и на гибридных ядрах вроде CatServer/Mohist, где команды игрока идут в обход Forge-регистрации.

### Установка

1. Поставь Minecraft Forge для **1.12.2**.
2. Положи `SnowBlizzard-1.3.0.jar` в папку `mods` — и на клиент, **и** на сервер.
3. Запусти игру; конфиг появится как `config/blizzard.cfg`.

### Сборка из исходников

Проект на RetroFuturaGradle (шаблон GregTechCEu Buildscripts) с современным синтаксисом Java через Jabel, поэтому нужен **JDK 17**.

```
gradlew build        # Windows
./gradlew build      # Linux / macOS
```

Готовый jar появится в `build/libs/SnowBlizzard-<версия>.jar`.

### Совместимость

- Нужен Forge 1.12.2 на обеих сторонах; режима «только клиент» или «только сервер» нет.
- Мод — CoreMod: патчит ванильные классы погоды, поэтому с другим CoreMod'ом про погоду или сезоны может конфликтовать.
- Состояние погоды — это данные мира: перед экспериментами с конфигом сделай бэкап `level.dat`.

### Лицензия

Исходники открыты по **PolyForm Shield 1.0.0**: можно использовать, изучать, изменять и класть в сборки, но нельзя строить на них конкурирующий продукт. Текст — в файле [LICENSE](LICENSE).

---

<div align="center">

**SnowBlizzard** · автор / by **Seferlian** · [github.com/seferlian/blizzard](https://github.com/seferlian/blizzard)

</div>

