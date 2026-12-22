scalaVersion := "3.10.1"

Compile / mainClass := Some("enot.net.v3.Main")

lazy val root = rootProject
  .settings(
    name := "domain-collector",
    idePackagePrefix := Some("enot.net"),
    libraryDependencies ++= Seq(
      "org.tinylog" % "tinylog-api" % "2.8.1",
      "org.apache.commons" % "commons-csv" % "1.14.1",
      "com.google.code.gson" % "gson" % "2.15.0",
      "org.xerial" % "sqlite-jdbc" % "3.54.1.0",
      "org.slf4j" % "slf4j-api" % "2.0.20" ,
      "ch.qos.logback" % "logback-classic" % "1.5.21",
      "io.micrometer" % "micrometer-core" % "1.18.0"
    )
  )
