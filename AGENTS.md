# MelTiVi: правила для агента

## Проект
- Android IPTV-плеер MelTiVi: Kotlin, Jetpack Compose (Material 3), Room, Coil, Media-плеер.
- Репозиторий Mel13-79/MelTiVi- (с дефисом на конце), отдельный от TiViport.
- Рабочая ветка: my-changes. В main не сливать без прямого слова пользователя.
- Версия приложения в app/build.gradle.kts (versionCode, versionName).

## Структура
- Код: app/src/main/java/com/example/ (ui: screens, components, theme, viewmodel; data: local, network, parser, repository; player).
- Цвета только в ui/theme/Color.kt (названия WarmOrange и т.п. исторические, значения бирюзовые). Фон: ui/theme/Backdrop.kt.
- Шрифт: res/font/futura_round.ttf (Futura Round, пробел в файле исправлен).

## Среда
- Android SDK нет. Локально ничего не собираем и не запускаем.
- Сборка: GitHub Actions, workflow Build APK, запускает пользователь вручную на сайте (ветка my-changes). Результат: app-debug.
- Пользователь работает с телефона, Termux, оболочка fish. Команды давать по одной, каждую начинать с clear; и писать в отдельном блоке.

## Порядок работы
1. Сначала диагностика: читать код (grep, sed -n), любое предположение называть догадкой и проверять.
2. Идти по цепочке данных: экран, ViewModel, репозиторий, DAO. Использовать уже существующие методы.
3. Правки маленьким Python-скриптом с assert: каждый фрагмент должен найтись ровно один раз, иначе ничего не писать. Менять только нужные файлы, без улучшений заодно.
4. После правки: git diff --stat, сверить файлы и число строк с ожидаемым.
5. Коммит и пуш только в my-changes.
6. Задача закрыта только после подтверждения пользователем на устройстве (телефон, ТВ-бокс).

## Запрещено
- Трогать *.keystore, keystore-base64.txt, .env*, любые секреты и .github/workflows без просьбы.
- Коммитить ключи; делать git add . без проверки git status.
- Пушить в main, удалять ветки, делать force push.
- Менять версию приложения без просьбы (поднимается только перед важной сборкой).
- Переписывать файлы целиком и добавлять библиотеки без согласования.

## Скиллы проекта
В .agents/skills/ установлены Agent Skills (autoskills). Перед задачей по теме — прочитай SKILL.md соответствующего скилла:
- android-kotlin-core — идиомы Kotlin, nullability, sealed/data-классы
- android-compose-foundations — Compose: layouts, modifiers, темизация
- android-architecture-clean — слоистая архитектура (UI/Domain/Data)
- android-coroutines-flow — корутины, StateFlow, Flow
- android-gradle-build-logic — Gradle, version catalog, build.gradle.kts
- android-testing-unit — unit-тесты
Правила из SKILL.md дополняют этот файл, но не отменяют его. При расхождении приоритет у AGENTS.md и прямых указаний пользователя.
