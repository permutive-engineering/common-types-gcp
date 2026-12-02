import sbt._
import sbt.Keys._

import org.portablescala.sbtplatformdeps.PlatformDepsPlugin.autoImport._

object Dependencies {

  lazy val `common-types-gcp` = Def.setting(
    Seq(
      "org.typelevel" %%% "cats-core" % "2.13.0"
    ) ++ Seq(
      "org.typelevel" %%% "munit-cats-effect" % "2.2.0"
    ).map(_ % Test)
  )

  // Only needed by the JVM-only `ProjectId.unsafeFromGCP` test
  lazy val `common-types-gcp-jvm` = Seq(
    "org.http4s" %% "http4s-dsl"          % "0.23.37",
    "org.http4s" %% "http4s-ember-server" % "0.23.37",
    "org.slf4j"   % "slf4j-nop"           % "2.0.17"
  ).map(_ % Test)

  lazy val `common-types-gcp-http4s` = Def.setting(
    Seq(
      "org.http4s" %%% "http4s-core" % "0.23.37"
    )
  )

  lazy val `common-types-gcp-circe` = Seq(
    "io.circe" %% "circe-core" % "0.14.15"
  )

  lazy val `common-types-gcp-pureconfig` = Seq(
    "com.github.pureconfig" %% "pureconfig-core" % "0.17.10"
  )

  lazy val `common-types-gcp-tapir` = Seq(
    "com.softwaremill.sttp.tapir" %% "tapir-core" % "1.11.50"
  )

  lazy val `common-types-gcp-doobie` = Seq(
    "org.tpolecat" %% "doobie-core" % "1.0.0-RC11"
  )

  lazy val `common-types-gcp-scalacheck` = Seq(
    "org.scalacheck" %% "scalacheck" % "1.19.0"
  ) ++ Seq(
    "org.scalameta" %% "munit-scalacheck" % "1.2.0" % Test
  )

}
