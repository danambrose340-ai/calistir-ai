plugins {
    id("calistir.kotlin.jvm")
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:model"))
    testImplementation(libs.kotlin.test.junit)
    testImplementation(libs.junit)
}
