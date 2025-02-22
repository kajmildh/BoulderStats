ThisBuild / version := "0.1.0-SNAPSHOT"

ThisBuild / scalaVersion := "3.3.5"

lazy val root = (project in file("."))
  .settings(
    name := "KiipeilymuistioOhjelma"
  )
libraryDependencies += "org.scalafx" % "scalafx_3" % "22.0.0-R33"
libraryDependencies += "org.scalafx" % "scalafx-extras_3" % "0.8.0"
libraryDependencies += "org.controlsfx" % "controlsfx" % "11.1.2"
libraryDependencies += "com.typesafe.play" %% "play-json" % "2.10.6"
