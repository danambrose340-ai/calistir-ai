plugins {
    id("calistir.android.library")
}

android {
    namespace = "ai.billing"
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
    implementation(project(":core:common"))
    implementation(project(":core:model"))
    implementation(project(":relay:contract"))
    testImplementation(libs.kotlin.test.junit)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
