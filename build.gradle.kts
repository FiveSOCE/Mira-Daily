import java.net.URI
import java.security.MessageDigest

plugins { java }

group = "com.mira"
version = "0.1.3"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.extendedclip.com/content/repositories/placeholderapi/")
}

val miraCoreVersion = "0.6.1-1.18.2"
val miraCoreSha256 = "33cc05b6e3157a14d3ce30398d370bd41bb7b5967c60f8c284343d9a77c398b6"
val miraCoreJar = layout.projectDirectory.file("libs/MiraCore_1.18.2.jar").asFile

val miraLeaderboardsVersion = "0.1.2-1.18.2"
val miraLeaderboardsSha256 = "8c6eec5f60a52741038c3fdb027c42f5a08a621b8149c558a13befc9fa7592fb"
val miraLeaderboardsJar = layout.projectDirectory.file("libs/MiraLeaderboards_1.18.2.jar").asFile

fun sha256(file: File): String {
    val digest = MessageDigest.getInstance("SHA-256")
    return digest.digest(file.readBytes()).joinToString("") { byte -> "%02x".format(byte) }
}

val downloadMiraCore by tasks.registering {
    doLast {
        if (miraCoreJar.exists() && sha256(miraCoreJar) == miraCoreSha256) return@doLast
        miraCoreJar.parentFile.mkdirs()
        URI("https://github.com/FiveSOCE/Mira-core/releases/download/dev-1.18.2/MiraCore_1.18.2.jar").toURL().openStream().use { input ->
            miraCoreJar.outputStream().use { output -> input.copyTo(output) }
        }
        check(sha256(miraCoreJar) == miraCoreSha256) { "Downloaded MiraCore JAR failed SHA-256 verification" }

        if (!miraLeaderboardsJar.exists() || sha256(miraLeaderboardsJar) != miraLeaderboardsSha256) {
            miraLeaderboardsJar.parentFile.mkdirs()
            URI("https://github.com/FiveSOCE/Mira-Leaderboards/releases/download/dev-1.18.2/MiraLeaderboards_1.18.2.jar").toURL().openStream().use { input ->
                miraLeaderboardsJar.outputStream().use { output -> input.copyTo(output) }
            }
            check(sha256(miraLeaderboardsJar) == miraLeaderboardsSha256) { "Downloaded MiraLeaderboards JAR failed SHA-256 verification" }
        }
    }
}

val paperApiVersion = providers.gradleProperty("paperApiVersion").orElse("1.18.2-R0.1-SNAPSHOT")
val compileJavaVersion = providers.gradleProperty("compileJavaVersion").map(String::toInt).orElse(17)
val bytecodeJavaVersion = providers.gradleProperty("bytecodeJavaVersion").map(String::toInt).orElse(17)

dependencies {
    compileOnly("io.papermc.paper:paper-api:${paperApiVersion.get()}")
    compileOnly("me.clip:placeholderapi:2.11.6")
    compileOnly(files(miraCoreJar))
    compileOnly(files(miraLeaderboardsJar))
}

java { toolchain.languageVersion.set(JavaLanguageVersion.of(compileJavaVersion.get())) }

tasks.withType<JavaCompile>().configureEach {
    dependsOn(downloadMiraCore)
    options.encoding = "UTF-8"
    options.release.set(bytecodeJavaVersion.get())
}

tasks.jar { archiveFileName.set("MiraDaily_1.18.2.jar") }

tasks.processResources { filesMatching("plugin.yml") { expand("version" to project.version) } }
