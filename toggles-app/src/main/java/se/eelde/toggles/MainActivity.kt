package se.eelde.toggles

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigationsuite.ExperimentalMaterial3AdaptiveNavigationSuiteApi
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay
import dagger.hilt.android.AndroidEntryPoint
import se.eelde.toggles.applications.applicationNavigations
import se.eelde.toggles.booleanconfiguration.BooleanValueView
import se.eelde.toggles.composetheme.TogglesTheme
import se.eelde.toggles.configurations.configurationsNavigations
import se.eelde.toggles.enumconfiguration.EnumValueView
import se.eelde.toggles.enumconfiguration.EnumValueViewModel
import se.eelde.toggles.help.HelpView
import se.eelde.toggles.integerconfiguration.IntegerValueView
import se.eelde.toggles.integerconfiguration.IntegerValueViewModel
import se.eelde.toggles.oss.OssView
import se.eelde.toggles.routes.Applications
import se.eelde.toggles.routes.BooleanConfiguration
import se.eelde.toggles.routes.Configurations
import se.eelde.toggles.routes.EnumConfiguration
import se.eelde.toggles.routes.Help
import se.eelde.toggles.routes.IntegerConfiguration
import se.eelde.toggles.routes.Oss
import se.eelde.toggles.routes.Scope
import se.eelde.toggles.routes.StringConfiguration
import se.eelde.toggles.scopeconfiguration.ScopeValueView
import se.eelde.toggles.scopeconfiguration.ScopeViewModel
import se.eelde.toggles.stringconfiguration.StringValueView

private enum class TopLevelDestination(
    val label: String,
    val icon: ImageVector,
    val route: NavKey,
) {
    APPLICATIONS("Applications", Icons.Filled.Apps, Applications),
    OSS("Licenses", Icons.Filled.Info, Oss),
    HELP("Help", Icons.AutoMirrored.Filled.HelpOutline, Help),
}

@OptIn(ExperimentalMaterial3AdaptiveNavigationSuiteApi::class)
@Composable
private fun TogglesApp() {
    val backStack = rememberNavBackStack(Applications)

    // Derive the highlighted destination from the back stack so it stays correct after Back
    // navigation, rather than tracking selection as separate state.
    val selectedDestination = backStack
        .lastOrNull { key -> TopLevelDestination.entries.any { it.route == key } }
        ?.let { key -> TopLevelDestination.entries.first { it.route == key } }
        ?: TopLevelDestination.APPLICATIONS

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            TopLevelDestination.entries.forEach { destination ->
                item(
                    selected = selectedDestination == destination,
                    onClick = {
                        val existingIndex = backStack.indexOfLast { it == destination.route }
                        if (existingIndex >= 0) {
                            // Already present: pop back to it instead of appending a duplicate.
                            while (backStack.size > existingIndex + 1) {
                                backStack.removeAt(backStack.lastIndex)
                            }
                        } else {
                            backStack.add(destination.route)
                        }
                    },
                    icon = { Icon(destination.icon, contentDescription = null) },
                    label = { Text(destination.label) },
                )
            }
        }
    ) {
        Navigation(backStack = backStack)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3AdaptiveApi::class)
@Suppress("LongMethod")
@Composable
fun Navigation(
    backStack: NavBackStack<NavKey>,
    modifier: Modifier = Modifier,
    mainViewModel: MainViewModel = hiltViewModel(),
) {
    val editorAsDialog by mainViewModel.editorAsDialog.collectAsStateWithLifecycle(initialValue = true)
    // Collecting this is what auto-creates and registers the beta_agent_api toggle (see
    // MainViewModel.agentApiEnabled's kdoc), making it visible and switchable in the Toggles UI
    // under this app's own entry. The emitted value is unused here on purpose — the agent
    // ContentProvider reads the same toggle synchronously, straight from the database.
    mainViewModel.agentApiEnabled.collectAsStateWithLifecycle(initialValue = false)
    val leafMetadata: Map<String, Any> =
        if (editorAsDialog) DialogSceneStrategy.dialog() else ListDetailSceneStrategy.extraPane()

    val dialogStrategy = remember { DialogSceneStrategy<NavKey>() }
    val listDetailStrategy = rememberListDetailSceneStrategy<NavKey>()
    NavDisplay(
        modifier = modifier,
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        sceneStrategies = listOf(dialogStrategy, listDetailStrategy),
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<BooleanConfiguration>(
                metadata = leafMetadata
            ) { booleanConfiguration ->
                BooleanValueView(
                    booleanConfiguration = booleanConfiguration,
                    asDialog = editorAsDialog,
                    back = { backStack.removeLastOrNull() }
                )
            }

            entry<Scope>(metadata = leafMetadata) { scope ->
                ScopeValueView(
                    viewModel = hiltViewModel<ScopeViewModel, ScopeViewModel.Factory>(
                        creationCallback = { factory ->
                            factory.create(scope)
                        }
                    ),
                    asDialog = editorAsDialog,
                ) { backStack.removeLastOrNull() }
            }
            entry<IntegerConfiguration>(
                metadata = leafMetadata
            ) { integerConfiguration ->
                IntegerValueView(
                    viewModel = hiltViewModel<IntegerValueViewModel, IntegerValueViewModel.Factory>(
                        creationCallback = { factory ->
                            factory.create(integerConfiguration)
                        }
                    ),
                    asDialog = editorAsDialog,
                ) { backStack.removeLastOrNull() }
            }
            entry<StringConfiguration>(
                metadata = leafMetadata
            ) { stringConfiguration ->
                StringValueView(
                    stringConfiguration = stringConfiguration,
                    asDialog = editorAsDialog,
                ) { backStack.removeLastOrNull() }
            }
            entry<EnumConfiguration>(
                metadata = leafMetadata
            ) { enumConfiguration ->
                EnumValueView(
                    asDialog = editorAsDialog,
                    viewModel = hiltViewModel<EnumValueViewModel, EnumValueViewModel.Factory>(
                        creationCallback = { factory ->
                            factory.create(enumConfiguration)
                        }
                    )
                ) { backStack.removeLastOrNull() }
            }
            entry<Oss> {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("") },
                            navigationIcon =
                            {
                                IconButton(onClick = { backStack.removeLastOrNull() }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = null
                                    )
                                }
                            }
                        )
                    },
                ) { paddingValues ->
                    OssView(modifier = Modifier.padding(paddingValues))
                }
            }
            entry<Help> {
                HelpView { backStack.removeLastOrNull() }
            }

            applicationNavigations(
                navigateToConfigurations = { applicationId ->
                    backStack.add(Configurations(applicationId))
                },
            )

            configurationsNavigations(
                navigateToBooleanConfiguration = { scopeId: Long, configurationId: Long ->
                    backStack.add(BooleanConfiguration(configurationId, scopeId))
                },
                navigateToIntegerConfiguration = { scopeId: Long, configurationId: Long ->
                    backStack.add(IntegerConfiguration(configurationId, scopeId))
                },
                navigateToStringConfiguration = { scopeId: Long, configurationId: Long ->
                    backStack.add(
                        StringConfiguration(
                            configurationId = configurationId,
                            scopeId = scopeId
                        )
                    )
                },
                navigateToEnumConfiguration = { scopeId: Long, configurationId: Long ->
                    backStack.add(EnumConfiguration(configurationId, scopeId))
                },
                navigateToScopeView = { applicationId: Long ->
                    backStack.add(Scope(applicationId))
                },
                onApplicationMissing = backStack::removeApplicationScreens,
            ) { backStack.removeLastOrNull() }
        }
    )
}

internal fun MutableList<NavKey>.removeApplicationScreens(configurations: Configurations) {
    // Each application owns the editor and scope entries that follow it in the back stack.
    var inRemovedApplication = false
    removeAll { key ->
        if (key is Configurations || TopLevelDestination.entries.any { it.route == key }) {
            inRemovedApplication = key == configurations
        }
        inRemovedApplication
    }
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            TogglesTheme {
                TogglesApp()
            }
        }
    }
}
