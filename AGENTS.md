# AGENTS.md

Архитектурные правила и инструкции проекта **Liquid Messenger** для AI-ассистентов и разработчиков.

## 1. Обзор и целевая платформа
* **Приложение:** Android-мессенджер с локальным кэшированием Room, облачной синхронизацией (MySQL 8.0 + PHP REST API через ZeroTier), P2P-обменом по Bluetooth/Wi-Fi Direct, двухуровневым E2EE-шифрованием и рендерингом Liquid Glass.
* **Платформа:** `minSdk = 35`, `targetSdk = 35` (Android 15). Используйте API Android 15 напрямую (AGSL `RuntimeShader`, `LocaleManager` и др.) без проверок устаревших версий SDK.
* **Стек:** Kotlin, Jetpack Compose, Material 3, Room, Navigation Compose (`@Serializable` маршруты), Haze (`dev.chrisbanes.haze`), Google Nearby Connections API, `kotlinx.serialization`, `HttpURLConnection`.

## 2. Структура пакетов (`com.hamav.messenger`)
* `crypto/` — криптография:
  * `MessageCipher.kt`, `BaseHashGenerator.kt`, `DecryptResult.kt` — шифрование сообщений чата (`BASE:` и `ENC:`) с потокобезопасным кэшем дешифровки.
  * `P2pCryptoSession.kt` — обмен ключами ECDH (`secp256r1`), генерация 4-эмодзи отпечатка сессии (SAS) и сессионное шифрование P2P-пакетов AES-256-GCM.
* `data/` — репозиторий (`MessengerRepository.kt`) и источники данных:
  * `data/local/` — Room (`MessengerDatabase`, `ChatDao`, `MessageDao`, `ChatEntity`, `MessageEntity`, `MessengerConverters`), `ChatKeyStore` и `AuthStore` (16-символьный `userId` + валидация `username`).
  * `data/p2p/` — P2P-обмен через Google Nearby Connections (`NearbyP2pManager.kt`, `P2pPacket`, `DiscoveredPeer`).
  * `data/remote/` — сетевой клиент к PHP/MySQL API (`RemoteServerApi.kt`, DTO-модели).
* `model/` — доменные модели (`ChatItem`, `MessageItem`, `KeyState`, `SyncStatus`) и форматирование дат/времени (`DateFormatUtils.kt`).
* `navigation/` — маршруты (`MessengerRoutes.kt`) и граф навигации (`MessengerNavHost.kt`).
* `ui/` — `MessengerViewModel.kt`, компоненты (`GlassSurface`, `AmbientBackdrop`, `ColorWheelDialog`), экраны (`ui/screens/`) и система тем/локализации (`AppearancePreferences.kt`, `AppLocaleManager.kt`).

## 3. Критические правила архитектуры и UI

### Жидкое стекло (`GlassSurface.kt` и `AmbientBackdrop.kt`)
* Размытие фона реализовано через `HazeState` (`LocalHazeState`) в `AmbientBackdrop` и `Modifier.hazeEffect` в `GlassSurface`.
* **Важно для `GlassSurface`:**
  * Рамка (`.border`) и скругление (`.clip`) должны оставаться на внешнем контейнере `Box`, чтобы обводка не сжималась по ширине внутреннего контента.
  * AGSL-шейдер призматической линзы (`PRISM_LENS_SHADER`) применяется к родительскому узлу *над* дочерним слоем с `hazeEffect`, а обновление юниформов (`pullStrength`, `dispersionStrength`) выполняется внутри `.graphicsLayer { ... }` для мгновенной реакции на слайдеры.
  * Даже при `blurRadius == 0f` модификатор `hazeEffect` остаётся активным с минимальным радиусом `0.1.dp`, чтобы шейдер призмы продолжал получать фоновую текстуру.

### Криптография, P2P и синхронизация с БД
* **Изоляция сессий:** При `logout()` обязательно очищаются Room (`clearAllMessages`, `clearAllChats`), `ChatKeyStore.clearAllKeys()` и `MessageCipher.clearCache()`.
* **Устойчивость при отсутствии сети:** `RemoteServerApi.fetchMessages` возвращает `null` при сетевой ошибке — `syncChatMessagesFromServer` не должен удалять локальные сообщения из Room при получении `null`.
* **Идентификаторы:** Для создания ID общих чатов (`srv_<id1>_<id2>`, `p2p_<id1>_<id2>`) и `senderId` используется только неизменяемый 16-символьный `userId`, а не изменяемый `username`.
* **Нейтральность кода:** Не используйте личные никнеймы в названиях баз данных, файлов `SharedPreferences` или криптографических солях.

### Темизация, иконки и локализация
* **Цвета и палитра:** Используйте только `LocalAppearance.current` (`primaryTextColor`, `secondaryTextColor`, `accentColor`, `warningColor`). Настройка цветов выполняется через пресеты тем или радиальный `ColorWheelDialog`.
* **Иконки:** Используйте только векторные ресурсы проекта через `painterResource(R.drawable.<name>)`. Не используйте `Icons.Default.*` или `Icons.AutoMirrored.*`.
* **Локализация:** Все пользовательские строки размещаются в `res/values/strings.xml` и `res/values-en/strings.xml` (ключи новых строк в `camelCase`). Смена языка работает через системный `LocaleManager` (`AppLocaleManager.kt`).
