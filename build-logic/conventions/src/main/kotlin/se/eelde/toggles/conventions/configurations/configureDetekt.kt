package se.eelde.toggles.conventions.configurations

import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.DetektExtension
import dev.detekt.gradle.plugin.DetektPlugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType

internal fun Project.configureDetekt(libraryRules: Boolean) {
    with(pluginManager) {
        apply(DetektPlugin::class.java)
    }

    dependencies {
        add(
            "detektPlugins",
            libs.findLibrary("dev.detekt.detekt.rules.ktlint.wrapper").get()
        )
        if (libraryRules) {
            add(
                "detektPlugins",
                libs.findLibrary("dev.detekt.detekt.rules.libraries").get()
            )
        }
    }

    extensions.configure<DetektExtension> {
        buildUponDefaultConfig.set(true)
        config.setFrom(rootProject.file("config/detekt/detekt.yml"))
        parallel.set(true)
        basePath.set(layout.projectDirectory)
    }

    tasks.withType<Detekt>().configureEach {
        reports {
            html.required.set(true)
        }
        exclude {
            it.file.absolutePath.contains("build/")
        }
    }
}
