plugins {
    id("calistir.android.compose")
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "ai.test.screenshot"
    testOptions.unitTests.isIncludeAndroidResources = true
}

roborazzi {
    outputDir.set(file("src/test/screenshots"))
}

dependencies {
    implementation(project(":app"))
    implementation(project(":core:model"))
    implementation(project(":design:tokens"))
    implementation(project(":design:themes"))
    implementation(project(":design:components"))
    implementation(project(":feature:lock"))
    implementation(project(":feature:deck"))
    implementation(project(":feature:ledger"))
    implementation(project(":feature:arrival"))
    implementation(project(":feature:corridor"))
    implementation(project(":feature:map"))
    implementation(project(":feature:settings"))
    implementation(project(":feature:onboarding"))
    implementation(project(":feature:leakreport"))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    testImplementation(libs.compose.ui.test.junit4)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.roborazzi.junit.rule)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.test.ext.junit)
    testImplementation(libs.kotlin.test.junit)
    testImplementation(libs.junit)
    debugImplementation(libs.compose.ui.test.manifest)
    releaseImplementation(libs.compose.ui.test.manifest)
}
