plugins {
    id("calistir.android.feature")
}

android {
    namespace = "ai.feature.corridor"
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:model"))
    implementation(project(":engine:route"))
    implementation(project(":engine:place"))
    implementation(project(":design:components"))
    testImplementation(libs.kotlin.test.junit)
    testImplementation(libs.junit)
}
