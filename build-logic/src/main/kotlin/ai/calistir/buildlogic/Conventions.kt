package ai.calistir.buildlogic

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.LibraryExtension
import io.gitlab.arturbosch.detekt.Detekt
import io.gitlab.arturbosch.detekt.extensions.DetektExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

private const val MIN_SDK = 29

private fun composeBom() = "androidx.compose:compose-bom:2025.12.01"

private fun Project.versionProps() = Triple(
    providers.gradleProperty("calistir.sdk.min").getOrElse("$MIN_SDK").toInt(),
    providers.gradleProperty("calistir.sdk.target").getOrElse("36").toInt(),
    providers.gradleProperty("calistir.sdk.compile").getOrElse("36").toInt(),
)

private fun Project.commonTooling() {
    configurations.configureEach {
        resolutionStrategy.cacheChangingModulesFor(0, "seconds")
    }
    tasks.withType<Test>().configureEach {
        maxParallelForks = (Runtime.getRuntime().availableProcessors() / 2).coerceAtLeast(1)
        testLogging {
            events("failed")
            exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        }
    }
    applyDetekt()
}

private fun Project.applyDetekt() {
    pluginManager.apply("io.gitlab.arturbosch.detekt")
    extensions.configure<DetektExtension> {
        buildUponDefaultConfig = false
        parallel = true
        config.setFrom(rootProject.file("config/detekt/detekt.yml"))
        source.setFrom(files("src/main/kotlin", "src/test/kotlin"))
    }
    tasks.withType<Detekt>().configureEach {
        jvmTarget = "17"
        reports {
            html.required.set(true)
            xml.required.set(true)
            txt.required.set(false)
            sarif.required.set(true)
            md.required.set(false)
        }
    }
}

private fun KotlinAndroidProjectExtension.compiler() {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
        freeCompilerArgs.addAll("-Xjvm-default=all", "-opt-in=kotlin.RequiresOptIn")
    }
}

private fun KotlinJvmProjectExtension.compiler() {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
        freeCompilerArgs.addAll("-Xjvm-default=all", "-opt-in=kotlin.RequiresOptIn")
    }
}

private fun Project.androidLibrary(id: String) {
    pluginManager.apply("com.android.library")
    pluginManager.apply("org.jetbrains.kotlin.android")
    val (min, target, compile) = versionProps()
    extensions.configure<LibraryExtension> {
        namespace = id
        compileSdk = compile
        defaultConfig {
            minSdk = min
            targetSdk = target
            testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
            consumerProguardFiles("consumer-rules.pro")
        }
        compileOptions {
            sourceCompatibility = JavaVersion.VERSION_17
            targetCompatibility = JavaVersion.VERSION_17
        }
        testOptions.unitTests.isIncludeAndroidResources = true
        testOptions.unitTests.isReturnDefaultValues = true
        lint {
            abortOnError = true
            checkDependencies = true
        }
        buildFeatures.buildConfig = false
    }
    extensions.configure<KotlinAndroidProjectExtension> { compiler() }
    commonTooling()
}

class AndroidLibraryConvention : Plugin<Project> {
    override fun apply(target: Project) {
        target.androidLibrary("ai.calistir.${target.name.replace('-', '.')}")
    }
}

class AndroidComposeConvention : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
        pluginManager.apply("calistir.android.library")
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
        extensions.configure<LibraryExtension> {
            buildFeatures.compose = true
            buildFeatures.buildConfig = true
        }
        dependencies.add("implementation", dependencies.platform(composeBom()))
        dependencies.add("implementation", "androidx.compose.runtime:runtime")
        dependencies.add("implementation", "androidx.compose.ui:ui")
        dependencies.add("implementation", "androidx.compose.foundation:foundation")
        commonTooling()
        }
    }
}

class AndroidFeatureConvention : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("calistir.android.compose")
            dependencies.add("implementation", project(":design:tokens"))
            dependencies.add("implementation", project(":design:themes"))
        }
    }
}

class AndroidAppConvention : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
        pluginManager.apply("com.android.application")
        pluginManager.apply("org.jetbrains.kotlin.android")
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
        val (min, target, compile) = versionProps()
        extensions.configure<ApplicationExtension> {
            namespace = "ai.calistir.app"
            compileSdk = compile
            defaultConfig {
                buildConfigField("boolean", "DEMO", "false")
                applicationId = "ai.calistir"
                this.minSdk = min
                this.targetSdk = target
                versionCode = providers.gradleProperty("calistir.versionCode").getOrElse("1").toInt()
                versionName = providers.gradleProperty("calistir.versionName").getOrElse("0.1.0")
                testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
            }
            compileOptions {
                sourceCompatibility = JavaVersion.VERSION_17
                targetCompatibility = JavaVersion.VERSION_17
            }
            buildFeatures.compose = true
            buildFeatures.buildConfig = true
            val propsFile = rootProject.file("release/keystore.properties")
            val props = java.util.Properties()
            if (propsFile.exists()) propsFile.inputStream().use(props::load)
            val releaseStore = System.getenv("CALISTIR_KEYSTORE") ?: props.getProperty("storeFile")
            signingConfigs {
                if (releaseStore != null) {
                    create("release") {
                        storeFile = rootProject.file(releaseStore)
                        storePassword = System.getenv("CALISTIR_KEYSTORE_PASSWORD")
                            ?: props.getProperty("storePassword")
                        keyAlias = System.getenv("CALISTIR_KEY_ALIAS")
                            ?: props.getProperty("keyAlias") ?: "calistir"
                        keyPassword = System.getenv("CALISTIR_KEY_PASSWORD")
                            ?: props.getProperty("keyPassword")
                    }
                }
            }
            buildTypes {
                getByName("debug") {
                    applicationIdSuffix = ".debug"
                    isMinifyEnabled = false
                    isDebuggable = true
                    // Separate suffix makes debug and release install side by side.
                    signingConfig = signingConfigs.getByName("debug")
                }
                create("demo") {
                    initWith(getByName("release"))
                    buildConfigField("boolean", "DEMO", "true")
                    matchingFallbacks += "release"
                    applicationIdSuffix = ".demo"
                    isDebuggable = true
                    versionNameSuffix = "-demo"
                    signingConfig = signingConfigs.findByName("release")
                        ?: signingConfigs.getByName("debug")
                }
                getByName("release") {
                    isMinifyEnabled = true
                    isShrinkResources = true
                    isDebuggable = false
                    signingConfig = signingConfigs.findByName("release")
                        ?: signingConfigs.getByName("debug")
                    proguardFiles(
                        getDefaultProguardFile("proguard-android-optimize.txt"),
                        "proguard-rules.pro",
                    )
                    testProguardFiles("proguard-test.pro")
                }
            }
            testOptions.unitTests.isIncludeAndroidResources = true
            testOptions.unitTests.isReturnDefaultValues = true
            // Instrumented suites run the minified, signed artifact.
            lint {
                abortOnError = true
                checkDependencies = true
            }
        }
        extensions.configure<KotlinAndroidProjectExtension> { compiler() }
        dependencies.add("implementation", dependencies.platform(composeBom()))
        dependencies.add("implementation", "androidx.compose.runtime:runtime")
        dependencies.add("implementation", "androidx.compose.ui:ui")
        dependencies.add("implementation", "androidx.compose.foundation:foundation")
        commonTooling()
        }
    }
}

class KotlinJvmConvention : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
        pluginManager.apply("org.jetbrains.kotlin.jvm")
        extensions.configure<KotlinJvmProjectExtension> { compiler() }
        extensions.configure<org.gradle.api.plugins.JavaPluginExtension> {
            sourceCompatibility = JavaVersion.VERSION_17
            targetCompatibility = JavaVersion.VERSION_17
        }
        commonTooling()
        }
    }
}
