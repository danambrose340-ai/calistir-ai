plugins {
    id("calistir.android.library")
}

android {
    namespace = "ai.core.storage"
}

val cryptoHost = project(":core:crypto").layout.buildDirectory.dir("rust/host")
tasks.withType<Test>().configureEach {
    dependsOn(":core:crypto:copyHostLib")
    systemProperty("calistir.crypto.hostLibDir", cryptoHost.get().asFile.absolutePath)
}

dependencies {
    androidTestImplementation(libs.junit)
    androidTestImplementation(libs.kotlin.test.junit)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    implementation(project(":core:common"))
    implementation(project(":core:model"))
    implementation(project(":core:crypto"))
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.sqlcipher)
    implementation(libs.androidx.sqlite)
    testImplementation(libs.kotlin.test.junit)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.test.ext.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
