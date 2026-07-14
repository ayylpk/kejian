plugins {
    // AGP 版本声明 — 子模块（app）里只写 id，版本由这里统一管
    // AGP 8.8.x 需要 Gradle 8.11.1+，当前 Gradle 8.13 兼容
    id("com.android.application") version "8.8.2" apply false
}

// 仓库镜像统一在 settings.gradle.kts 的 dependencyResolutionManagement 里配
// 这里不写 repositories 块，否则和 FAIL_ON_PROJECT_REPOS 冲突