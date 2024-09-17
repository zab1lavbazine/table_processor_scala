ThisBuild / version := "0.1.0-SNAPSHOT"

ThisBuild / scalaVersion := "2.13.14"

lazy val root = (project in file("."))
  .settings(
    name := "tableProcessor"
  )

libraryDependencies += "org.scalacheck" %% "scalacheck" % "1.18.1" % "test"
