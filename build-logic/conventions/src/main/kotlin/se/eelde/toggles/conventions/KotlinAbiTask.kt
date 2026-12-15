package se.eelde.toggles.conventions

import com.android.build.api.artifact.SingleArtifact
import com.android.build.api.variant.LibraryAndroidComponentsExtension
import org.gradle.api.DefaultTask
import org.gradle.api.Project
import org.gradle.api.file.ArchiveOperations
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.Classpath
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.register
import org.gradle.work.DisableCachingByDefault
import org.jetbrains.kotlin.buildtools.api.ExperimentalBuildToolsApi
import org.jetbrains.kotlin.buildtools.api.KotlinToolchains
import org.jetbrains.kotlin.buildtools.api.abi.AbiValidationToolchain.Companion.abiValidation
import org.jetbrains.kotlin.buildtools.api.abi.compareAbiTextFilesOperation
import org.jetbrains.kotlin.buildtools.api.abi.dumpJvmAbiToStringOperation
import se.eelde.toggles.conventions.configurations.libs
import javax.inject.Inject

// AGP's built-in Kotlin doesn't wire the release compilation into KGP's abiValidation().
// Run the same Kotlin ABI toolchain on the classes actually shipped in the release AAR.
internal fun Project.configureKotlinAbi() {
    val tools = configurations.detachedConfiguration(
        libs.findLibrary("org.jetbrains.kotlin.kotlin.build.tools.impl").orElseThrow().get()
    )
    val baseline = layout.projectDirectory.file("api/$name.api")
    val actual = layout.buildDirectory.file("kotlin/abi/$name.api")
    extensions.configure<LibraryAndroidComponentsExtension> {
        onVariants(selector().withBuildType("release")) { variant ->
            val releaseAar = variant.artifacts.get(SingleArtifact.AAR)
            val verify = tasks.register<KotlinAbiTask>("checkKotlinAbi") {
                group = "verification"
                description = "Compare the release AAR's Kotlin ABI with the checked-in API."
                toolsClasspath.from(tools)
                aar.set(releaseAar)
                reference.set(baseline)
                dump.set(actual)
            }
            tasks.named("check") { dependsOn(verify) }
            tasks.register<KotlinAbiTask>("updateKotlinAbi") {
                group = "verification"
                description = "Update the checked-in API from the release AAR."
                toolsClasspath.from(tools)
                aar.set(releaseAar)
                dump.set(baseline)
            }
        }
    }
}

@DisableCachingByDefault(because = "Updating a tracked API file should use the local release AAR")
abstract class KotlinAbiTask : DefaultTask() {
    @get:Inject
    abstract val archives: ArchiveOperations

    @get:Classpath
    abstract val toolsClasspath: ConfigurableFileCollection

    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val aar: RegularFileProperty

    @get:Optional
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val reference: RegularFileProperty

    @get:OutputFile
    abstract val dump: RegularFileProperty

    @OptIn(ExperimentalBuildToolsApi::class)
    @TaskAction
    fun runValidation() {
        val classes = archives.zipTree(aar).matching { include("classes.jar") }.singleFile
        val tools = KotlinToolchains.loadImplementation(toolsClasspath.map { it.toPath() })
        tools.createBuildSession().use { session ->
            val text = StringBuilder()
            session.executeOperation(tools.abiValidation.dumpJvmAbiToStringOperation(text, listOf(classes.toPath())))
            check(text.isNotBlank()) { "No public ABI found in ${aar.get().asFile.name}" }
            val output = dump.get().asFile
            output.writeText(text.trimEnd().toString() + "\n")

            reference.orNull?.asFile?.let { expected ->
                val diff = StringBuilder()
                session.executeOperation(
                    tools.abiValidation.compareAbiTextFilesOperation(diff, expected.toPath(), output.toPath())
                )
                check(diff.isEmpty()) {
                    "Release ABI changed. Review the diff before running ${path.substringBeforeLast(':')}:updateKotlinAbi\n$diff"
                }
            }
        }
    }
}
