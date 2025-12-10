package com.example.modernnewsapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.modernnewsapp.ui.navigation.NavGraph
import com.example.modernnewsapp.ui.theme.ModernNewsAppTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * 主 Activity
 * 
 * 架构要点:
 * 1. @AndroidEntryPoint: 启用 Hilt 依赖注入
 * 2. 使用 Jetpack Compose 构建 UI
 * 3. 设置导航控制器
 * 
 * @AndroidEntryPoint 的作用:
 * - 使 Activity 可以接收依赖注入
 * - 创建 Activity 级别的依赖容器
 * - 与 @HiltViewModel 配合使用
 * 
 * Compose 设置:
 * - setContent: 设置 Compose UI
 * - MaterialTheme: 应用主题
 * - NavController: 管理导航
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ModernNewsAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    NavGraph(navController = navController)
                }
            }
        }
    }
}
