plugins {
    id("calistir.android.feature")
}

android {
    namespace = "ai.feature.leakreport"
}

val cryptoHost = project(":core:crypto").layout.buildDirectory.dir("rust/host")
tasks.withType<Test>().configureEach {
    dependsOn(":core:crypto:copyHostLib")
    systemProperty("calistir.crypto.hostLibDir", cryptoHost.get().asFile.absolutePath)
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
