# Uncomplicated FPV

## [EN]

**Uncomplicated FPV** expands [Superb Warfare](https://www.curseforge.com/minecraft/mc-mods/superb-warfare) with controllable combat drones, reconnaissance UAVs, electronic warfare systems, and the Shahed-136 loitering munition.

The mod is built around a more believable radio connection system. Signal quality depends not only on distance, but also on terrain, buildings, materials, interference, and electronic warfare. As the connection becomes weaker, the video feed degrades, controls become less reliable, and the drone may eventually lose contact completely.

## Key Features

### FPV Drone

A fast first-person combat drone controlled through the Superb Warfare monitor.

- Dedicated FPV interface with speed, altitude, distance, direction, and signal strength.
- Video and audio interference that becomes stronger as the signal worsens.
- Support for several Superb Warfare payloads:
  - standard RPG rocket;
  - thermobaric RPG rocket;
  - mortar shell.
- Payload activation through the Superb Warfare `Fire` control.
- Loss of control when the radio connection is completely interrupted.
- Payload detonation on impact, or a smaller crash explosion when no payload is installed.

### Mavic Reconnaissance Drone

Two versions of the Mavic are available:

- **Reconnaissance Mavic** for observation only.
- **Drop Mavic** with support for compatible payloads.

The drop version can carry up to two RGO grenades and release them using the `Fire` control.

Both versions use a digital flight interface with:

- signal quality;
- altitude and speed;
- distance from the operator;
- camera zoom;
- general flight information.

When communication is lost, the drone enters an uncontrolled fall.

### Realistic Radio Signal

The radio system takes more than simple distance into account.

Signal quality is affected by:

- blocks and buildings between the operator and the drone;
- different levels of signal absorption for different materials;
- the Fresnel zone;
- simplified signal bending around obstacles;
- stationary electronic warfare systems;
- the active electronic warfare backpack from Warborn Renewed, when installed.

A weak connection causes visual and audio interference. A complete signal loss disconnects the monitor and sends the drone into emergency behavior.

### Electronic Warfare

The mod adds large and small electronic warfare installations that weaken drone signals inside their area.

Controls:

- **Right Click:** Turn the installed system on or off.
- **Shift + Right Click:** Dismantle it and return the item.
- `/rebviz`: Toggle the debug display of interference zones.
- `/rebviz on`
- `/rebviz off`

The size and strength of each interference zone can be configured by the server.

### Shahed-136

The Shahed-136 is an autonomous loitering munition that flies toward a selected target without direct player control.

Launch procedure:

1. Place the Shahed-136 on a block.
2. Bind a tactical radio by right-clicking the aircraft.
3. Right-click with the radio in the air to open the control screen.
4. Select target coordinates, speed, and flight altitude.
5. Optionally enable maneuvering.
6. Press **Launch**.

Target coordinates can be entered manually, copied from the player's position, or selected from the point the player is looking at.

After launch, the aircraft follows the selected route and explodes on impact.

### Flexible Drone Loadouts

FPV and Mavic drones can be equipped directly in the world.

- Place the drone on a suitable surface.
- Connect through the Superb Warfare monitor.
- Charge it with a Forge Energy-compatible item when required.
- Install a supported payload by interacting with the drone.
- Use `Fire` to activate or release the payload.
- Use **Shift + Right Click** with an empty hand to dismantle the drone and recover its installed payload.

Unsupported payloads are rejected and the player receives a warning.

### Server-Friendly Configuration

Server owners can adjust:

- FPV and Mavic operating range;
- signal interference strength and appearance;
- obstacle and material influence;
- signal recalculation and smoothing;
- electronic warfare zone size and power;
- Shahed-136 speed, altitude, range, damage, and explosion radius.

This allows the mod to be adapted for casual survival, military roleplay, large PvP events, or more demanding tactical gameplay.

## Requirements

| Component | Supported version        |
| --- |--------------------------|
| Minecraft | 1.20.1                   |
| Forge | 47.x                     |
| Superb Warfare | 0.8.8-0.8.9.1              |
| Kotlin for Forge | 4.x                      |
| GeckoLib | 4.x                      |
| Curios API | Minecraft 1.20.1 version |

The mod must be installed on both the client and the server.

Integration with the electronic warfare backpack activates automatically when **Warborn Renewed** is installed.

## Localization

Supported languages:

- English;
- Russian;
- Simplified Chinese.

---

## [RU]

**Uncomplicated FPV** расширяет [Superb Warfare](https://www.curseforge.com/minecraft/mc-mods/superb-warfare) управляемыми боевыми дронами, разведывательными БПЛА, средствами радиоэлектронной борьбы и барражирующим боеприпасом Shahed-136.

Главная особенность мода - более правдоподобная радиосвязь. Качество сигнала зависит не только от расстояния, но и от рельефа, зданий, материалов, препятствий и работы РЭБ. По мере ухудшения связи изображение покрывается помехами, управление становится нестабильным, а при полном обрыве дрон теряет контакт с оператором.

## Ключевые особенности

### FPV-дрон

Быстрый ударный дрон с управлением от первого лица через монитор Superb Warfare.

- Отдельный FPV-интерфейс со скоростью, высотой, расстоянием, направлением и уровнем сигнала.
- Видео- и звуковые помехи, усиливающиеся при ухудшении связи.
- Поддержка нескольких подвесов Superb Warfare:
  - стандартная ракета РПГ;
  - термобарическая ракета РПГ;
  - миномётная мина.
- Активация подвеса через кнопку `Fire` из настроек Superb Warfare.
- Потеря управления при полном обрыве радиосвязи.
- Детонация подвеса при столкновении или небольшой аварийный взрыв без подвеса.

### Разведывательный Mavic

В моде доступны две версии Mavic:

- **Разведывательный Mavic** без боевого подвеса.
- **Mavic со сбросом**, поддерживающий совместимые боеприпасы.

Версия со сбросом может нести до двух гранат РГО и сбрасывать их через кнопку `Fire`.

Обе версии используют цифровой интерфейс с отображением:

- качества сигнала;
- высоты и скорости;
- расстояния до оператора;
- масштаба камеры;
- основных параметров полёта.

При полной потере связи дрон переходит в неуправляемое падение.

### Реалистичная радиосвязь

Система сигнала учитывает не только прямое расстояние.

На качество связи влияют:

- блоки и здания между оператором и дроном;
- разное поглощение сигнала материалами;
- зона Френеля;
- упрощённое огибание препятствий;
- стационарные установки РЭБ;
- активный РЭБ-рюкзак из Warborn Renewed, если мод установлен.

Слабый сигнал вызывает визуальные и звуковые помехи. При полном обрыве монитор отключается, а дрон переходит в аварийный режим.

### Радиоэлектронная борьба

Добавлены большие и малые установки РЭБ, которые ухудшают связь дронов внутри своей зоны действия.

Управление:

- **ПКМ:** Включить или выключить установленную РЭБ.
- **Shift + ПКМ:** Демонтировать установку и вернуть предмет.
- `/rebviz`: Переключить отображение зон помех.
- `/rebviz on`
- `/rebviz off`

Размер и мощность зон задаются в серверном конфиге.

### Shahed-136

Shahed-136 — автономный барражирующий боеприпас, который самостоятельно летит к выбранной цели.

Порядок запуска:

1. Установите Shahed-136 на блок.
2. Привяжите тактическую рацию, нажав ПКМ по аппарату.
3. Нажмите ПКМ рацией в воздух, чтобы открыть экран управления.
4. Укажите координаты цели, скорость и высоту полёта.
5. При необходимости включите маневрирование.
6. Нажмите **«Запуск»**.

Координаты можно ввести вручную, взять из позиции игрока или определить по точке взгляда.

После запуска аппарат самостоятельно следует к цели и взрывается при столкновении.

### Удобная установка подвесов

FPV и Mavic можно снаряжать прямо в мире.

- Установите дрон на подходящую поверхность.
- Подключитесь к нему через монитор Superb Warfare.
- При необходимости зарядите дрон предметом с поддержкой Forge Energy.
- Установите совместимый подвес взаимодействием с дроном.
- Используйте `Fire` для активации или сброса боеприпаса.
- Нажмите **Shift + ПКМ** пустой рукой, чтобы демонтировать дрон и вернуть установленный подвес.

Несовместимый боеприпас не будет установлен, а игрок получит предупреждение.

### Гибкая настройка сервера

Владельцы серверов могут изменять:

- дальность работы FPV и Mavic;
- интенсивность и внешний вид помех;
- влияние препятствий и материалов;
- частоту пересчёта и сглаживание сигнала;
- размер и мощность зон РЭБ;
- скорость, высоту, дальность, урон и радиус взрыва Shahed-136.

Благодаря этому мод подходит как для обычного выживания, так и для военных сборок, крупных PvP-ивентов и более серьёзного тактического геймплея.

## Требования

| Компонент | Поддерживаемая версия |
| --- | --- |
| Minecraft | 1.20.1 |
| Forge | 47.x |
| Superb Warfare | 0.8.8–0.8.9.1 |
| Kotlin for Forge | 4.x |
| GeckoLib | 4.x |
| Curios API | Версия для Minecraft 1.20.1 |

Мод должен быть установлен и на клиенте, и на сервере.

Интеграция с РЭБ-рюкзаком включается автоматически при наличии **Warborn Renewed**.

## Локализация

Поддерживаются:

- английский;
- русский;
- упрощённый китайский.
