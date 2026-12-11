plugins {
    id("calistir.android.feature")
}

android {
    namespace = "ai.feature.lock"
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:model"))
    implementation(project(":core:crypto"))
    implementation(project(":core:storage"))
    implementation(project(":design:components"))
    implementation(project(":design:themes"))
    implementation(libs.androidx.biometric)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.kotlin.test.junit)
    testImplementation(libs.junit)
}
