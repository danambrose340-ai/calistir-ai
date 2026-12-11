plugins {
    id("calistir.android.library")
}

android {
    namespace = "ai.core.storage"
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:model"))
    implementation(project(":core:crypto"))
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.sqlcipher)
    testImplementation(libs.kotlin.test.junit)
    testImplementation(libs.junit)
}
