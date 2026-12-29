package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.StudyViewModel
import com.example.ui.screens.CardsScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PlannerScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SimplifyScreen
import com.example.ui.theme.AegisStudyTheme

private object Routes {
    const val HOME = "home"
    const val SIMPLIFY = "simplify"
    const val CARDS = "cards"
    const val QUIZ = "quiz"
    const val BUDDY = "buddy"
    const val PLANNER = "planner"
    const val HISTORY = "history"
}

private data class NavDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val TopLevelDestinations = listOf(
    NavDestination(Routes.HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home),
    NavDestination(Routes.SIMPLIFY, R.string.nav_simplify, Icons.Rounded.Lightbulb, Icons.Outlined.Lightbulb),
    NavDestination(Routes.CARDS, R.string.nav_cards, Icons.Rounded.Style, Icons.Outlined.Style),
    NavDestination(Routes.QUIZ, R.string.nav_quiz, Icons.Rounded.Quiz, Icons.Outlined.Quiz),
    NavDestination(Routes.BUDDY, R.string.nav_buddy, Icons.Rounded.Forum, Icons.Outlined.Forum),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = AppContainer(applicationContext)
        val welcomeMsg = getString(R.string.buddy_welcome)

        setContent {
            AegisStudyTheme {
                val studyViewModel: StudyViewModel = viewModel(
                    factory = StudyViewModel.provideFactory(
                        studyRepository = appContainer.studyRepository,
                        aiRepository = appContainer.aiRepository,
                        welcomeMessage = welcomeMsg,
                    )
                )
                AegisStudyApp(viewModel = studyViewModel)
            }
        }
    }
}

@Composable
private fun AegisStudyApp(viewModel: StudyViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.HOME

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchHistory by viewModel.searchHistory.collectAsStateWithLifecycle()
    val savedDecks by viewModel.savedDecks.collectAsStateWithLifecycle()
    val quizHistory by viewModel.quizHistory.collectAsStateWithLifecycle()
    val savedPlans by viewModel.savedPlans.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissError()
        }
    }

    val navigateTopLevel: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val showChrome = currentRoute in TopLevelDestinations.map { it.route }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showChrome && !useRail) {
                    NavigationBar {
                        TopLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes), maxLines = 1) },
                                modifier = Modifier.testTag("nav_${dest.route}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (showChrome && useRail) {
                    NavigationRail {
                        TopLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag("rail_${dest.route}"),
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME,
                        modifier = Modifier.widthIn(max = 720.dp),
                    ) {
                        composable(Routes.HOME) {
                            HomeScreen(
                                uiState = uiState,
                                searchHistory = searchHistory,
                                savedDeckCount = savedDecks.size,
                                quizAttemptCount = quizHistory.size,
                                onSearchQueryChange = viewModel::onSearchQueryChange,
                                onRunSearch = viewModel::runSearch,
                                onCloseLastSearch = viewModel::closeLastSearch,
                                onNavigateSimplify = { navigateTopLevel(Routes.SIMPLIFY) },
                                onNavigateCards = { topic ->
                                    if (!topic.isNullOrBlank()) {
                                        viewModel.onFlashcardTopicChange(topic)
                                        viewModel.generateFlashcards(topic)
                                    }
                                    navigateTopLevel(Routes.CARDS)
                                },
                                onNavigateQuiz = { topic ->
                                    if (!topic.isNullOrBlank()) {
                                        viewModel.onQuizTopicChange(topic)
                                        viewModel.generateQuiz(topic)
                                    }
                                    navigateTopLevel(Routes.QUIZ)
                                },
                                onNavigatePlanner = { navController.navigate(Routes.PLANNER) },
                                onNavigateHistory = { navController.navigate(Routes.HISTORY) },
                            )
                        }
                        composable(Routes.SIMPLIFY) {
                            SimplifyScreen(
                                uiState = uiState,
                                onTopicChange = viewModel::onSimplifyTopicChange,
                                onLevelChange = viewModel::onSimplifyLevelChange,
                                onSimplify = viewModel::simplifyConcept,
                            )
                        }
                        composable(Routes.CARDS) {
                            CardsScreen(
                                uiState = uiState,
                                savedDecks = savedDecks,
                                onTopicChange = viewModel::onFlashcardTopicChange,
                                onCountChange = viewModel::onFlashcardCountChange,
                                onGenerateDeck = { viewModel.generateFlashcards() },
                                onFlipCard = viewModel::flipCard,
                                onPrevCard = viewModel::prevCard,
                                onNextCard = viewModel::nextCard,
                                onOpenDeck = viewModel::openSavedDeck,
                                onDeleteDeck = viewModel::deleteSavedDeck,
                            )
                        }
                        composable(Routes.QUIZ) {
                            QuizScreen(
                                uiState = uiState,
                                quizHistory = quizHistory,
                                onTopicChange = viewModel::onQuizTopicChange,
                                onDifficultyChange = viewModel::onQuizDifficultyChange,
                                onGenerateQuiz = { viewModel.generateQuiz() },
                                onSelectAnswer = viewModel::selectQuizAnswer,
                                onSubmitQuiz = viewModel::submitQuiz,
                                onResetQuiz = viewModel::resetQuiz,
                                onDeleteQuizHistory = viewModel::deleteQuizHistory,
                            )
                        }
                        composable(Routes.BUDDY) {
                            ChatScreen(
                                messages = chatMessages,
                                isSending = uiState.isSendingChat,
                                isPlaceholderMode = uiState.isPlaceholderMode,
                                onSendMessage = viewModel::sendChatMessage,
                                onResetChat = viewModel::resetChat,
                            )
                        }
                        composable(Routes.PLANNER) {
                            PlannerScreen(
                                uiState = uiState,
                                savedPlans = savedPlans,
                                onBack = { navController.popBackStack() },
                                onSubjectChange = viewModel::onPlanSubjectChange,
                                onMinutesChange = viewModel::onPlanMinutesChange,
                                onEnergyChange = viewModel::onPlanEnergyChange,
                                onGeneratePlan = viewModel::generateStudyPlan,
                                onOpenPlan = viewModel::openSavedPlan,
                                onDeletePlan = viewModel::deleteSavedPlan,
                                onToggleTimer = viewModel::togglePomodoroTimer,
                                onResetTimer = viewModel::resetPomodoroTimer,
                                onSwitchPhase = viewModel::switchPomodoroPhase,
                            )
                        }
                        composable(Routes.HISTORY) {
                            HistoryScreen(
                                history = searchHistory,
                                filterText = uiState.historyFilter,
                                onFilterChange = viewModel::onHistoryFilterChange,
                                onBack = { navController.popBackStack() },
                                onSearchAgain = { query ->
                                    viewModel.runSearch(query)
                                    navController.popBackStack()
                                },
                                onDeleteItem = viewModel::deleteSearch,
                                onClearAll = viewModel::clearAllSearches,
                                onBuildExportJson = viewModel::buildHistoryExportJson,
                            )
                        }
                    }
                }
            }
        }
    }
}
