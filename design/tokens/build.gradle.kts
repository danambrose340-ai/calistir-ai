plugins {
    id("calistir.android.compose")
}

android {
    namespace = "ai.design.tokens"
}

dependencies {
    implementation(project(":core:model"))
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.ui.graphics)
    testImplementation(libs.kotlin.test.junit)
    testImplementation(libs.junit)
}
