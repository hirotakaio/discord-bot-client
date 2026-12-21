package io.hirotaka.discordbotclient

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import io.hirotaka.discordbotclient.ui.screens.LoadingScreen
import io.hirotaka.discordbotclient.ui.screens.LoginScreen
import io.hirotaka.discordbotclient.ui.screens.MainChatScreen
import io.hirotaka.discordbotclient.ui.theme.DiscordBotTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )

        setContent {
            DiscordBotTheme {
                val vm: BotClientViewModel = viewModel()
                val state by vm.uiState.collectAsState()

                AnimatedContent(
                    targetState = state.screen,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "rootScreen",
                ) { screen ->
                    when (screen) {
                        AppScreen.LOADING -> LoadingScreen(statusText = state.loadingStatus)
                        AppScreen.LOGIN -> LoginScreen(
                            savedBots = state.savedBots,
                            isLoggingIn = state.isLoggingIn,
                            errorMessage = state.loginError,
                            onLoginWithToken = vm::loginWithToken,
                            onSelectSavedBot = vm::loginWithSavedBot,
                            onRemoveSavedBot = vm::removeSavedBot,
                            onClearError = vm::clearLoginError,
                        )
                        AppScreen.HOME -> MainChatScreen(
                            state = state,
                            onSelectHome = vm::selectHome,
                            onSelectGuild = vm::selectGuild,
                            onSelectChannel = vm::selectChannel,
                            onSelectDm = vm::selectDmChannel,
                            onOpenDmWithUser = vm::openDmWithUser,
                            onToggleCategory = vm::toggleCategoryCollapsed,
                            onSendMessage = vm::sendMessage,
                            onSendEmbed = vm::sendEmbedMessage,
                            onLoadOlder = vm::loadOlderMessages,
                            onRefreshChannel = {
                                state.selectedChannelId?.let { vm.loadMessages(it, forceRefresh = true) }
                            },
                            onReply = vm::startReply,
                            onCancelReply = vm::cancelReply,
                            onStartEdit = vm::startEdit,
                            onCancelEdit = vm::cancelEdit,
                            onDeleteMessage = vm::deleteMessage,
                            onToggleReaction = vm::toggleReaction,
                            onLoadPins = vm::loadPinnedMessages,
                            onTyping = vm::notifyTyping,
                            onUpdatePresence = vm::updateBotPresence,
                            onTogglePrivilegedIntents = vm::togglePrivilegedIntents,
                            onReconnect = vm::reconnectGateway,
                            onSwitchBot = vm::loginWithSavedBot,
                            onLogout = vm::logout,
                            onDismissError = vm::dismissError,
                            onDismissBanner = vm::dismissBanner,
                            onDismissIntentsWarning = vm::dismissIntentsWarning,
                        )
                    }
                }
            }
        }
    }
}
