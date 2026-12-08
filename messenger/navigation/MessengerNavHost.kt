package com.hamav.messenger.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.hamav.messenger.R
import com.hamav.messenger.ui.MessengerViewModel
import com.hamav.messenger.ui.screens.ChatDetailScreen
import com.hamav.messenger.ui.screens.KeySettingsScreen
import com.hamav.messenger.ui.screens.LoginScreen
import com.hamav.messenger.ui.screens.MainShellScreen
import com.hamav.messenger.ui.theme.AppearancePreferences

@Composable
fun MessengerNavHost(
    viewModel: MessengerViewModel,
    appearancePreferences: AppearancePreferences,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val authError by viewModel.authError.collectAsState()
    val profileError by viewModel.profileError.collectAsState()
    val chats by viewModel.chats.collectAsState()
    val selectedChat by viewModel.selectedChat.collectAsState()
    val messages by viewModel.messages.collectAsState()
    val chatKeys by viewModel.chatKeys.collectAsState()

    val missingKeyLabel = stringResource(id = R.string.keyMissingMessage)
    val invalidKeyLabel = stringResource(id = R.string.keyInvalidMessage)

    val p2pPeers by viewModel.p2pPeers.collectAsState()
    val isP2pScanning by viewModel.isP2pScanning.collectAsState()

    val startDestination: Any = if (userProfile != null) ChatListRoute else LoginRoute
    val remoteUsers by viewModel.remoteUsers.collectAsState()
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable<LoginRoute> {
            LoginScreen(
                errorMessage = authError,
                onClearError = viewModel::clearAuthError,
                onLoginClick = { login, password ->
                    viewModel.loginWithServerFallback(login, password) { success ->
                        if (success) {
                            navController.navigate(ChatListRoute) {
                                popUpTo<LoginRoute> { inclusive = true }
                            }
                        }
                    }
                },
                onRegisterClick = { login, password ->
                    if (viewModel.register(login, password)) {
                        navController.navigate(ChatListRoute) {
                            popUpTo<LoginRoute> { inclusive = true }
                        }
                    }
                }
            )
        }


        composable<ChatListRoute> {
            MainShellScreen(
                chats = chats,
                userProfile = userProfile,
                profileError = profileError,
                p2pPeers = p2pPeers.values.toList(),
                isP2pScanning = isP2pScanning,
                onToggleP2pScan = viewModel::toggleP2pDiscovery,
                onConnectPeer = viewModel::connectToP2pPeer,
                onChatClick = { chatId ->
                    viewModel.selectChat(chatId)
                    navController.navigate(ChatDetailRoute(chatId = chatId))
                },
                onKeySettingsClick = { chatId ->
                    viewModel.selectChat(chatId)
                    navController.navigate(KeySettingsRoute(chatId = chatId))
                },
                onSelectCustomGlassParams = appearancePreferences::setCustomGlassParams,
                onCreateChat = viewModel::createChat,
                onRenameChat = viewModel::renameChat,
                onDeleteChats = viewModel::deleteChats,
                onTogglePinChats = viewModel::togglePinChats,
                onUpdateProfile = viewModel::updateProfile,
                remoteUsers = remoteUsers,
                onRefreshRemoteUsers = viewModel::refreshRemoteUsers,
                onCreateServerChat = viewModel::startServerChatWithUser,
                onLogoutClick = {
                    viewModel.logout()
                    navController.navigate(LoginRoute) {
                        popUpTo<ChatListRoute> { inclusive = true }
                    }
                },
                onSelectBackdrop = appearancePreferences::setBackdrop,
                onSelectCustomColors = appearancePreferences::setCustomBackdropColors,
                onSelectGlassMode = appearancePreferences::setGlassMode,
                onSelectTextColor = appearancePreferences::setTextColor,
                onSelectCustomTextColor = appearancePreferences::setCustomTextColor,
                onSelectAccentColor = appearancePreferences::setAccentColor,
                onSelectCustomAccentColor = appearancePreferences::setCustomAccentColor,
                onSelectWarningColor = appearancePreferences::setWarningColor,
                onSelectCustomWarningColor = appearancePreferences::setCustomWarningColor,
                onSelectTimeFormat = appearancePreferences::setUse24HourFormat
            )
        }

        composable<ChatDetailRoute> { backStackEntry ->
            val route: ChatDetailRoute = backStackEntry.toRoute()
            LaunchedEffect(route.chatId) {
                viewModel.selectChat(route.chatId)
            }
            val currentKey = chatKeys[route.chatId]
            val safetyEmojis by viewModel.activeP2pSafetyEmojis.collectAsState()
            val currentChat = selectedChat ?: chats.find { it.id == route.chatId }
            val remoteUsers by viewModel.remoteUsers.collectAsState()
            val peerUser = remember(currentChat?.id, remoteUsers) {
                val id = currentChat?.id ?: return@remember null
                if (id.startsWith("srv_")) {
                    val myId = userProfile?.userId
                    val peerId = id.removePrefix("srv_").split("_").firstOrNull { it != myId }
                    remoteUsers.find { it.user_id == peerId }
                } else null
            }
            if (currentChat != null) {
                key(currentKey) {
                    ChatDetailScreen(
                        chat = currentChat,
                        peerUsername = peerUser?.username,
                        peerBio = peerUser?.bio,
                        messages = messages,
                        safetyEmojis = safetyEmojis,
                        displayTextForItem = { item ->
                            viewModel.resolveMessageText(
                                message = item,
                                missingKeyLabel = missingKeyLabel,
                                invalidKeyLabel = invalidKeyLabel
                            )
                        },
                        onBackClick = { navController.popBackStack() },
                        onKeySettingsClick = { id ->
                            navController.navigate(KeySettingsRoute(chatId = id))
                        },
                        onSendMessage = { text -> viewModel.sendMessage(text) },
                        onEditMessage = viewModel::editMessage,
                        onDeleteMessage = viewModel::deleteMessage,
                        onRetryPending = viewModel::retryPendingMessages
                    )
                }
            }
        }


        composable<KeySettingsRoute> { backStackEntry ->
            val route: KeySettingsRoute = backStackEntry.toRoute()
            LaunchedEffect(route.chatId) {
                viewModel.selectChat(route.chatId)
            }

            val currentChat = selectedChat ?: chats.find { it.id == route.chatId }
            if (currentChat != null) {
                KeySettingsScreen(
                    chatTitle = currentChat.title,
                    hasActiveKey = currentChat.hasCustomKey,
                    onBackClick = { navController.popBackStack() },
                    onSaveKey = { keyInput ->
                        viewModel.saveKey(chatId = currentChat.id, keyInput = keyInput)
                        navController.popBackStack()
                    },
                    onClearKey = {
                        viewModel.clearKey(chatId = currentChat.id)
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
