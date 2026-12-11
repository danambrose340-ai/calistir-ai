plugins {
    id("calistir.android.feature")
}

android {
    namespace = "ai.feature.leakreport"
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:model"))
    implementation(project(":core:storage"))
    implementation(project(":core:crypto"))
    implementation(libs.kotlinx.coroutines.core)
    implementation(project(":design:components"))
    testImplementation(libs.kotlin.test.junit)
    testImplementation(libs.junit)
}
