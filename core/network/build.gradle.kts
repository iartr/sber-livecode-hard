import java.util.Properties

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

val supabaseProps = rootProject.file("supabase.properties")
val props = if (supabaseProps.exists()) {
    Properties().apply { supabaseProps.inputStream().use { load(it) } }
} else null
val supabaseUrl = props?.getProperty("SUPABASE_URL") ?: "https://your-project.supabase.co"
val supabaseAnonKey = props?.getProperty("SUPABASE_ANON_KEY") ?: "your-anon-key"

android {
    namespace = "com.sber.systemdesigninterview.core.network"
    compileSdk = 36

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        minSdk = 29

        buildConfigField("String", "SUPABASE_URL", "\"$supabaseUrl\"")
        buildConfigField("String", "SUPABASE_ANON_KEY", "\"$supabaseAnonKey\"")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {
    implementation(project(":core:common"))

    // TODO: [Interview — Gradle] 2. Retrofit подключён через api. Если обновить версию Retrofit —
    //  какие модули пересоберутся? Как api vs implementation влияет на incremental compilation и ABI?

    api(libs.retrofit)
    api(libs.retrofit.kotlinx.serialization)
    api(libs.okhttp)
    implementation(libs.okhttp.logging)
    api(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.dagger)
    ksp(libs.dagger.compiler)
}
