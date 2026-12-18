# Slate Visuals (Minecraft 1.21.11 · Fabric)

Минималистичная база клиентских визуалов под **Minecraft 1.21.11** (Fabric Loader `0.18.1`, Fabric API `0.139.4+1.21.11`, официальные маппинги Mojang, Java 21).

## Что уже заложено
- **GUI в духе HappyVisual, но спокойнее:**
  - `LMB` — вкл/выкл модуль
  - `RMB` — раскрыть настройки прямо под модулем
  - `MMB` — задать бинд (`Esc`/`Delete` сбросить)
  - Ввод текста — живой поиск (`Tab` раскрывает настройки первого найденного модуля)
  - `Ctrl + Wheel` — плавный зум интерфейса
  - Кнопка справа внизу — переключение спокойных тем (`Graphite`, `Moss`, `Warm`)
- **Оптимизация:**
  - `ParticlePool` — примитивные массивы (`float[]`/`int[]`) вместо `new Vec3d()` и `Iterator` каждый кадр.
  - Индексные циклы в `ModuleManager`, никаких `Stream` в рендер-лупе.
  - `AnimUtil.damp` — независимое от FPS экспоненциальное сглаживание без дёрганий и bounce-пружин.
  - Никакого полноэкранного Gaussian-блюра — лёгкий scrim и чёткие `1px` границы.
- **Стартовые модули:** `Target HUD`, `Hit Particles`, `Jump Circles`, `Swing`.

## Запуск
1. Открой папку в IntelliJ IDEA (нужен JDK 21).
2. Дай Gradle скачать зависимости (используется `net.fabricmc.fabric-loom-remap` для 1.21.11).
3. Запусти конфигурацию `runClient`.
4. В игре нажми `Right Shift` (можно перебиндить в настройках управления).

> Примечание: в 1.21.11 Fabric API вернул `WorldRenderEvents` с разделением extract/render — к нему удобно подключать батч-отрисовку из `HitParticlesModule.pool` и `JumpCirclesModule.rings`, чтобы рисовать все частицы и кольца за один draw call.

---
### 👥 Контрибьюторы

<table>
  <tr>
    <td align="center">
      <a href="https://github.com">
        <img src="https://github.com" width="80px;" alt="NIKOLA1488"/><br />
        <sub><b>NIKOLA1488</b></sub>
      </a><br />
      <sub>Разработчик</sub>
    </td>
    <td align="center">
      <a href="https://github.com">
        <img src="https://githubusercontent.com" width="80px;" alt="Gemini Code Assist"/><br />
        <sub><b>Gemini Code Assist</b></sub>
      </a><br />
      <sub>AI Ассистент</sub>
    </td>
  </tr>
</table>

