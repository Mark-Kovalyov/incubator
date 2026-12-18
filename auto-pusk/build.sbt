scalaVersion := "3.10.1"

Compile / mainClass := Some("enot.mt.v4.FlexibleMain")

lazy val root = rootProject
  .settings(
    name := "auto-pusk",
    libraryDependencies ++= Seq(
      "org.tinylog" % "tinylog-api" % "2.8.1"
    )
  )
