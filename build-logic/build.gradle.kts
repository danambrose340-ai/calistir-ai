plugins {
    `kotlin-dsl`
}

group = "ai.calistir.buildlogic"

dependencies {
    implementation(libs.agp)
    implementation(libs.kotlin.gradle.plugin)
    implementation(libs.detekt.gradle.plugin)
}

gradlePlugin {
    plugins {
        register("androidLibrary") {
            id = "calistir.android.library"
            implementationClass = "ai.calistir.buildlogic.AndroidLibraryConvention"
        }
        register("androidCompose") {
            id = "calistir.android.compose"
            implementationClass = "ai.calistir.buildlogic.AndroidComposeConvention"
        }
        register("androidFeature") {
            id = "calistir.android.feature"
            implementationClass = "ai.calistir.buildlogic.AndroidFeatureConvention"
        }
        register("androidApp") {
            id = "calistir.android.app"
            implementationClass = "ai.calistir.buildlogic.AndroidAppConvention"
        }
        register("kotlinJvm") {
            id = "calistir.kotlin.jvm"
            implementationClass = "ai.calistir.buildlogic.KotlinJvmConvention"
        }
    }
}
