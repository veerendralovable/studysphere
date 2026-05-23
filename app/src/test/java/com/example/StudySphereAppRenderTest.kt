package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ApplicationProvider
import com.example.ui.StudySphereViewModel
import com.example.ui.screens.StudySphereApp
import com.example.ui.theme.StudySphereTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class StudySphereAppRenderTest {

    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun testAppRender() {
        val context = ApplicationProvider.getApplicationContext<android.app.Application>()
        val viewModel = StudySphereViewModel(context)

        composeTestRule.setContent {
            StudySphereTheme {
                StudySphereApp(viewModel = viewModel)
            }
        }

        // Wait for all composition states to settle/idle to ensure no infinite recompositions exist
        composeTestRule.waitForIdle()

        // Capture screenshot of the first screen (OnboardingScreen)
        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/app_onboarding.png")
    }
}
