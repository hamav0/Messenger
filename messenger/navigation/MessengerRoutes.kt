package com.hamav.messenger.navigation

import kotlinx.serialization.Serializable

@Serializable
object LoginRoute

@Serializable
object ChatListRoute

@Serializable
data class ChatDetailRoute(val chatId: String)

@Serializable
data class KeySettingsRoute(val chatId: String)

@Serializable
object AppearanceSettingsRoute
