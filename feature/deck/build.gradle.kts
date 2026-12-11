plugins {
    id("calistir.android.feature")
}

android {
    namespace = "ai.feature.deck"
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:model"))
    implementation(project(":engine:reply"))
    implementation(project(":design:components"))
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    testImplementation(libs.kotlin.test.junit)
    testImplementation(libs.junit)
}
