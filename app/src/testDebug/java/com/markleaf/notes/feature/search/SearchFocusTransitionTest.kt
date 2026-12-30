package com.markleaf.notes.feature.search

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNode
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.markleaf.notes.navigation.LocalNavAnimatedVisibilityScope
import com.markleaf.notes.navigation.NavRoutes
import com.markleaf.notes.ui.theme.MarkleafTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w360dp-h640dp-mdpi")
class SearchFocusTransitionTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun searchWaitsForItsNavigationTransitionBeforeTakingFocus() {
        val focusRequester = FocusRequester()
        var query by mutableStateOf("")

        composeRule.setContent {
            MarkleafTheme(dynamicColor = false) {
                val navController = rememberNavController()
                NavHost(
                    navController = navController,
                    startDestination = NavRoutes.NOTES,
                    enterTransition = { fadeIn(tween(280)) },
                    exitTransition = { fadeOut(tween(280)) }
                ) {
                    composable(NavRoutes.NOTES) {
                        Text(
                            text = "Open search",
                            modifier = Modifier.clickable {
                                navController.navigate(NavRoutes.SEARCH)
                            }
                        )
                    }
                    composable(NavRoutes.SEARCH) {
                        val visibilityScope = this
                        CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides visibilityScope) {
                            LaunchedEffect(visibilityScope) {
                                visibilityScope.awaitVisibleEntry()
                                focusRequester.requestFocus()
                            }
                            Column(Modifier.fillMaxSize()) {
                                Text("Search")
                                BasicTextField(
                                    value = query,
                                    onValueChange = { query = it },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .focusRequester(focusRequester)
                                )
                            }
                        }
                    }
                }
            }
        }
        composeRule.mainClock.autoAdvance = false
        composeRule.onNodeWithText("Open search").performClick()
        composeRule.mainClock.advanceTimeBy(120)

        composeRule.onNode(hasSetTextAction()).assertIsNotFocused()
        composeRule.mainClock.advanceTimeBy(300)

        composeRule.onNode(hasSetTextAction()).assertIsFocused()
    }
}
