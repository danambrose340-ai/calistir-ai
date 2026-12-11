plugins {
    id("calistir.kotlin.jvm")
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:model"))
    implementation(project(":engine:place"))
    implementation(project(":engine:mode"))
    testImplementation(libs.kotlin.test.junit)
    testImplementation(libs.junit)
}
