# Slate Visuals

Лёгкий клиентский PvP-мод с визуалами для **Minecraft 1.21.11 (Fabric)**, вдохновлённый HappyVisual. Включает Dynamic Island с поддержкой Spotify, крутящийся нож-бабочку в стиле CS, 14 модулей и 6 тёмных тем оформления.


<a href="https://www.donationalerts.com/r/chochoch">
  <img src="https://img.shields.io/badge/%D0%9A%D1%83%D0%BF%D0%B8%D1%82%D1%8C%20%D0%BC%D0%BD%D0%B5%20%D0%BA%D0%BE%D1%84%D0%B5-F57507?style=for-the-badge&logo=buymeacoffee&logoColor=white" alt="Купить мне кофе" />
</a>

[https://www.donationalerts.com/r/chochoch](https://www.donationalerts.com/r/chochoch)





---

## 🇷🇺 Русский

### Что нового в v0.3.0
- **Новое меню** в стиле HappyVisual: 2 колонки карточек, левый сайдбар с поиском, 4 категории (`Interface`, `Helper`, `Visuals`, `Other`) и переключатель тем внизу.
- **HUDIsland (Dynamic Island)** — компактная плашка сверху по центру: `SlateVisuals · Server/Local · FPS · BPS · ♪ Spotify`. На Windows читает текущий трек из десктопного Spotify (индикатор становится зелёным `#1DB954`, когда играет музыка).
- **Butterfly Knife** — анимированный нож-бабочка из CS в правом нижнем углу от первого лица:
  - непрерывное вращение (`Auto`, включено по умолчанию) или режим `Inspect`;
  - полный осмотр/прокрут по клавише **`G`** и флип при ударе (**ЛКМ**);
  - настройка скорости вращения, масштаба и опция `Sword Only`;
  - 4 скина: `Doppler`, `Fade`, `Crimson`, `Steel`.
- **AutoSprint** — автоматический спринт при движении вперёд.
- **HUDTotems** — счётчик тотемов бессмертия в инвентаре (включая левую руку без двойного подсчёта).
- Совместимость с **Minecraft 1.21.11 (Mojang mappings)** и **Gradle 9.2.1** (Loom `1.14-SNAPSHOT`).

### Модули (14)

| Категория | Модуль | Описание | По умолчанию |
| --- | --- | --- | :---: |
| **Interface** | `HUDIsland` | Dynamic Island: сервер/локал, FPS, BPS, Spotify | ON |
| **Interface** | `Watermark` | Плавающая плашка Slate с FPS и ником | ON |
| **Interface** | `Target HUD` | Компактная карточка цели под прицелом | ON |
| **Interface** | `ArrayList` | Список активных модулей в правом верхнем углу | ON |
| **Interface** | `Keystrokes` | Анимированные клавиши WASD, Space, ЛКМ/ПКМ | OFF |
| **Interface** | `Coordinates` | Координаты XYZ и направление взгляда | OFF |
| **Interface** | `Armor HUD` | Прочность надетой брони | OFF |
| **Interface** | `HUDTotems` | Общее количество тотемов бессмертия | OFF |
| **Helper** | `AutoSprint` | Автоматический спринт при движении вперёд | ON |
| **Visuals** | `Butterfly Knife` | Крутящийся нож-бабочка CS (`G` — осмотр) | ON |
| **Visuals** | `Hit Particles` | Частицы при ударе (zero-allocation пул) | ON |
| **Visuals** | `Jump Circles` | Кольцо на земле при прыжке | ON |
| **Visuals** | `Crosshair` | Минималистичный PvP-прицел в цвете темы | OFF |
| **Other** | `Swing` | Пресеты анимации взмаха от первого лица | OFF |

### Управление
- **`Right Shift`** — открыть / закрыть меню Slate Visuals
- **`G`** — полный осмотр и прокрут ножа-бабочки
- **ЛКМ** по карточке — включить / выключить модуль
- **ПКМ** по карточке — раскрыть настройки модуля
- **СКМ** по карточке — назначить клавишу (бинд)
- **Колесо мыши** — прокрутка списка модулей
- **`Ctrl + Колесо`** — масштаб меню

### Темы оформления (6)
`Cyan` (по умолчанию) · `Graphite` · `Moss` · `Violet` · `Crimson` · `Warm`

### Установка
1. Установите **Minecraft 1.21.11** и **Fabric Loader `0.18.1+`**.
2. Установите **Fabric API** для `1.21.11` (например, `0.139.4+1.21.11` или новее).
3. Скачайте `slatevisuals-0.3.0.jar` из раздела [Releases](https://www.google.com/search?q=https%3A%2F%2Fgithub.com%2FNIKOLA1488%2FSlateVisuals%2Freleases) и поместите в папку `.minecraft/mods/`.
   - Если используете **Slate Launcher**, `Fabric API` подтягивается автоматически при запуске.

### Сборка через GitHub Actions
В репозитории настроен workflow `.github/workflows/build.yml` (Java 21 + Gradle `9.2.1`, с SHA-256-совместимым `git clone`).
- При пуше в ветку собирается артефакт с `.jar`.
- При пуше тега вида `v*` (например, `v0.3.0`) автоматически публикуется GitHub Release с готовым `.jar`.

---

## 🇬🇧 English

Lightweight client-side PvP visuals mod for **Minecraft 1.21.11 (Fabric)** inspired by HappyVisual. Features a Dynamic Island with Windows Spotify integration, a continuously spinning CS-style Butterfly Knife, 14 modules, and 6 dark themes.

### Highlights in v0.3.0
- **Redesigned 2-column GUI** with live search, 4 categories (`Interface`, `Helper`, `Visuals`, `Other`), inline settings drawers, and a bottom theme switcher.
- **HUDIsland (Dynamic Island)** at the top-center showing `SlateVisuals · Server/Local · FPS · BPS · ♪ Spotify`. On Windows, it reads the desktop Spotify window title in the background (the indicator turns `#1DB954` green while playing).
- **Butterfly Knife** — animated CS balisong in the bottom-right first-person view with continuous `Auto` spin (default) or `Inspect` mode, **`G`** inspect/spin, LMB flip burst, spin speed/scale settings, `Sword Only` toggle, and 4 skins (`Doppler`, `Fade`, `Crimson`, `Steel`).
- **AutoSprint** — automatic sprinting while moving forward.
- **HUDTotems** — total Totems of Undying counter (including offhand without double-counting).
- Updated for **Minecraft 1.21.11** input events (`MouseButtonEvent`, `KeyEvent`, `CharacterEvent`) and **Gradle 9.2.1** (Fabric Loom `1.14-SNAPSHOT`).

### Installation
1. Install **Minecraft 1.21.11**, **Fabric Loader `0.18.1+`**, and **Fabric API** (`0.139.4+1.21.11` or newer).
2. Download `slatevisuals-0.3.0.jar` from [Releases](https://www.google.com/search?q=https%3A%2F%2Fgithub.com%2FNIKOLA1488%2FSlateVisuals%2Freleases) and drop it into `.minecraft/mods/`.

### Controls
- **`Right Shift`** — open / close the GUI
- **`G`** — Butterfly Knife inspect / spin
- **LMB / RMB / MMB** on a module card — toggle / settings / bind key
- **Scroll** — scroll module list · **`Ctrl + Scroll`** — scale GUI

### Themes
`Cyan` (default) · `Graphite` · `Moss` · `Violet` · `Crimson` · `Warm`

### Building
Build automatically via **GitHub Actions** (Java 21 + Gradle `9.2.1`). Pushing a `v*` tag (e.g., `v0.3.0`) publishes a GitHub Release with the compiled `.jar`.

---

## License
Distributed under the **MIT License**.
