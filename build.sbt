import sbt._

ThisBuild / organization := "com.iservport"
ThisBuild / version := "0.1.0"

lazy val root = (project in file("."))
  .settings(
    name := "iservport-plugin-api",
    description := "Shared Java SPI for Iservport backend plugins",
    autoScalaLibrary := false,
    crossPaths := false,
    Compile / javacOptions ++= Seq("--release", "17", "-encoding", "UTF-8", "-parameters"),
    Test / javacOptions ++= Seq("--release", "17", "-encoding", "UTF-8", "-parameters"),
    Compile / doc / javacOptions := Seq("--release", "17", "-encoding", "UTF-8"),
    libraryDependencies ++= Seq(
      "com.fasterxml.jackson.core" % "jackson-databind" % "2.21.2",
      "com.networknt" % "json-schema-validator" % "1.5.9",
      // Preserve UsageLedger's transaction contract; the host supplies Spring.
      "org.springframework" % "spring-tx" % "6.2.17" % Provided
    ),
    licenses += "Apache-2.0" -> url("https://www.apache.org/licenses/LICENSE-2.0"),
    homepage := Some(url("https://github.com/iservport/iservport-plugin-api")),
    publishMavenStyle := true,
    publishTo := Some("GitHub iservport Apache Maven Packages" at
      "https://maven.pkg.github.com/iservport/iservport-plugin-api"),
    credentials ++= sys.env.get("PUBLISH_TOKEN").filter(_.nonEmpty)
      .orElse(sys.env.get("GITHUB_TOKEN").filter(_.nonEmpty)).toSeq.map(token =>
      Credentials("GitHub Package Registry", "maven.pkg.github.com",
        sys.env.getOrElse("GITHUB_ACTOR", sys.env.getOrElse("GITHUB_USERNAME", "iservport")), token)
    )
  )
