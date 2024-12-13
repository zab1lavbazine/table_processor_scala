ThisBuild / version := "0.1.0-SNAPSHOT"
ThisBuild / scalaVersion := "2.13.15"
ThisBuild / libraryDependencySchemes += "org.scala-lang.modules" %% "scala-xml" % VersionScheme.Always

lazy val root = (project in file("."))
  .settings(
    name := "tableProcessor",
  )

libraryDependencies += "org.scalacheck" %% "scalacheck" % "1.18.1" % "test"
libraryDependencies += "org.scalatest" %% "scalatest" % "3.2.19" % Test

