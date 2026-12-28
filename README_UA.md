# Sweet Potato Cat / Cat Munch (NeoForge 1.21.1) — v2.0.0

Порт твого Bedrock-аддона **`SweetPotatoCat.mcaddon`** (автор оригінальних асетів — `hanNajib`) на базу проєкту **Cat Munch** під **Minecraft 1.21.1 NeoForge**!

## Що перенесено з `SweetPotatoCat.mcaddon`
- **Справжня мем-анімація кота (`kucingcilembu_sheet.png`)** — усі **110 кадрів** (сітка `10×11`) із частотою **30 FPS** і тривалістю **3.7 секунди (74 тіки)**.
  - Підчищено chroma-key зелений фон (`alpha <= 1` → прозорий чорний) і виконано масштабування кожного кадру окремо в premultiplied alpha до `1920×3113` RGBA (`192×283` на кадр), щоб не було зеленої обводки, протікання між кадрами й проблем на відеокартах із лімітом `4096px`.
- **Оригінальні 16×16 текстури**:
  - сирий батат (`raw_ubi_cilembu.png` → `sweet_potato.png`)
  - печений батат (`ubi_cilembu.png` → `cooked_sweet_potato.png`)
  - 4 стадії куща батату (`ubi_cilembu_stage_0..3.png` → `sweet_potatoes_stage0..3.png`)
- **Іконка мода (`icon.png`)** із `pack_icon.png` (352×352).
- **Точні параметри геймплею**:
  - сирий батат: голод `1`, насичення `0.3`, садиться на ріллю (`farmland`), дає `1` при ламанні недостиглого і `2–4` при достиглому (+ бонус Fortune).
  - печений батат: голод `6`, насичення `0.6`, можна їсти завжди (`alwaysEdible()`), готується у печі, коптильні та на багатті (звичайному й душ).
  - висота хитбоксу куща: `4, 7, 10, 13` пікселів за стадіями `0..3`.
  - кіт не отримує шкоди під час 3.7-секундної анімації (як `damage_sensor` у Bedrock).

## Що покращено для Java Edition (NeoForge)
- **Не видаляє і не переспавнює кота** (на відміну від Bedrock-скрипта): поверх реальної сутності `Cat` малюється білборд-спрайт, тож гарантовано зберігаються окрас, господар, колір нашийника, ім'я, вік, здоров'я і безпечне вивантаження чанків.
- **Звуки та ефекти** (у самому `.mcaddon` аудіофайлів не було): ванільне муркотіння, хрускіт (`GENERIC_EAT` / `CAT_EAT`), крихти печеного батату, сердечка і `+4 HP` наприкінці.
- **Шанс дропу у Виживанні**: 8% із трави та папороті (щоб батат легко знаходився без креативу).

---

## Як скомпілювати готовий `.jar` для Minecraft 1.21.1 NeoForge

1. Встанови **JDK 21** (наприклад, Adoptium Temurin 21) і **Gradle 8.10+** — або просто відкрий розпаковану папку `CatMunch-SweetPotatoCat-NeoForge-1.21.1` в **IntelliJ IDEA** (вона сама підтягне Gradle і JDK 21).
2. Відкрий термінал у папці проєкту і виконай:
   ```bash
   gradle build
   ```
   *(В IntelliJ IDEA: панель **Gradle** → `Tasks` → `build` → **`build`**)*
3. Готовий файл з'явиться тут:
   ```
   build/libs/catmunch-2.0.0.jar
   ```
4. Скопіюй `catmunch-2.0.0.jar` у `.minecraft/mods/` і запускай **Minecraft 1.21.1 з NeoForge (21.1.x)**.

> **Тест без копіювання**: `gradle runClient`

---

## Як додати власний мем-звук (за бажанням)
1. Поклади свій `.ogg` (mono, Vorbis) у `src/main/resources/assets/catmunch/sounds/cat_munch.ogg`.
2. У `src/main/java/com/example/catmunch/event/MunchStateManager.java` зміни:
   ```java
   private static final boolean USE_CUSTOM_OGG_SOUND = true;
   ```
3. Перезбери проєкт (`gradle build`).

---

## Примітка
В `gradle.properties` вказано `neo_version=21.1.72` (стабільна гілка NeoForge 21.1.x для Minecraft 1.21.1). За потреби можна змінити на новішу `21.1.x` із `neoforged.net`.
