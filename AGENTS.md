# AGENTS.md — памятка для ИИ-агента в репозитории MelTiVi

## Стек
- Kotlin 2.2.10, Jetpack Compose (Material 3), Room 2.7.0, Coil 2.7.0, Media3/ExoPlayer
- AGP 9.1.1, Gradle 9.9.x (Kotlin DSL), KSP 2.2.10-2.0.2
- Репозиторий: Mel13-79/MelTiVi- . Рабочая ветка: my-changes. Локальная сборка APK НЕВОЗМОЖНА (нет Android SDK).
- Сборка только в GitHub Actions: Actions → Build APK → Run workflow → ветка my-changes.

## Правила работы с кодом
- Перед правкой смотри реальный код через grep -n / sed -n. Никаких догадок.
- Правки — через python3 heredoc с проверкой assert (фрагмент должен найтись РОВНО один раз).
- После правки: git diff --stat и git --no-pager diff <файл>. Проверь, что изменилось ровно то, что нужно.
- Версия в app/build.gradle.kts поднимается ТОЛЬКО с явного разрешения пользователя.
- Новые зависимости в gradle/libs.versions.toml добавляются ТОЛЬКО с разрешения.
- Коммиты на русском, формат: Область: что сделано (vX.Y.Z).

## Не трогать
- *.keystore, keystore-base64.txt в корне (не должны попасть в git; они в .gitignore).
- Блок signingConfigs в app/build.gradle.kts (настроен через GitHub Secrets).
- Флаг android.disallowKotlinSourceSets в gradle.properties (нужен для KSP).
- .github/workflows/*.yml без явного разрешения.

## Стиль
- package com.example.*; Composable-функции — в ui/screens и ui/components.
- Цвета — только из ui/theme/Color.kt (WarmOrange, ObsidianBg и др.; названия сохранены, значения бирюзовые).
- Текст в UI — через stringResource(R.string.*), строки в res/values/strings.xml.

## Ловушки
- В Compose нельзя padding(horizontal=, bottom=) — только start/end/top/bottom.
- При изменении сигнатуры функции искать ВСЕ вызовы через grep -rn "имя_функции(".
- В build.gradle.kts нельзя java.util.* внутри блока android{} — импорты вверху файла.
