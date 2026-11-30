package com.hamav.messenger

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.hamav.messenger.data.MessengerRepository
import com.hamav.messenger.data.local.AuthStore
import com.hamav.messenger.data.local.ChatKeyStore
import com.hamav.messenger.data.local.MessengerDatabase
import com.hamav.messenger.navigation.MessengerNavHost
import com.hamav.messenger.ui.MessengerViewModel
import com.hamav.messenger.ui.theme.AppearancePreferences
import com.hamav.messenger.ui.theme.LocalAppearance
import com.hamav.messenger.ui.theme.MessengerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val database = MessengerDatabase.getInstance(applicationContext)
        val keyStore = ChatKeyStore(applicationContext)
        val authStore = AuthStore(applicationContext)
        val appearancePreferences = AppearancePreferences(applicationContext)

        val repository = MessengerRepository(
            chatDao = database.chatDao(),
            messageDao = database.messageDao(),
            keyStore = keyStore
        )
        val viewModelFactory = MessengerViewModel.Factory(
            appContext = applicationContext,
            repository = repository,
            authStore = authStore
        )
        val messengerViewModel = ViewModelProvider(
            owner = this,
            factory = viewModelFactory
        )[MessengerViewModel::class.java]

        setContent {
            val appearanceState by appearancePreferences.state.collectAsState()
            val stableViewModel = remember(messengerViewModel) { messengerViewModel }

            CompositionLocalProvider(LocalAppearance provides appearanceState) {
                MessengerTheme(darkTheme = true) {
                    MessengerNavHost(
                        viewModel = stableViewModel,
                        appearancePreferences = appearancePreferences,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}
