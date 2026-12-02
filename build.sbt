ThisBuild / scalaVersion           := "2.13.18"
ThisBuild / crossScalaVersions     := Seq("2.13.18", "3.3.7")
ThisBuild / organization           := "com.permutive"
ThisBuild / versionPolicyIntention := Compatibility.BinaryCompatible

addCommandAlias("ci-test", "fix --check; versionPolicyCheck; mdoc; publishLocal; +test")
addCommandAlias("ci-docs", "github; mdoc; headerCreateAll")
addCommandAlias("ci-publish", "versionCheck; github; ci-release")

lazy val documentation = project
  .enablePlugins(MdocPlugin)
  .dependsOn(allModules)

lazy val `common-types-gcp` = crossModule("common-types-gcp")
  .settings(libraryDependencies += scalaVersion.value.on(2)("org.scala-lang" % "scala-reflect" % scalaVersion.value))
  .settings(libraryDependencies ++= Dependencies.`common-types-gcp`.value)
  .jvmSettings(libraryDependencies ++= Dependencies.`common-types-gcp-jvm`)
  .jvmSettings(Test / fork := true)

lazy val `common-types-gcp-circe` = module
  .settings(libraryDependencies ++= Dependencies.`common-types-gcp-circe`)
  .dependsOn(`common-types-gcp`.jvm)

lazy val `common-types-gcp-doobie` = module
  .settings(libraryDependencies ++= Dependencies.`common-types-gcp-doobie`)
  .dependsOn(`common-types-gcp`.jvm)

lazy val `common-types-gcp-http4s` = crossModule("common-types-gcp-http4s")
  .settings(libraryDependencies ++= Dependencies.`common-types-gcp-http4s`.value)
  .dependsOn(`common-types-gcp`)

lazy val `common-types-gcp-pureconfig` = module
  .settings(libraryDependencies ++= Dependencies.`common-types-gcp-pureconfig`)
  .dependsOn(`common-types-gcp`.jvm)

lazy val `common-types-gcp-tapir` = module
  .settings(libraryDependencies ++= Dependencies.`common-types-gcp-tapir`)
  .dependsOn(`common-types-gcp`.jvm)

lazy val `common-types-gcp-scalacheck` = module
  .settings(libraryDependencies ++= Dependencies.`common-types-gcp-scalacheck`)
  .dependsOn(`common-types-gcp`.jvm)

/** Like `module`, but cross-built for the JVM and Scala Native.
  *
  * Uses the `Pure` layout, so sources stay in `modules/<name>/src`. Platform-specific code goes in
  * `src/<config>/scala-jvm` or `src/<config>/scala-native`. The JVM project keeps the plain `<name>` id.
  */
def crossModule(name: String) =
  sbtcrossproject
    .CrossProject(name, file("modules") / name)(JVMPlatform, NativePlatform)
    .crossType(CrossType.Pure)
    .withoutSuffixFor(JVMPlatform)
    .settings(publish / skip := false)
    .settings(Seq(Compile, Test).map { config =>
      config / unmanagedSourceDirectories +=
        baseDirectory.value.getParentFile / "src" / Defaults.nameForSrc(config.name) /
          s"scala-${crossProjectPlatform.value.identifier}"
    })
    // There is no previous Native release to compare against. Remove after the first release.
    .nativeSettings(versionPolicyPreviousVersions := Nil)
