import sbt.*
import sbt.io.ExtensionFilter
import sbt.Keys.*
import sbtheader.FileType
import _root_.io.gatling.build.license.ApacheV2License
import com.typesafe.sbt.packager.graalvmnativeimage.GraalVMNativeImagePlugin
import com.typesafe.sbt.packager.graalvmnativeimage.GraalVMNativeImagePlugin.autoImport.*
import org.jetbrains.sbt.kotlin.Keys.*

private val gatlingVersion = "3.16.1"
private val gatlingGrpcVersion = "3.16.1"
private val gatlingMqttVersion = "3.16.1"
private val gatlingGraphqlVersion = "3.16.1.1"
private val gatlingJdbcVersion = "3.16.1.1"
private val gatlingKafkaVersion = "3.16.1.2"
private val awsSdkVersion = "2.59.11"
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
    kotlinVersion := "2.4.21",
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
      "com.nimbusds"           % "nimbus-jose-jwt" % "10.11"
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
    AutomateHeaderPlugin,
    GraalVMNativeImagePlugin
  )
  .settings(commonSettings)
  .settings(
    gatlingCompilerRelease := 21,
    // parameter names are used in @JS code
    javacOptions += "-parameters",
    checksWasmJavaHome := javaHome.value.getOrElse(file(sys.props("java.home"))),
    libraryDependencies ++= Seq(
      "io.gatling"      % "gatling-jsonpath" % gatlingVersion,
      "io.burt"         % "jmespath-jackson" % "0.6.0",
      "org.graalvm.sdk" % "webimage-preview" % graalVmVersion
    ),
    graalVMNativeImageCommand :=
      (checksWasmJavaHome.value / "bin" / (if (scala.util.Properties.isWin) "native-image.cmd" else "native-image")).getAbsolutePath,
    // Fail early with a meaningful message, but only when building the module: other tasks, such as compile, work on any JDK 21+
    GraalVMNativeImage / packageBin := Def.uncached {
      (GraalVMNativeImage / packageBin).dependsOn(checkChecksWasmToolchain).value
    },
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
    graalVMNativeImageOptions ++= Seq(
      "--tool:svm-wasm",
      // Don't start the VM when the generated JS is loaded, assets/js/check-validators.ts starts it
      "-H:-AutoRunVM"
    ),
    // native-image generates <name>.js (the JavaScript glue code, that defines `GraalVM` on globalThis) and <name>.js.wasm
    buildChecksWasm := Def.uncached {
      val nativeImageBase = fileConverter.value.toPath((GraalVMNativeImage / packageBin).value).toFile.getAbsolutePath
      val targetDir = (LocalRootProject / baseDirectory).value / "assets" / "wasm"
      val copies = Seq(
        file(s"$nativeImageBase.js") -> targetDir / "gatling-checks.js",
        file(s"$nativeImageBase.js.wasm") -> targetDir / "gatling-checks.wasm"
      )
      // copy, don't link: sbt 2 outputs live in its cache, outside the paths Hugo can read
      copies.foreach { case (from, to) => IO.copyFile(from, to) }
      streams.value.log.info(s"Checks WebAssembly module built into $targetDir")
      copies.map(_._2)
    }
  )
