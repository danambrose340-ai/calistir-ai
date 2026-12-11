plugins {
    id("calistir.android.library")
}

android {
    namespace = "ai.billing"
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:model"))
    implementation(project(":relay:contract"))
    testImplementation(libs.kotlin.test.junit)
    testImplementation(libs.junit)
}
