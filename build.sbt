import sbt.*
import sbt.io.ExtensionFilter
import sbt.Keys.*
import sbtheader.FileType
import _root_.io.gatling.build.license.ApacheV2License
import org.jetbrains.sbt.kotlin.Keys.*

private val gatlingVersion = "3.16.1"
private val gatlingGrpcVersion = "3.16.1"
private val gatlingMqttVersion = "3.16.1"
private val gatlingGraphqlVersion = "3.16.1.1"
private val gatlingJdbcVersion = "3.16.1.1"
private val gatlingKafkaVersion = "3.16.1.2"
private val awsSdkVersion = "2.60.4"
// Must match the Oracle GraalVM JDK used to build the checks WebAssembly module (GraalVM Community lacks the WebAssembly backend)
private val graalVmVersion = "25.6.5.1"

private val commonSettings = Seq(
  // Scala
  scalaVersion := "2.13.18",
  scalafmtOnCompile := false,
  // Headers
  headerLicense := ApacheV2License,
  headerMappings ++= Map(
    FileType("kt") -> HeaderCommentStyle.cStyleBlockComment,
    FileType("ts") -> HeaderCommentStyle.cStyleBlockComment
  ),
  headerSources / includeFilter := new ExtensionFilter("java", "scala", "kt", "ts")
)

lazy val root = rootProject
  // for the checks on the sbt files
  .enablePlugins(GatlingAutomatedScalafmtPlugin)
  .settings(commonSettings)
  .aggregate(codeSamples, checksWasm)

// Checks that the code samples included in the documentation compile
lazy val codeSamples = (project in file("code-samples"))
  .enablePlugins(
    GatlingCompilerSettingsPlugin,
    KotlinPlugin,
    GatlingAutomatedScalafmtPlugin,
    AutomateHeaderPlugin
  )
  .settings(commonSettings)
  .settings(
    Test / unmanagedSourceDirectories ++= ((LocalRootProject / baseDirectory).value / "content" ** "code").get(),
    // Java
    Compile / javacOptions ++= Seq("-encoding", "utf8", "--release", "17"),
    Test / javacOptions ++= Seq("-encoding", "utf8", "-Xlint:unchecked"),
    // Kotlin
    kotlinVersion := "2.5.0",
    kotlincJvmTarget := "11",
    // Dependencies
    libraryDependencies ++= Seq(
      // Gatling modules
      "io.gatling" % "gatling-core-java"  % gatlingVersion,
      "io.gatling" % "gatling-http-java"  % gatlingVersion,
      "io.gatling" % "gatling-jms-java"   % gatlingVersion,
      "io.gatling" % "gatling-jdbc-java"  % gatlingVersion,
      "io.gatling" % "gatling-redis-java" % gatlingVersion,
      // External Gatling modules
      "io.gatling" % "gatling-grpc-java"    % gatlingGrpcVersion,
      "io.gatling" % "gatling-mqtt-java"    % gatlingMqttVersion,
      "io.gatling" % "gatling-graphql-java" % gatlingGraphqlVersion,
      "io.gatling" % "gatling-jdbc-java"    % gatlingJdbcVersion,
      "io.gatling" % "gatling-kafka-java"   % gatlingKafkaVersion,
      // Other
      "org.apache.commons"     % "commons-lang3"   % "3.22.0",
      "commons-codec"          % "commons-codec"   % "1.23.0",
      "software.amazon.awssdk" % "secretsmanager"  % awsSdkVersion,
      "software.amazon.awssdk" % "s3"              % awsSdkVersion,
      "org.apache.activemq"    % "activemq-broker" % "6.4.0",
      "com.nimbusds"           % "nimbus-jose-jwt" % "10.11.1"
    )
  )

lazy val buildChecksWasm = taskKey[Seq[File]]("Builds the WebAssembly module used by the check validators into assets/wasm")
lazy val checkChecksWasmToolchain = taskKey[Unit]("Checks that the JDK can build the checks WebAssembly module")
lazy val checksWasmJavaHome = settingKey[File]("JDK used to build the checks WebAssembly module")

// Gatling checks compiled to WebAssembly with GraalVM native-image, used by the check-validator shortcode
lazy val checksWasm = (project in file("checks-wasm"))
  .enablePlugins(
    GatlingCompilerSettingsPlugin,
    GatlingAutomatedScalafmtPlugin,
    GatlingAutomatedJavafmtPlugin,
    AutomateHeaderPlugin
  )
  .settings(commonSettings)
  .settings(
    gatlingCompilerRelease := 21,
    javafmtOnCompile := !sys.env.getOrElse("CI", "false").toBoolean,
    // parameter names are used in @JS code
    javacOptions += "-parameters",
    checksWasmJavaHome := javaHome.value.getOrElse(file(sys.props("java.home"))),
    libraryDependencies ++= Seq(
      "io.gatling"      % "gatling-jsonpath" % gatlingVersion,
      "io.burt"         % "jmespath-jackson" % "0.6.0",
      "org.graalvm.sdk" % "webimage-preview" % graalVmVersion
    ),
    // Fails early with a meaningful message, only when building the module: other tasks, such as compile, work on any JDK 21+
    checkChecksWasmToolchain := Def.uncached {
      val jdk = checksWasmJavaHome.value
      val jdkGraalVmVersion = {
        val release = new java.util.Properties
        val releaseFile = jdk / "release"
        if (releaseFile.exists()) IO.load(release, releaseFile)
        Option(release.getProperty("GRAALVM_VERSION")).map(_.stripPrefix("\"").stripSuffix("\""))
      }
      // GraalVM Community lacks the WebAssembly backend
      val hasWasmBackend = (jdk / "lib" / "svm" / "tools" / "svm-wasm").isDirectory
      if (!hasWasmBackend || !jdkGraalVmVersion.contains(graalVmVersion)) {
        sys.error(
          s"Building the checks WebAssembly module requires an Oracle GraalVM $graalVmVersion JDK, current JDK is $jdk (GraalVM version: ${jdkGraalVmVersion
              .getOrElse("none")}, WebAssembly backend: $hasWasmBackend)"
        )
      }
    },
    buildChecksWasm := Def.uncached {
      checkChecksWasmToolchain.value
      val log = streams.value.log
      val converter = fileConverter.value
      val classpath = (Compile / fullClasspath).value.map(entry => converter.toPath(entry.data).toFile)
      val mainClassName = (Compile / mainClass).value.getOrElse(sys.error("Could not find the main class of the checks WebAssembly module"))
      val nativeImage = checksWasmJavaHome.value / "bin" / (if (scala.util.Properties.isWin) "native-image.cmd" else "native-image")
      // native-image's working directory, where it generates its outputs
      val outputDir = target.value / "native-image"
      IO.createDirectory(outputDir)
      // native-image is run directly, as sbt-native-packager passes -H:Name, an experimental option
      val command = Seq(
        nativeImage.getAbsolutePath,
        "--class-path",
        classpath.map(_.getAbsolutePath).mkString(java.io.File.pathSeparator),
        "--tool:svm-wasm",
        "-H:+UnlockExperimentalVMOptions",
        // Don't start the VM when the generated JS is loaded, assets/js/check-validators.ts starts it
        "-H:-AutoRunVM",
        "-H:-UnlockExperimentalVMOptions",
        "-o",
        "gatling-checks",
        mainClassName
      )
      log.info(s"Running ${command.mkString(" ")}")
      val exitCode = scala.sys.process.Process(command, outputDir).!(scala.sys.process.ProcessLogger(log.info(_), log.warn(_)))
      if (exitCode != 0) sys.error(s"native-image failed with exit code $exitCode")
      // native-image generates <name>.js (the JavaScript glue code, that defines `GraalVM` on globalThis) and <name>.js.wasm
      val targetDir = (LocalRootProject / baseDirectory).value / "assets" / "wasm"
      val copies = Seq(
        outputDir / "gatling-checks.js" -> targetDir / "gatling-checks.js",
        outputDir / "gatling-checks.js.wasm" -> targetDir / "gatling-checks.wasm"
      )
      // copy, don't link: sbt 2 outputs live in its cache, outside the paths Hugo can read
      copies.foreach { case (from, to) => IO.copyFile(from, to) }
      log.info(s"Checks WebAssembly module built into $targetDir")
      copies.map(_._2)
    }
  )
