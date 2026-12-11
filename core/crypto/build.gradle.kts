plugins {
    id("calistir.android.library")
}

android {
    namespace = "ai.core.crypto"
    sourceSets.getByName("main").jniLibs.srcDir("src/main/jniLibs")
}

val rustDir = layout.projectDirectory.dir("rust")
val jniLibs = layout.projectDirectory.dir("src/main/jniLibs")

val buildRust by tasks.registering(Exec::class) {
    group = "rust"
    description = "Cross-compile the crypto core for arm64-v8a and x86_64."
    workingDir(rustDir)
    commandLine("cargo", "ndk", "-t", "arm64-v8a", "-t", "x86_64", "-o", jniLibs.asFile.absolutePath, "build", "--release")
}

val buildRustHost by tasks.registering(Exec::class) {
    group = "rust"
    description = "Build the host cdylib for JVM unit tests."
    workingDir(rustDir)
    commandLine("cargo", "build", "-p", "calistir-crypto-jni")
}

val copyHostLib by tasks.registering(Copy::class) {
    dependsOn(buildRustHost)
    from(rustDir.dir("target/debug"))
    include("libcalistir_crypto.so", "libcalistir_crypto.dylib", "calistir_crypto.dll")
    into(layout.buildDirectory.dir("rust/host"))
}

tasks.named("preBuild") { dependsOn(buildRust) }
tasks.withType<Test>().configureEach {
    dependsOn(copyHostLib)
    systemProperty("calistir.crypto.hostLibDir", layout.buildDirectory.dir("rust/host").get().asFile.absolutePath)
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:model"))
    implementation(libs.kotlinx.coroutines.core)
    testImplementation(libs.kotlin.test.junit)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.test.ext.junit)
}
