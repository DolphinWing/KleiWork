import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction
import org.gradle.process.ExecOperations
import java.io.File
import java.security.MessageDigest
import java.util.Locale
import javax.inject.Inject

/** Packages the Compose Desktop app image into a Windows Inno Setup 6 installer. */
abstract class PackageInnoSetupTask : DefaultTask() {
    @get:Inject
    abstract val execOperations: ExecOperations

    @get:Input
    abstract val appName: Property<String>

    @get:Input
    abstract val appVersion: Property<String>

    @get:Input
    abstract val appPublisher: Property<String>

    @get:Input
    abstract val appDescription: Property<String>

    @get:Input
    abstract val appCopyright: Property<String>

    @get:Input
    abstract val isccPathOverride: Property<String>

    @get:InputDirectory
    abstract val appImageDir: DirectoryProperty

    @get:InputFile
    abstract val issFile: RegularFileProperty

    @get:InputFile
    abstract val iconFile: RegularFileProperty

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun buildInstaller() {
        val osName = System.getProperty("os.name") ?: ""
        if (!osName.startsWith("Windows", ignoreCase = true)) {
            throw GradleException("packageInnoSetup is only supported on Windows (current OS: $osName).")
        }

        val name = appName.get()
        val srcDir = appImageDir.get().asFile
        val exeFile = File(srcDir, "$name.exe")
        if (!exeFile.isFile) {
            throw GradleException("Packaged app executable not found: ${exeFile.absolutePath}")
        }

        val runtimeReleaseFile = File(srcDir, "runtime/release")
        if (!runtimeReleaseFile.isFile) {
            throw GradleException("Bundled runtime release file not found: ${runtimeReleaseFile.absolutePath}")
        }
        val releaseContent = runtimeReleaseFile.readText()
        if (!releaseContent.contains("java.net.http")) {
            throw GradleException(
                "Bundled runtime is missing required module 'java.net.http' in ${runtimeReleaseFile.absolutePath}:\n$releaseContent"
            )
        }

        val iscc = locateIscc(isccPathOverride.orNull?.trim().orEmpty())
        val outDir = outputDir.get().asFile
        if (!outDir.exists() && !outDir.mkdirs()) {
            throw GradleException("Failed to create installer output directory: ${outDir.absolutePath}")
        }

        val ver = appVersion.get()
        val publisher = appPublisher.get()
        val desc = appDescription.get()
        val copy = appCopyright.get()
        val iss = issFile.get().asFile
        val icon = iconFile.get().asFile
        val hasZhTwLang = File(iscc.parentFile, "Languages/ChineseTraditional.isl").isFile

        val args = buildList {
            add(iscc.absolutePath)
            add("/Qp")
            add("/DAppName=$name")
            add("/DAppVersion=$ver")
            add("/DAppPublisher=$publisher")
            add("/DAppDescription=$desc")
            add("/DAppCopyright=$copy")
            add("/DSourceDir=${srcDir.absolutePath}")
            add("/DOutputDir=${outDir.absolutePath}")
            add("/DIconFile=${icon.absolutePath}")
            if (hasZhTwLang) {
                add("/DHasZhTwLang")
            }
            add(iss.absolutePath)
        }

        logger.lifecycle("Compiling Inno Setup installer using ${iscc.absolutePath} (zh-TW=${hasZhTwLang})")
        execOperations.exec {
            commandLine(args)
        }

        val installerFile = File(outDir, "$name-Setup-$ver.exe")
        if (!installerFile.isFile) {
            throw GradleException("Expected installer was not produced: ${installerFile.absolutePath}")
        }

        val sizeMb = String.format(Locale.US, "%.2f", installerFile.length() / (1024.0 * 1024.0))
        val digest = MessageDigest.getInstance("SHA-256")
        installerFile.inputStream().use { input ->
            val buffer = ByteArray(8192)
            while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                digest.update(buffer, 0, read)
            }
        }
        val sha256 = digest.digest().joinToString("") { "%02x".format(it) }

        logger.lifecycle("Installer ready: ${installerFile.absolutePath}")
        logger.lifecycle("Size: $sizeMb MB | SHA-256: $sha256")
    }

    private fun locateIscc(overridePath: String): File {
        if (overridePath.isNotEmpty()) {
            val candidate = File(overridePath)
            if (candidate.isFile) return candidate
            throw GradleException("Specified ISCC.exe not found at: $overridePath")
        }

        val pathEnv = System.getenv("PATH").orEmpty()
        for (dir in pathEnv.split(File.pathSeparator)) {
            if (dir.isBlank()) continue
            val candidate = File(dir.trim(), "ISCC.exe")
            if (candidate.isFile) return candidate
        }

        val defaultDirs = listOfNotNull(
            System.getenv("ProgramFiles(x86)")?.let { File(it, "Inno Setup 6/ISCC.exe") },
            System.getenv("ProgramFiles")?.let { File(it, "Inno Setup 6/ISCC.exe") },
            System.getenv("LOCALAPPDATA")?.let { File(it, "Programs/Inno Setup 6/ISCC.exe") },
        )
        defaultDirs.firstOrNull { it.isFile }?.let { return it }

        throw GradleException(
            "Unable to locate Inno Setup 6 ISCC.exe. Pass -PisccPath=... or set ISCC_PATH environment variable."
        )
    }
}
