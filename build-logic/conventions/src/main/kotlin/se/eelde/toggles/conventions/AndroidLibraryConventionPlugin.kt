package se.eelde.toggles.conventions

import com.android.build.api.dsl.LibraryExtension
import com.gradleup.tapmoc.configureJavaCompatibility
import com.gradleup.tapmoc.configureKotlinCompatibility
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension
import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation
import se.eelde.toggles.conventions.configurations.configureKotlinAndroid
import se.eelde.toggles.conventions.configurations.libs

class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            apply(plugin = "com.android.library")
            apply(plugin = "toggles.android.lint")
            apply(plugin = "toggles.detekt.library")
            apply(plugin = "toggles.dagp")
            apply(plugin = "org.jetbrains.dokka")
            apply(plugin = "com.vanniktech.maven.publish")

            extensions.configure<LibraryExtension> {
                configureKotlinAndroid(commonExtension = this, enableExplicitApi = false)

                // Only the app's Compose dependencies require the newer minor SDK.
                defaultConfig.aarMetadata.minCompileSdk {
                    version = release(37)
                }

                publishing {
                    multipleVariants {
                        allVariants()
                        withSourcesJar()
                        withJavadocJar()
                    }
                }
            }

            configureJavaCompatibility(8)
            configureKotlinCompatibility(
                libs.findVersion("kotlinCompatibility").get().requiredVersion
            )

            extensions.configure<KotlinAndroidProjectExtension> {
                @OptIn(ExperimentalAbiValidation::class)
                abiValidation()

                // Kotlin 2.5 deprecates 2.2, the oldest language level we can still publish for consumers.
                compilerOptions.freeCompilerArgs.addAll(
                    "-Xsuppress-version-warnings",
                    "-Xannotation-default-target=param-property",
                )
            }

            tasks.withType(Test::class.java) {
                failOnNoDiscoveredTests.set(false)
            }
        }
    }
}