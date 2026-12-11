plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.roborazzi) apply false
}

// ---------------------------------------------------------------------------
// Module graph enforcement (ADR-006): a module may only depend on modules in
// its allowed layer set. Add an edge here *and* to docs/architecture.md.
// ---------------------------------------------------------------------------
val design = setOf(":design:tokens", ":design:themes", ":design:components")
val core = setOf(":core:common", ":core:model")
val engines = setOf(
    ":engine:mode", ":engine:reply", ":engine:place", ":engine:route", ":engine:arrival",
)
val storage = setOf(":core:storage")
val crypto = setOf(":core:crypto")
val features = setOf(
    ":feature:lock", ":feature:deck", ":feature:ledger", ":feature:arrival",
    ":feature:corridor", ":feature:map", ":feature:settings", ":feature:onboarding",
    ":feature:leakreport",
)
val adapters = setOf(
    ":adapter:sms", ":adapter:whatsapp", ":adapter:messenger",
    ":adapter:signal", ":adapter:telegram",
)

val allowedEdges: Map<String, Set<String>> = buildMap {
    put(":core:common", emptySet())
    put(":core:model", setOf(":core:common"))
    put(":core:crypto", core)
    put(":core:storage", core + crypto)
    put(":design:tokens", setOf(":core:model"))
    put(":design:themes", setOf(":design:tokens", ":core:model"))
    put(":design:components", setOf(":design:tokens", ":design:themes"))
    engines.forEach { engine ->
        put(
            engine,
            core + engines.filter { it != engine && it != ":engine:route" } +
                if (engine == ":engine:route") setOf(":engine:place") else emptySet(),
        )
    }
    put(":feature:lock", core + crypto + storage + design + setOf(":relay:contract"))
    put(":feature:deck", core + setOf(":engine:reply") + design)
    put(":feature:ledger", core + storage + design)
    put(":feature:arrival", core + setOf(":engine:arrival") + design)
    put(":feature:corridor", core + setOf(":engine:route", ":engine:place") + design)
    put(":feature:map", core + setOf(":engine:route") + design)
    put(":feature:settings", core + storage + crypto + setOf(":relay:contract") + design)
    put(":feature:onboarding", core + setOf(":billing") + design)
    put(":feature:leakreport", core + storage + crypto + design)
    adapters.forEach { put(it, core) }
    put(":relay:contract", core)
    put(":billing", core + setOf(":relay:contract"))
    put(":test:fixtures", core)
    put(":test:screenshot", design + features + setOf(":core:model", ":app"))
    put(":app", core + design + engines + storage + crypto + features + adapters +
        setOf(":relay:contract", ":billing"))
}

val graphViolations = mutableListOf<String>()

subprojects {
    afterEvaluate {
        if (path in allowedEdges) {
            val allowed = allowedEdges.getValue(path)
            configurations
                .filter { it.name.startsWith("implementation") || it.name.startsWith("api") }
                .forEach { cfg ->
                    cfg.dependencies
                        .filterIsInstance<ProjectDependency>()
                        .map { it.path }
                        .filter { it in allowedEdges && it !in allowed && it != path }
                        .forEach { dep ->
                            graphViolations += "$path -> $dep (allowed: ${allowed.sorted().joinToString().ifEmpty { "none" }})"
                        }
                }
        }
    }
}

val checkModuleGraph by tasks.registering {
    group = "verification"
    description = "Fail when a module depends outside its allowed layer."
    doLast {
        val unique = graphViolations.distinct().sorted()
        if (unique.isNotEmpty()) {
            throw GradleException(
                "Module graph violations:\n" + unique.joinToString("\n") { "  $it" },
            )
        }
        logger.lifecycle("module graph OK (${allowedEdges.size} modules checked)")
    }
}

val detektAll by tasks.registering {
    group = "verification"
    description = "Aggregate detekt over every module."
    dependsOn(provider { subprojects.mapNotNull { sub -> sub.tasks.findByName("detekt")?.path } })
}

val testAll by tasks.registering {
    group = "verification"
    dependsOn(provider { subprojects.mapNotNull { sub -> sub.tasks.findByName("test")?.path } })
}

val assembleAll by tasks.registering {
    group = "verification"
    dependsOn(provider { subprojects.mapNotNull { sub -> sub.tasks.findByName("assembleDebug")?.path } })
}

fun pythonTask(name: String, script: String) = tasks.register<Exec>(name) {
    group = "verification"
    commandLine("python3", "scripts/$script")
}

val detokenLint = pythonTask("detokenLint", "detoken_lint.py")
val contrastLint = pythonTask("contrastLint", "contrast_lint.py")
val secretScan = pythonTask("secretScan", "secret_scan.py")
val materialLint = pythonTask("materialLint", "material_lint.py")
val radiusLint = pythonTask("radiusLint", "radius_lint.py")
val textOverflowLint = pythonTask("textOverflowLint", "text_overflow_lint.py")
val bitmapContrast = pythonTask("bitmapContrast", "bitmap_contrast.py")
val layoutMetrics = pythonTask("layoutMetrics", "layout_metrics.py")
// Screenshots are written by the unit tests; never sample them mid-capture.
bitmapContrast.configure { dependsOn(testAll) }
layoutMetrics.configure { dependsOn(testAll) }

val rustTest by tasks.registering(Exec::class) {
    group = "verification"
    workingDir("core/crypto/rust")
    commandLine("cargo", "test", "--quiet")
}

val rustClippy by tasks.registering(Exec::class) {
    group = "verification"
    workingDir("core/crypto/rust")
    commandLine("cargo", "clippy", "--all-targets", "--", "-D", "warnings")
}

tasks.register("quality") {
    group = "verification"
    description = "Everything CI runs: build, tests, lint, graph, rust."
    dependsOn(
        "checkModuleGraph",
        "detektAll",
        detokenLint,
        contrastLint,
        bitmapContrast,
        layoutMetrics,
        secretScan,
        testAll,
        assembleAll,
        rustTest,
        rustClippy,
    )
}
