pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "calistir-ai"

include(
    ":app",
    ":core:common",
    ":core:model",
    ":core:crypto",
    ":core:storage",
    ":design:tokens",
    ":design:themes",
    ":design:components",
    ":engine:mode",
    ":engine:reply",
    ":engine:place",
    ":engine:route",
    ":engine:arrival",
    ":feature:lock",
    ":feature:deck",
    ":feature:ledger",
    ":feature:arrival",
    ":feature:corridor",
    ":feature:map",
    ":feature:settings",
    ":feature:onboarding",
    ":feature:leakreport",
    ":adapter:sms",
    ":adapter:whatsapp",
    ":adapter:messenger",
    ":adapter:signal",
    ":adapter:telegram",
    ":relay:contract",
    ":billing",
    ":test:fixtures",
    ":test:screenshot",
)
