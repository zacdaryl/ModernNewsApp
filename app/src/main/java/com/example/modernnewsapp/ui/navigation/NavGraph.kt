package com.example.modernnewsapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.modernnewsapp.ui.screens.newsdetail.NewsDetailScreen
import com.example.modernnewsapp.ui.screens.newslist.NewsListScreen

/**
 * 导航路由定义
 * 
 * 架构要点:
 * 1. 使用 sealed class 定义类型安全的路由
 * 2. 支持路由参数
 * 3. 集中管理导航逻辑
 */
sealed class Screen(val route: String) {
    data object NewsList : Screen("news_list")
    data object NewsDetail : Screen("news_detail/{newsId}") {
        fun createRoute(newsId: String) = "news_detail/$newsId"
    }
}

/**
 * 导航图配置
 * 
 * Compose Navigation:
 * - 声明式导航
 * - 类型安全
 * - 支持深链接
 * - 与 ViewModel 集成良好
 */
@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Screen.NewsList.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // 新闻列表屏幕
        composable(route = Screen.NewsList.route) {
            NewsListScreen(
                onNewsClick = { newsId ->
                    navController.navigate(Screen.NewsDetail.createRoute(newsId))
                }
            )
        }
        
        // 新闻详情屏幕
        composable(
            route = Screen.NewsDetail.route,
            arguments = listOf(
                navArgument("newsId") {
                    type = NavType.StringType
                }
            )
        ) {
            NewsDetailScreen(
                onBackClick = {
                    navController.navigateUp()
                }
            )
        }
    }
}
