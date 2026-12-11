plugins {
    id("calistir.android.feature")
}

android {
    namespace = "ai.feature.arrival"
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:model"))
    implementation(project(":engine:arrival"))
    implementation(project(":design:components"))
    testImplementation(libs.kotlin.test.junit)
    testImplementation(libs.junit)
}
