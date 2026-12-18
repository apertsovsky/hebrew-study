package com.hebrewstudy.app.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.hebrewstudy.app.data.Category
import com.hebrewstudy.app.data.LanguageStore
import com.hebrewstudy.app.data.ProgressStore
import com.hebrewstudy.app.data.Vocabulary

object Routes {
    const val HOME = "home"
    const val CATEGORY = "category/{categoryName}"
    const val LESSON = "lesson/{categoryName}/{mode}"
    const val BROWSE = "browse/{categoryName}"
    const val RESULTS = "results/{categoryName}/{mode}/{correct}/{total}"
    const val COACH = "coach"

    fun category(name: String) = "category/$name"
    fun lesson(cat: String, mode: String) = "lesson/$cat/$mode"
    fun browse(cat: String) = "browse/$cat"
    fun results(cat: String, mode: String, correct: Int, total: Int) = "results/$cat/$mode/$correct/$total"
}

@Composable
fun RootNavGraph(progress: ProgressStore, languageStore: LanguageStore) {
    val nav = rememberNavController()
    var lang by remember { mutableStateOf(languageStore.language) }

    NavHost(navController = nav, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            HomeScreen(progress = progress, lang = lang, onLanguageChange = { picked ->
                languageStore.language = picked
                lang = picked
            }, onOpenCategory = { cat ->
                if (cat == null) nav.navigate(Routes.browse("ALL")) else nav.navigate(Routes.category(cat.name))
            }, onOpenCoach = { nav.navigate(Routes.COACH) })
        }

        composable(Routes.COACH) {
            LessonScreen(
                progress = progress,
                lang = lang,
                category = null,
                mode = LessonMode.PRACTICE,
                coach = true,
                onFinish = { correct, total ->
                    nav.navigate(Routes.results("COACH", LessonMode.PRACTICE.id, correct, total)) { popUpTo(Routes.COACH) { inclusive = true } }
                },
                onQuit = { nav.popBackStack() }
            )
        }

        composable(
            Routes.CATEGORY,
            arguments = listOf(navArgument("categoryName") { type = NavType.StringType })
        ) { backStack ->
            val name = backStack.arguments?.getString("categoryName") ?: "ALL"
            val cat = name.takeIf { it != "ALL" }?.let { runCatching { Category.valueOf(it) }.getOrNull() }
            CategoryScreen(
                progress = progress,
                lang = lang,
                category = cat,
                onBack = { nav.popBackStack() },
                onStartLesson = { mode -> nav.navigate(Routes.lesson(name, mode)) }
            )
        }

        composable(
            Routes.LESSON,
            arguments = listOf(
                navArgument("categoryName") { type = NavType.StringType },
                navArgument("mode") { type = NavType.StringType }
            )
        ) { backStack ->
            val name = backStack.arguments?.getString("categoryName") ?: "ALL"
            val mode = backStack.arguments?.getString("mode") ?: LessonMode.PRACTICE.id
            val cat = name.takeIf { it != "ALL" }?.let { runCatching { Category.valueOf(it) }.getOrNull() }
            LessonScreen(
                progress = progress,
                lang = lang,
                category = cat,
                mode = LessonMode.fromId(mode),
                coach = false,
                onFinish = { correct, total ->
                    nav.navigate(Routes.results(name, mode, correct, total)) { popUpTo(Routes.LESSON) { inclusive = true } }
                },
                onQuit = { nav.popBackStack() }
            )
        }

        composable(
            Routes.BROWSE,
            arguments = listOf(navArgument("categoryName") { type = NavType.StringType })
        ) { backStack ->
            val name = backStack.arguments?.getString("categoryName") ?: "ALL"
            val cat = name.takeIf { it != "ALL" }?.let { runCatching { Category.valueOf(it) }.getOrNull() }
            BrowseScreen(progress = progress, lang = lang, category = cat, onBack = { nav.popBackStack() })
        }

        composable(
            Routes.RESULTS,
            arguments = listOf(
                navArgument("categoryName") { type = NavType.StringType },
                navArgument("mode") { type = NavType.StringType },
                navArgument("correct") { type = NavType.IntType },
                navArgument("total") { type = NavType.IntType }
            )
        ) { backStack ->
            val correct = backStack.arguments?.getInt("correct") ?: 0
            val total = backStack.arguments?.getInt("total") ?: 0
            ResultsScreen(
                progress = progress,
                lang = lang,
                correct = correct,
                total = total,
                onDone = {
                    nav.popBackStack(Routes.HOME, false)
                }
            )
        }
    }
}

/** Total words available across the app (used on home). */
val totalWords: Int get() = Vocabulary.all.size