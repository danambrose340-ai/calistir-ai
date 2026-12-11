plugins {
    id("calistir.android.compose")
}

android {
    namespace = "ai.design.components"
}

dependencies {
    implementation(project(":design:tokens"))
    implementation(project(":design:themes"))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.material3)
    implementation(libs.compose.ui.tooling.preview)
    testImplementation(libs.kotlin.test.junit)
    testImplementation(libs.junit)
}
