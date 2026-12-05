package ru.pressurediary

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.MutableStateFlow
import ru.pressurediary.ui.navigation.AppNavigation
import ru.pressurediary.ui.onboarding.OnboardingScreen
import ru.pressurediary.ui.theme.PressureDiaryTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()
    private val openFormRequest = MutableStateFlow(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (intent?.getBooleanExtra(EXTRA_OPEN_FORM, false) == true) {
            openFormRequest.value = true
        }
        setContent {
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
            val themePalette by viewModel.themePalette.collectAsStateWithLifecycle()
            val customAccent by viewModel.customAccent.collectAsStateWithLifecycle()
            val onboardingCompleted by viewModel.onboardingCompleted.collectAsStateWithLifecycle()
            val openForm by openFormRequest.collectAsStateWithLifecycle()

            PressureDiaryTheme(
                themeMode = themeMode,
                palette = themePalette,
                customAccent = customAccent
            ) {
                when (onboardingCompleted) {
                    null -> Box(modifier = Modifier.fillMaxSize())
                    false -> OnboardingScreen(onFinish = viewModel::completeOnboarding)
                    true -> AppNavigation(
                        openFormOnStart = openForm,
                        onOpenFormHandled = { openFormRequest.value = false }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(EXTRA_OPEN_FORM, false)) {
            openFormRequest.value = true
        }
    }

    companion object {
        const val EXTRA_OPEN_FORM = "extra_open_form"
    }
}
