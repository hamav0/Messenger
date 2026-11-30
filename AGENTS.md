# AGENTS.md

Инструкции и архитектурные правила проекта **Hamav Messenger** для AI-ассистентов и разработчиков.

## 1. Обзор и целевая платформа
* **Приложение:** Автономный Android-мессенджер с локальным хранением данных, P2P-обменом по Bluetooth/Wi-Fi Direct, двухуровневым E2EE-шифрованием и рендерингом Liquid Glass.
* **Платформа:** `minSdk = 35`, `targetSdk = 35` (Android 15). Не добавляйте проверки `Build.VERSION.SDK_INT` для старых версий Android — используйте API Android 15 напрямую.
* **Стек:** Kotlin, Jetpack Compose, Material 3, Room, Navigation Compose (`@Serializable` маршруты), Haze (`dev.chrisbanes.haze`), AGSL `RuntimeShader`, Google Nearby Connections API.

## 2. Структура пакетов (`com.hamav.messenger`)
* `crypto/` — криптография:
  * `MessageCipher.kt`, `BaseHashGenerator.kt`, `DecryptResult.kt` — шифрование сообщений чата (`BASE:` и `ENC:`).
  * `P2pCryptoSession.kt` — обмен ключами ECDH (`secp256r1`) и сессионное шифрование P2P-пакетов AES-256-GCM.
* `data/` — репозиторий (`MessengerRepository.kt`) и источники данных:
  * `data/local/` — Room (`MessengerDatabase`, `ChatDao`, `MessageDao`, `ChatEntity`, `MessageEntity`, `MessengerConverters`), а также `ChatKeyStore` и `AuthStore`.
  * `data/p2p/` — сетевой обмен (`NearbyP2pManager.kt`, `P2pPacket`, `DiscoveredPeer`).
* `model/` — доменные модели (`ChatItem`, `MessageItem`, `KeyState`, `SyncStatus`) и утилиты дат.
* `navigation/` — маршруты (`MessengerRoutes.kt`) и граф навигации (`MessengerNavHost.kt`).
* `ui/` — `MessengerViewModel.kt`, компоненты (`ui/components/`), экраны (`ui/screens/`) и система тем/локализации (`ui/theme/`).

## 3. Критические правила архитектуры и UI

### Жидкое стекло (`GlassSurface.kt` и `AmbientBackdrop.kt`)
* Размытие фона реализовано через `HazeState` (`LocalHazeState`) в `AmbientBackdrop` и `Modifier.hazeEffect` в `GlassSurface`.
* Все прокручиваемые списки (`LazyColumn`) поверх фона должны помечаться `.hazeSource(hazeState)` и иметь `contentPadding` сверху и снизу, чтобы элементы проходили *под* плавающими стеклянными панелями.
* **Важно для `GlassSurface`:**
  * Рамка (`.border`) и скругление (`.clip`) должны находиться на внешнем контейнере `Box`, чтобы обводка не сжималась по ширине внутреннего текста.
  * AGSL-шейдер призматической линзы (`PRISM_LENS_SHADER`) применяется к родительскому контейнеру *над* дочерним узлом с `hazeEffect` (не совмещайте два `graphicsLayer { renderEffect }` на одном `Box`). Контент (`content`) рендерится отдельным слоем поверх без искажений.

### Криптография и P2P (`MessageCipher.kt`, `P2pCryptoSession.kt`, `NearbyP2pManager.kt`)
* Сообщения без ключа хранятся с префиксом `BASE:`, с ключом чата — с префиксом `ENC:` (AES-256-GCM + PBKDF2 100 000 итераций).
* **Не удаляйте кэш расшифровки (`decryptCache`)** в `MessageCipher`: повторный запуск `PBKDF2` на UI-потоке при прокрутке вызывает фризы.
* Общий `chatId` для P2P-диалогов формируется детерминированно: `p2p_${min(userA, userB)}_${max(userA, userB)}`, чтобы история сохранялась у обоих клиентов.

### Темизация, иконки и локализация
* **Цвета:** Используйте только `LocalAppearance.current` (`primaryTextColor`, `secondaryTextColor`, `accentColor`, `warningColor`). Не используйте жёстко зашитые цвета в экранах.
* **Иконки:** Используйте только векторные ресурсы проекта через `painterResource(R.drawable.<name>)`. Не используйте `Icons.Default.*` или `Icons.AutoMirrored.*`.
* **Строки и язык:** Все тексты выносятся в `res/values/strings.xml` и `res/values-en/strings.xml`. Смена языка работает через системный `LocaleManager` (`AppLocaleManager.kt`).

## 4. Правила работы с базой данных Room
* При изменении полей `ChatEntity` или `MessageEntity` обновляйте мапперы `toDomain()` и `fromDomain()` и увеличивайте версию в `@Database(version = ...)` в `MessengerDatabase.kt`.
