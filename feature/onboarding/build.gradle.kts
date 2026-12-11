plugins {
    id("calistir.android.feature")
}

android {
    namespace = "ai.feature.onboarding"
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:model"))
    implementation(project(":billing"))
    implementation(project(":design:components"))
    testImplementation(libs.kotlin.test.junit)
    testImplementation(libs.junit)
}
