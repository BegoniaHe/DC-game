// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.spotless)
}

// Mirrors the [*.{kt,kts}] section of .editorconfig. Spotless does not pick that file up on
// its own, and ktlint would otherwise fall back to its built-in defaults.
val ktlintProperties =
    mapOf(
        "ktlint_code_style" to "ktlint_official",
        "max_line_length" to "100",
        // Compose composables are PascalCase by convention; without this ktlint's function-naming
        // rule rejects every @Composable.
        "ktlint_function_naming_ignore_when_annotated_with" to "Composable",
    )

spotless {
    kotlin {
        target("app/src/**/*.kt")
        ktlint().editorConfigOverride(ktlintProperties)
    }
    kotlinGradle {
        target("*.gradle.kts", "app/*.gradle.kts")
        ktlint().editorConfigOverride(ktlintProperties)
    }
    format("misc") {
        target("**/*.md", "**/*.yml", "**/*.yaml", "**/*.toml")
        targetExclude("**/build/**", "**/.gradle/**", "**/.artifacts/**")
        trimTrailingWhitespace()
        endWithNewline()
    }
}
