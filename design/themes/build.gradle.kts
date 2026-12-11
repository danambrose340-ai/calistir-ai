plugins {
    id("calistir.android.compose")
}

android {
    namespace = "ai.design.themes"
}

dependencies {
    implementation(project(":design:tokens"))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.ui.graphics)
    testImplementation(libs.kotlin.test.junit)
    testImplementation(libs.junit)
}
