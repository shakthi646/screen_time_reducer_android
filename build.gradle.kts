plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.ksp) apply false
    alias(libs.plugins.hilt) apply false
}

val hiltVersion = libs.versions.hilt.get()

// :billing-sdk hardcodes Hilt 2.59.2, whose Gradle plugin requires AGP 9, and that
// version leaks onto the app's runtime classpath through the project dependency.
// Pin every Hilt artifact in every module to the host's version so the compiler
// that generates the Hilt_* classes and the runtime they call into cannot drift
// apart — a skew surfaces at javac as "cannot find symbol getSavedStateHandleHolder()".
subprojects {
    configurations.configureEach {
        resolutionStrategy.eachDependency {
            if (requested.group == "com.google.dagger" && requested.name.startsWith("hilt-")) {
                useVersion(hiltVersion)
            }
        }
    }
}

// The :billing-sdk module lives in a separate repository and is written for a host
// on AGP 9, which ships Kotlin support built in — so its own build file deliberately
// does not apply the standalone Kotlin Android plugin. This project is still on
// AGP 8, where that means the module's .kt sources are skipped silently and it
// publishes an empty classes.jar. Applying the plugin here keeps the SDK repo
// untouched and buildable on both hosts.
project(":billing-sdk") {
    apply(plugin = "org.jetbrains.kotlin.android")

    // The module sets Java 17 in compileOptions and relies on AGP 9 to derive the
    // Kotlin JVM target from it; the standalone plugin needs it stated explicitly.
    extensions.configure<org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension> {
        compilerOptions.jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }

    // The module pins compileSdk 35, whose core-for-system-modules.jar the JDK in
    // use here cannot run through jlink. Match the app's compileSdk instead.
    // Deferred to afterEvaluate: the module's own android { } block sets compileSdk
    // while being evaluated, and would overwrite a value set any earlier.
    afterEvaluate {
        extensions.configure<com.android.build.gradle.LibraryExtension> {
            compileSdk = 36
        }
    }
}
