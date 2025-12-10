package com.example.modernnewsapp

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * 应用程序类 - 使用 Hilt 进行依赖注入
 * 
 * @HiltAndroidApp 注解的作用:
 * 1. 触发 Hilt 的代码生成
 * 2. 创建应用级别的依赖注入容器
 * 3. 作为依赖图的根节点
 * 
 * 架构要点:
 * - 这是 Hilt DI 的入口点
 * - 所有使用 @AndroidEntryPoint 的组件都可以访问这里提供的依赖
 * - 应用级别的单例对象在这里的生命周期内存活
 */
@HiltAndroidApp
class NewsApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        // 应用初始化逻辑可以放在这里
        // 例如: 日志初始化、崩溃报告、性能监控等
    }
}
