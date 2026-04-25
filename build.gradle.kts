plugins {
    id("com.android.application") version "8.4.1" apply false

    // 👇 升级 Kotlin
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false

    id("com.google.dagger.hilt.android") version "2.54" apply false

    // 👇 对应 Kotlin 2.0.x
    id("com.google.devtools.ksp") version "2.0.21-1.0.27" apply false

    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
}

