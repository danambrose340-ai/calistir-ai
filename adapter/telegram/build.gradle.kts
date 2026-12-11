plugins {
    id("calistir.android.library")
}

android {
    namespace = "ai.adapter.telegram"
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:model"))
    testImplementation(libs.kotlin.test.junit)
    testImplementation(libs.junit)
}
