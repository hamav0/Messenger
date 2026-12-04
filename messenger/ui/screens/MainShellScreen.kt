package com.hamav.messenger.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.activity.compose.BackHandler
import com.hamav.messenger.R
import com.hamav.messenger.data.local.UserProfile
import com.hamav.messenger.data.p2p.DiscoveredPeer
import com.hamav.messenger.model.ChatItem
import com.hamav.messenger.ui.components.AmbientBackdrop
import com.hamav.messenger.ui.components.GlassSurface
import com.hamav.messenger.ui.components.LocalHazeState
import com.hamav.messenger.ui.theme.AccentColorPreset
import com.hamav.messenger.ui.theme.BackdropPreset
import com.hamav.messenger.ui.theme.GlassMode
import com.hamav.messenger.ui.theme.LocalAppearance
import com.hamav.messenger.ui.theme.TextColorPreset
import com.hamav.messenger.ui.theme.WarningColorPreset
import dev.chrisbanes.haze.hazeSource

private data class MockDirectoryUser(
    val username: String,
    val fullName: String,
    val bio: String
)

private val mockDirectoryUsers = listOf(
    MockDirectoryUser("alex_dev", "Алексей Смирнов", "Android & Kotlin разработчик"),
    MockDirectoryUser("elena_ui", "Елена Волкова", "UI/UX дизайнер, люблю Liquid Glass"),
    MockDirectoryUser("max_sec", "Максим Орлов", "Специалист по криптографии AES-256"),
    MockDirectoryUser("kate_pm", "Екатерина Лебедева", "Продакт-менеджер"),
    MockDirectoryUser("dmitry_go", "Дмитрий Козлов", "Backend & распределённые системы"),
    MockDirectoryUser("anna_qa", "Анна Морозова", "QA-инженер мобильных приложений"),
    MockDirectoryUser("igor_net", "Игорь Соколов", "Сетевая безопасность и протоколы"),
    MockDirectoryUser("maria_art", "Мария Новикова", "Векторная графика и иконки"),
    MockDirectoryUser("sergey_db", "Сергей Попов", "Архитектор баз данных Room / SQL"),
    MockDirectoryUser("olga_hr", "Ольга Васильева", "Координатор команды разработки"),
    MockDirectoryUser("pavel_cpp", "Павел Зайцев", "Низкоуровневая оптимизация и шейдеры"),
    MockDirectoryUser("nina_doc", "Нина Павлова", "Технический писатель и локализация"),
    MockDirectoryUser("artem_ios", "Артём Семёнов", "Кроссплатформенный дизайн-ревьюер"),
    MockDirectoryUser("denis_ops", "Денис Фёдоров", "DevOps и CI/CD автоматизация")
)

@Composable
fun MainShellScreen(
    chats: List<ChatItem>,
    userProfile: UserProfile?,
    profileError: String?,
    p2pPeers: List<DiscoveredPeer> = emptyList(),
    isP2pScanning: Boolean = false,
    onToggleP2pScan: () -> Unit = {},
    onConnectPeer: (String) -> Unit = {},
    onChatClick: (String) -> Unit,
    onKeySettingsClick: (String) -> Unit,
    onCreateChat: (title: String, initialKey: String?) -> Unit,
    onRenameChat: (chatId: String, newTitle: String) -> Unit,
    onDeleteChats: (Set<String>) -> Unit,
    onTogglePinChats: (Set<String>, Boolean) -> Unit,
    onUpdateProfile: (username: String, firstName: String, lastName: String, bio: String) -> Boolean,
    onLogoutClick: () -> Unit,
    onSelectBackdrop: (BackdropPreset) -> Unit,
    onSelectCustomColors: (Color, Color, Color) -> Unit,
    onSelectGlassMode: (GlassMode) -> Unit,
    onSelectTextColor: (TextColorPreset) -> Unit,
    onSelectCustomTextColor: (Color) -> Unit,
    onSelectAccentColor: (AccentColorPreset) -> Unit,
    onSelectCustomAccentColor: (Color) -> Unit,
    onSelectWarningColor: (WarningColorPreset) -> Unit,
    onSelectCustomWarningColor: (Color) -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    // Возврат на вкладку «Чаты» при системном жесте «Назад» с вкладок Создать / Вид / Профиль
    BackHandler(enabled = selectedTab != 0) {
        selectedTab = 0
    }

    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomDockPadding = navBarBottom + 84.dp

    AmbientBackdrop {
        Box(modifier = Modifier.fillMaxSize()) {
            when (selectedTab) {
                0 -> ChatListScreen(
                    chats = chats,
                    onChatClick = onChatClick,
                    onKeySettingsClick = onKeySettingsClick,
                    onRenameChat = onRenameChat,
                    onDeleteChats = onDeleteChats,
                    onTogglePinChats = onTogglePinChats,
                    bottomBarPadding = bottomDockPadding
                )

                1 -> CreateChatByUsersScreen(
                    p2pPeers = p2pPeers,
                    isP2pScanning = isP2pScanning,
                    onToggleP2pScan = onToggleP2pScan,
                    onConnectPeer = { endpointId ->
                        onConnectPeer(endpointId)
                        selectedTab = 0
                    },
                    onCreateChatWithUser = { title, key ->
                        onCreateChat(title, key)
                        selectedTab = 0
                    },
                    bottomBarPadding = bottomDockPadding
                )

                2 -> AppearanceSettingsScreen(
                    showBackButton = false,
                    onBackClick = {},
                    onSelectBackdrop = onSelectBackdrop,
                    onSelectCustomColors = onSelectCustomColors,
                    onSelectGlassMode = onSelectGlassMode,
                    onSelectTextColor = onSelectTextColor,
                    onSelectCustomTextColor = onSelectCustomTextColor,
                    onSelectAccentColor = onSelectAccentColor,
                    onSelectCustomAccentColor = onSelectCustomAccentColor,
                    onSelectWarningColor = onSelectWarningColor,
                    onSelectCustomWarningColor = onSelectCustomWarningColor,
                    bottomBarPadding = bottomDockPadding
                )

                3 -> ProfileScreen(
                    profile = userProfile,
                    errorMessage = profileError,
                    onSaveProfile = onUpdateProfile,
                    onLogoutClick = onLogoutClick,
                    bottomBarPadding = bottomDockPadding
                )
            }

            // Нижняя стеклянная панель навигации с плавно перетекающей капсулой
            FloatingLiquidNavBar(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun CreateChatByUsersScreen(
    p2pPeers: List<DiscoveredPeer>,
    isP2pScanning: Boolean,
    onToggleP2pScan: () -> Unit,
    onConnectPeer: (String) -> Unit,
    onCreateChatWithUser: (title: String, initialKey: String?) -> Unit,
    bottomBarPadding: Dp
) {
    val appearance = LocalAppearance.current
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val hazeState = LocalHazeState.current
    var initialKey by remember { mutableStateOf("") }

    val requiredPermissions = arrayOf(
        Manifest.permission.BLUETOOTH_SCAN,
        Manifest.permission.BLUETOOTH_ADVERTISE,
        Manifest.permission.BLUETOOTH_CONNECT,
        Manifest.permission.NEARBY_WIFI_DEVICES
    )
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants.values.all { it }) {
            onToggleP2pScan()
        }
    }
    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .then(if (hazeState != null) Modifier.hazeSource(hazeState) else Modifier),
            contentPadding = PaddingValues(
                top = statusBarTop + 80.dp,
                bottom = bottomBarPadding,
                start = 16.dp,
                end = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
// Блок P2P-обмена по Bluetooth / Wi-Fi
            item {
                GlassSurface(
                    style = appearance.cardGlassStyle(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "P2P обмен рядом (Bluetooth / Wi-Fi)",
                            style = MaterialTheme.typography.titleSmall,
                            color = appearance.primaryTextColor
                        )
                        Text(
                            text = "Защищённый канал ECDH P-256 + AES-256-GCM. История сохраняется на обоих устройствах.",
                            style = MaterialTheme.typography.bodySmall,
                            color = appearance.secondaryTextColor
                        )
                        Button(
                            onClick = {
                                if (isP2pScanning) {
                                    onToggleP2pScan()
                                } else {
                                    permissionLauncher.launch(requiredPermissions)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isP2pScanning) appearance.warningColor else appearance.accentColor,
                                contentColor = Color(0xFF0D1117)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (isP2pScanning) "Остановить поиск устройств" else "Найти устройства рядом")
                        }
                    }
                }
            }
// Найденные устройства рядом
            items(p2pPeers, key = { it.endpointId }) { peer ->
                GlassSurface(
                    style = appearance.cardGlassStyle(),
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        if (!peer.isConnected) {
                            onConnectPeer(peer.endpointId)
                        }
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = peer.endpointName,
                                style = MaterialTheme.typography.titleMedium,
                                color = appearance.primaryTextColor
                            )
                            Text(
                                text = if (peer.isConnected) "Подключено (ECDH активен)" else "Нажмите для подключения",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (peer.isConnected) appearance.accentColor else appearance.secondaryTextColor
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            painter = painterResource(R.drawable.add),
                            contentDescription = null,
                            tint = appearance.accentColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
// Поле ключа для локальных тестовых чатов
            item {
                GlassSurface(
                    style = appearance.cardGlassStyle(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.key_input_hint),
                            style = MaterialTheme.typography.labelMedium,
                            color = appearance.secondaryTextColor
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = initialKey,
                            onValueChange = { initialKey = it },
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.enterKey),
                                    color = appearance.secondaryTextColor
                                )
                            },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = appearance.primaryTextColor),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = appearance.primaryTextColor,
                                unfocusedTextColor = appearance.primaryTextColor,
                                focusedBorderColor = appearance.accentColor,
                                unfocusedBorderColor = appearance.secondaryTextColor.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
// Список условных пользователей для локального создания чата
            items(mockDirectoryUsers) { user ->
                GlassSurface(
                    style = appearance.cardGlassStyle(),
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        onCreateChatWithUser(
                            user.fullName,
                            initialKey.takeIf { it.isNotBlank() }
                        )
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = user.fullName,
                                style = MaterialTheme.typography.titleMedium,
                                color = appearance.primaryTextColor
                            )
                            Text(
                                text = "@${user.username} • ${user.bio}",
                                style = MaterialTheme.typography.bodySmall,
                                color = appearance.secondaryTextColor
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            painter = painterResource(R.drawable.add),
                            contentDescription = stringResource(R.string.startChat),
                            tint = appearance.accentColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
        GlassSurface(
            style = appearance.cardGlassStyle(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = stringResource(R.string.createChat),
                    style = MaterialTheme.typography.titleLarge,
                    color = appearance.primaryTextColor
                )
            }
        }
    }
}
@Composable
private fun ProfileScreen(
    profile: UserProfile?,
    errorMessage: String?,
    onSaveProfile: (username: String, firstName: String, lastName: String, bio: String) -> Boolean,
    onLogoutClick: () -> Unit,
    bottomBarPadding: Dp
) {
    val appearance = LocalAppearance.current
    val hazeState = LocalHazeState.current
    var username by remember(profile?.username) { mutableStateOf(profile?.username ?: "") }
    var firstName by remember(profile?.firstName) { mutableStateOf(profile?.firstName ?: "") }
    var lastName by remember(profile?.lastName) { mutableStateOf(profile?.lastName ?: "") }
    var bio by remember(profile?.bio) { mutableStateOf(profile?.bio ?: "") }
    var savedBanner by remember { mutableStateOf(false) }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = appearance.primaryTextColor,
        unfocusedTextColor = appearance.primaryTextColor,
        focusedBorderColor = appearance.accentColor,
        unfocusedBorderColor = appearance.secondaryTextColor.copy(alpha = 0.4f),
        focusedLabelColor = appearance.accentColor,
        unfocusedLabelColor = appearance.secondaryTextColor,
        cursorColor = appearance.accentColor
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(if (hazeState != null) Modifier.hazeSource(hazeState) else Modifier)
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomBarPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GlassSurface(
            style = appearance.cardGlassStyle(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(R.string.accountProfile),
                style = MaterialTheme.typography.titleLarge,
                color = appearance.primaryTextColor,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }
        GlassSurface(
            style = appearance.cardGlassStyle(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it; savedBanner = false },
                    label = { Text(stringResource(R.string.username)) },
                    colors = fieldColors,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = firstName,
                    onValueChange = { firstName = it; savedBanner = false },
                    label = { Text(stringResource(R.string.firstname)) },
                    colors = fieldColors,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = lastName,
                    onValueChange = { lastName = it; savedBanner = false },
                    label = { Text(stringResource(R.string.secondName)) },
                    colors = fieldColors,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                HorizontalDivider(color = appearance.secondaryTextColor.copy(alpha = 0.25f))
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it; savedBanner = false },
                    label = { Text(stringResource(R.string.description)) },
                    colors = fieldColors,
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                HorizontalDivider(color = appearance.secondaryTextColor.copy(alpha = 0.25f))
                if (!errorMessage.isNullOrEmpty()) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = appearance.warningColor
                    )
                }
                if (savedBanner) {
                    Text(
                        text = stringResource(R.string.profileChangeSuccess),
                        style = MaterialTheme.typography.bodySmall,
                        color = appearance.accentColor
                    )
                }
                Button(
                    onClick = {
                        savedBanner = onSaveProfile(username, firstName, lastName, bio)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = appearance.accentColor,
                        contentColor = Color(0xFF0D1117)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.saceChanges))
                }
                OutlinedButton(
                    onClick = onLogoutClick,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = appearance.warningColor
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.logoff),
                        color = appearance.warningColor
                    )
                }
            }
        }
    }
}
@Composable
private fun FloatingLiquidNavBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val appearance = LocalAppearance.current
    val density = LocalDensity.current
    val tabs = listOf(
        Triple(0, R.drawable.chat, stringResource(R.string.chats)),
        Triple(1, R.drawable.add, stringResource(R.string.create)),
        Triple(2, R.drawable.pallete, stringResource(R.string.view)),
        Triple(3, R.drawable.user, stringResource(R.string.profile))
    )
    val tabBounds = remember { mutableStateMapOf<Int, Pair<Dp, Dp>>() }
    val targetBounds = tabBounds[selectedTab] ?: (0.dp to 0.dp)
    val animatedOffsetX by animateDpAsState(
        targetValue = targetBounds.first,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = 380f
        ),
        label = "capsuleOffsetX"
    )
    val animatedWidth by animateDpAsState(
        targetValue = targetBounds.second,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = 380f
        ),
        label = "capsuleWidth"
    )
    GlassSurface(
        style = appearance.cardGlassStyle(),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 10.dp)
        ) {
            if (animatedWidth > 0.dp) {
                Box(
                    modifier = Modifier
                        .offset(x = animatedOffsetX)
                        .width(animatedWidth)
                        .height(48.dp)
                        .clip(CircleShape)
                        .background(appearance.accentColor.copy(alpha = 0.24f))
                        .border(
                            width = 1.dp,
                            color = appearance.accentColor.copy(alpha = 0.45f),
                            shape = CircleShape
                        )
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { (index, iconRes, label) ->
                    val isSelected = selectedTab == index
                    val iconScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.12f else 0.95f,
                        animationSpec = spring(
                            dampingRatio = 0.65f,
                            stiffness = 400f
                        ),
                        label = "iconScale_$index"
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .onGloballyPositioned { coords ->
                                with(density) {
                                    val xDp = coords.positionInParent().x.toDp()
                                    val wDp = coords.size.width.toDp()
                                    tabBounds[index] = xDp to wDp
                                }
                            }
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onTabSelected(index) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            painter = painterResource(iconRes),
                            contentDescription = label,
                            tint = if (isSelected) appearance.accentColor else appearance.secondaryTextColor,
                            modifier = Modifier
                                .size(22.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) appearance.accentColor else appearance.secondaryTextColor
                        )
                    }
                }
            }
        }
    }
}