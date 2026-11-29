# AGENTS.md

Инструкции и архитектурные правила проекта **Hamav Messenger** для AI-ассистентов и разработчиков.

## 1. Обзор и целевая платформа
* **Приложение:** Автономный Android-мессенджер с локальным хранением данных, сквозным шифрованием чатов и кастомным рендерингом в стиле Liquid Glass.
* **Платформа:** `minSdk = 35`, `targetSdk = 35` (Android 15). Не добавляйте проверки `Build.VERSION.SDK_INT` для старых версий Android — используйте API Android 15 напрямую.
* **Стек:** Kotlin, Jetpack Compose, Material 3, Room, Navigation Compose (`@Serializable` маршруты), Haze (`dev.chrisbanes.haze`), AGSL `RuntimeShader`.

## 2. Структура пакетов (`com.hamav.messenger`)
* `crypto/` — криптография (`MessageCipher`, `BaseHashGenerator`, `DecryptResult`).
* `data/` — репозиторий (`MessengerRepository`) и локальное хранилище:
  * `data/local/` — Room (`MessengerDatabase`, `ChatDao`, `MessageDao`, `ChatEntity`, `MessageEntity`, `MessengerConverters`), а также `ChatKeyStore` и `AuthStore`.
* `model/` — доменные модели (`ChatItem`, `MessageItem`, `KeyState`, `SyncStatus`) и утилиты форматирования дат.
* `navigation/` — маршруты (`MessengerRoutes.kt`) и граф навигации (`MessengerNavHost.kt`).
* `ui/` — `MessengerViewModel.kt`, компоненты (`ui/components/`), экраны (`ui/screens/`) и система тем/локализации (`ui/theme/`).

## 3. Критические правила архитектуры и UI

### Жидкое стекло (`GlassSurface.kt` и `AmbientBackdrop.kt`)
* Размытие фона реализовано через связку `HazeState` (`LocalHazeState`) в `AmbientBackdrop` и `Modifier.hazeEffect` в `GlassSurface`.
* Все прокручиваемые списки (`LazyColumn`) поверх фона должны помечаться `.hazeSource(hazeState)` и иметь `contentPadding` сверху и снизу, чтобы элементы проходили *под* плавающими стеклянными панелями, не перекрываясь ими в состоянии покоя.
* **Важно для `GlassSurface`:**
  * Рамка (`.border`) и скругление (`.clip`) должны находиться на внешнем контейнере `Box`, чтобы обводка никогда не сжималась по ширине внутреннего текста.
  * `RenderEffect` с AGSL-шейдером (`PRISM_LENS_SHADER`) применяется к родительскому слою *над* дочерним узлом с `hazeEffect`, а сам контент (`content`) рендерится поверх без искажений и блюра.

### Криптография и производительность (`MessageCipher.kt`)
* Сообщения без ключа хранятся с префиксом `BASE:` (UTF-8 Base64 `NO_WRAP`).
* Сообщения с ключом шифруются `AES/GCM/NoPadding` с деривацией ключа `PBKDF2WithHmacSHA256` (100 000 итераций) и хранятся с префиксом `ENC:`.
* **Не удаляйте кэш расшифровки (`decryptCache`)** в `MessageCipher`: повторный вызов `PBKDF2` на UI-потоке при скроллинге вызывает сильные фризы.

### Темизация и цвета (`AppearancePreferences.kt`)
* Все цвета интерфейса берутся исключительно из `LocalAppearance.current` (`AppearanceState`):
  * `primaryTextColor` — основной текст;
  * `secondaryTextColor` — подписи и второстепенные элементы;
  * `accentColor` — кнопки действий, активный ключ, кнопка отправки, выбранные вкладки;
  * `warningColor` — предупреждения, статус `SyncStatus.PENDING`, кнопка выхода и удаление.
* Не используйте жёстко зашитые цвета (`Color.Blue`, `Color(0xFF38BDF8)` и т.д.) в UI-экранах.

### Иконки и локализация
* **Иконки:** Используйте только векторные ресурсы проекта через `painterResource(R.drawable.<name>)`. Не используйте `Icons.Default.*` или `Icons.AutoMirrored.*`.
* **Тексты:** Все отображаемые строки должны находиться в `res/values/strings.xml` (в стиле `camelCase` для новых ключей) и иметь перевод в `res/values-en/strings.xml`.
* **Смена языка:** Реализована через системный `LocaleManager` (`AppLocaleManager.kt`) без ручного перезапуска `Activity`.

## 4. Правила работы с базой данных Room
* При изменении полей `ChatEntity` или `MessageEntity` обязательно обновляйте мапперы `toDomain()` и `fromDomain()`, увеличивайте версию в `@Database(version = ...)` в `MessengerDatabase.kt` и проверяйте `.fallbackToDestructiveMigration(true)`.
