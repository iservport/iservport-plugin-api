import sbt._

ThisBuild / organization := "com.iservport"
ThisBuild / version := "0.3.0-SNAPSHOT"

lazy val root = (project in file("."))
  .settings(
    name := "iservport-plugin-api",
    description := "Shared Java SPI for Iservport backend plugins",
    autoScalaLibrary := false,
    crossPaths := false,
    Compile / javacOptions ++= Seq("--release", "17", "-encoding", "UTF-8", "-parameters"),
    Test / javacOptions ++= Seq("--release", "17", "-encoding", "UTF-8", "-parameters"),
    Compile / doc / javacOptions := Seq("--release", "17", "-encoding", "UTF-8"),
    Compile / doc / skip := false,
    // Invoke the JDK tool explicitly: default doc completed without generating Java pages.
    Compile / doc := {
      val output = (Compile / doc / target).value
      val documentationSources = (Compile / sources).value.filter(_.getName.endsWith(".java")).sortBy(_.getAbsolutePath)
      val classpath = (Compile / dependencyClasspath).value.files.mkString(java.io.File.pathSeparator)
      val options = (Compile / doc / javacOptions).value
      if (!(Compile / doc / skip).value) {
        val tool = javax.tools.ToolProvider.getSystemDocumentationTool
        if (tool == null) sys.error("JDK_JAVADOC_REQUIRED")
        IO.createDirectory(output)
        streams.value.log.info("Generating Java API documentation to " + output)
        val arguments = options ++ Seq("-quiet", "-Xdoclint:all,-missing", "-d", output.getAbsolutePath,
          "-classpath", classpath) ++ documentationSources.map(_.getAbsolutePath)
        val result = tool.run(null, System.out, System.err, arguments: _*)
        if (result != 0) sys.error("JAVADOC_GENERATION_FAILED")
      }
      output
    },
    libraryDependencies ++= Seq(
      "com.fasterxml.jackson.core" % "jackson-databind" % "2.21.2",
      "com.networknt" % "json-schema-validator" % "1.5.9",
      "junit" % "junit" % "4.13.2" % Test,
      "com.novocode" % "junit-interface" % "0.11" % Test,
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
