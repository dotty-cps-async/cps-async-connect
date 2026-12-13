import sbt.Keys.autoCompilerPlugins


//val dottyVersion = "3.4.0-RC1-bin-SNAPSHOT"
val dottyVersion = "3.9.0"
val dottyCpsAsyncVersion = "1.4.2"

ThisBuild/version := "1.4.0"
ThisBuild/versionScheme := Some("semver-spec")
ThisBuild/organization := "io.github.dotty-cps-async"
ThisBuild/resolvers += Resolver.mavenLocal
// dotty-cps-async 1.4.2 is published first to a Maven repository on GitHub Pages, and to Maven Central later
// (monthly publishing limit of Maven Central): remove when 1.4.2 is on Maven Central.
ThisBuild/resolvers += "dotty-cps-async" at "https://dotty-cps-async.github.io/maven-repo/"
ThisBuild/publishTo := localStaging.value

Global / concurrentRestrictions += Tags.limit(ScalaJSTags.Link, 1)
Global / concurrentRestrictions += Tags.limit(ScalaJSTags.Link, 1)

lazy val commonSettings = Seq(
   scalaVersion := dottyVersion,
   libraryDependencies += "io.github.dotty-cps-async" %%% "dotty-cps-async" % dottyCpsAsyncVersion,
   libraryDependencies += "org.scalameta" %%% "munit" % "1.3.6" % Test,
   testFrameworks += new TestFramework("munit.Framework"),
   scalacOptions ++= Seq( "-Wvalue-discard", "-Wnonunit-statement"),
   autoCompilerPlugins := true,
   addCompilerPlugin(("io.github.dotty-cps-async" % "dotty-cps-async-compiler-plugin" % dottyCpsAsyncVersion).cross(CrossVersion.full)),
   // The javadoc jar, which Maven Central requires, contains only a README, without scaladoc: the scaladoc jars
   // were ~0.7 MB each (mostly bundled assets), most of a release against the monthly publishing limit of Maven Central.
   Compile / packageDoc / mappings := {
     val readme = target.value / "javadoc-stub" / "README.md"
     IO.write(readme, s"# ${name.value}\n\nPart of cps-async-connect: https://github.com/dotty-cps-async/cps-async-connect\n")
     Seq(readme -> "README.md")
   }
)


lazy val scalaz  = crossProject(JSPlatform, JVMPlatform)
  .in(file("scalaz"))
  .settings(
    commonSettings,
    name := "cps-async-connect-scalaz",
    libraryDependencies += "org.scalaz" %%% "scalaz-effect" % "7.4.0-M18" ,
    libraryDependencies += "org.scalaz" %%% "scalaz-core" % "7.4.0-M18"
  ).jsSettings(
    scalaJSLinkerConfig ~= { _.withModuleKind(ModuleKind.CommonJSModule) },
    scalaJSUseMainModuleInitializer := true
  )


lazy val catsEffect  = crossProject(JSPlatform, JVMPlatform, NativePlatform)
  .in(file("cats-effect"))
  .settings(
    commonSettings,
    name := "cps-async-connect-cats-effect",
    libraryDependencies += "org.typelevel" %%% "cats-effect" % "3.7.1",
    libraryDependencies += "org.typelevel" %%% "munit-cats-effect" % "2.2.1" % Test
  ).jsSettings(
    scalaJSLinkerConfig ~= { _.withModuleKind(ModuleKind.CommonJSModule) },
    scalaJSUseMainModuleInitializer := true,
  ).jvmSettings(
    scalacOptions ++= Seq( "-unchecked", "-explain")
  )

lazy val catsEffectLoom = project.in(file("cats-effect-loom"))
                                 .dependsOn(catsEffect.jvm)
                                 .settings(
                                     commonSettings,
                                     name := "cps-async-connect-cats-effect-loom",
                                     libraryDependencies ++= Seq(
                                       "io.github.dotty-cps-async" %% "dotty-cps-async-loom" % dottyCpsAsyncVersion,
                                       "org.typelevel" %%% "munit-cats-effect" % "2.2.1" % Test,
                                       "co.fs2" %% "fs2-core" % "3.16.0" % Test,
                                       "co.fs2" %% "fs2-io" % "3.16.0" % Test
                                     ),
                                     scalacOptions += "-Xtarget:21"
                                 )


lazy val monix  = crossProject(JSPlatform, JVMPlatform)
  .in(file("monix"))
  .settings(
    commonSettings,
    name := "cps-async-connect-monix",
    libraryDependencies += "io.monix" %%% "monix" % "3.5.2",
  ).jsSettings(
    scalaJSLinkerConfig ~= { _.withModuleKind(ModuleKind.CommonJSModule) },
    scalaJSUseMainModuleInitializer := true
  ).jvmSettings(
  )

lazy val zio  = crossProject(JSPlatform, JVMPlatform)   
  .in(file("zio"))
  .settings(
    commonSettings,
    name := "cps-async-connect-zio",
    libraryDependencies ++= Seq(
      "dev.zio" %%% "zio" % "1.0.18",
      "dev.zio" %%% "zio-streams" % "1.0.18",
    )
  ).jsSettings(
    scalaJSLinkerConfig ~= { _.withModuleKind(ModuleKind.CommonJSModule) },
    //scalaJSUseMainModuleInitializer := true,
    libraryDependencies ++= Seq(
      "io.github.cquiroz" %%% "scala-java-time" % "2.11.0",
      "io.github.cquiroz" %%% "scala-java-time-tzdb" % "2.11.0"
    ),
  ).jvmSettings(
    scalacOptions ++= Seq( "-unchecked", "-Ydebug-trace", "-Ydebug-names", "-Xprint-types",
                            "-Ydebug", "-uniqid", "-Ycheck:macros",  "-Yprint-syms" )
  )

lazy val zio2  = crossProject(JSPlatform,JVMPlatform) 
  .in(file("zio2"))
  .settings(
    commonSettings,
    name := "cps-async-connect-zio2",
    libraryDependencies ++= Seq(
      "dev.zio" %%% "zio" % "2.1.27",
      "dev.zio" %%% "zio-managed" % "2.1.27",
      "dev.zio" %%% "zio-streams" % "2.1.27",
    )
  ).jsSettings(
    scalaJSLinkerConfig ~= { _.withModuleKind(ModuleKind.CommonJSModule) },
    //scalaJSUseMainModuleInitializer := true,
    libraryDependencies ++= Seq(
      "io.github.cquiroz" %%% "scala-java-time" % "2.11.0",
      "io.github.cquiroz" %%% "scala-java-time-tzdb" % "2.11.0"
    ),
  ).jvmSettings(
    scalacOptions ++= Seq( "-unchecked", "-Ydebug-trace", "-Ydebug-names", "-Xprint-types",
                            "-Ydebug", "-uniqid", "-Ycheck:macros",  "-Yprint-syms" 
                           )
  )

lazy val zio2Loom = project.in(file("zio2-loom"))
  .dependsOn(zio2.jvm)
  .settings(
    commonSettings,
    name := "cps-async-connect-zio2-loom",
    libraryDependencies ++= Seq(
      "io.github.dotty-cps-async" %% "dotty-cps-async-loom" % dottyCpsAsyncVersion
    ),
    scalacOptions += "-Xtarget:21"
  )


lazy val streamFs2 = crossProject(JSPlatform, JVMPlatform, NativePlatform)
                     .in(file("stream-fs2"))
                     .dependsOn(catsEffect)
                     .settings(
                         commonSettings,
                         name := "cps-async-connect-fs2",
                         libraryDependencies ++= Seq(
                             "co.fs2" %%% "fs2-core" % "3.16.0",
                             "org.typelevel" %%% "munit-cats-effect" % "2.2.1" % Test
                         )
                      )


lazy val streamPekko = (project in file("stream-pekko")).
  settings(
    commonSettings,
    name := "cps-async-connect-pekko-stream",
    scalacOptions += "-explain",
    libraryDependencies ++= Seq(
      ("org.apache.pekko" %% "pekko-stream" % "1.7.1")
    )
  )

// Pekko 2.x: the same sources as for Pekko 1.x (stream-pekko), which compile unchanged with Pekko 2.
lazy val streamPekko2 = (project in file("stream-pekko2")).
  settings(
    commonSettings,
    name := "cps-async-connect-pekko2-stream",
    scalacOptions += "-explain",
    Compile / unmanagedSourceDirectories += (streamPekko / Compile / scalaSource).value,
    Test / unmanagedSourceDirectories += (streamPekko / Test / scalaSource).value,
    libraryDependencies ++= Seq(
      ("org.apache.pekko" %% "pekko-stream" % "2.0.0")
    )
  )


lazy val probabilityMonad = (project in file("probability-monad")).
                             settings(
                               commonSettings,
                               name := "cps-async-connect-probabiliy-monad",
                               libraryDependencies ++= Seq(
                                  ("org.jliszka" %%% "probability-monad" % "1.0.4").cross(CrossVersion.for3Use2_13)
                               )
                             )


lazy val cpsAsyncConnect = (project in file("."))
                .enablePlugins(GhpagesPlugin)
                .settings(
                   scalaVersion := dottyVersion,
                   // The API docs are published on GitHub Pages (`sbt makeSite`, `sbt ghpagesPushSite`), since the javadoc jars
                   // on Maven Central are stubs. One scaladoc per module: the modules can't share a classpath (zio and zio2 define
                   // the same classes, monix brings cats-effect 2). All sources are shared, so the JVM modules cover the API.
                   makeSite / mappings ++= {
                      val modules = Seq(
                        "cats-effect" -> (catsEffect.jvm / Compile / doc).value,
                        "cats-effect-loom" -> (catsEffectLoom / Compile / doc).value,
                        "fs2" -> (streamFs2.jvm / Compile / doc).value,
                        "monix" -> (monix.jvm / Compile / doc).value,
                        "pekko-stream" -> (streamPekko / Compile / doc).value,
                        "pekko2-stream" -> (streamPekko2 / Compile / doc).value,
                        "probability-monad" -> (probabilityMonad / Compile / doc).value,
                        "scalaz" -> (scalaz.jvm / Compile / doc).value,
                        "zio" -> (zio.jvm / Compile / doc).value,
                        "zio2" -> (zio2.jvm / Compile / doc).value,
                        "zio2-loom" -> (zio2Loom / Compile / doc).value
                      )
                      val index = target.value / "site-index" / "index.html"
                      IO.write(index,
                        s"""<!DOCTYPE html>
                           |<html><head><meta charset="utf-8"><title>cps-async-connect ${version.value} API</title></head>
                           |<body><h1>cps-async-connect ${version.value} API</h1>
                           |<ul>${modules.map { case (m, _) => s"""<li><a href="api/$m/index.html">$m</a></li>""" }.mkString}</ul>
                           |<p><a href="https://github.com/dotty-cps-async/cps-async-connect">github.com/dotty-cps-async/cps-async-connect</a></p>
                           |</body></html>
                           |""".stripMargin)
                      (index -> "index.html") +: modules.flatMap { case (m, dir) =>
                        Path.allSubpaths(dir).toSeq.map { case (file, path) => file -> s"api/$m/$path" }
                      }
                   },
                   git.remoteRepo := "git@github.com:dotty-cps-async/cps-async-connect.git"
                )
                .aggregate(catsEffect.jvm, catsEffect.js, catsEffect.native,
                           catsEffectLoom,
                           monix.jvm, monix.js,
                           scalaz.jvm, scalaz.js , 
                           zio.jvm,  zio.js,
                           zio2.jvm,  zio2.js, 
                           zio2Loom,
                           streamFs2.jvm, streamFs2.js, streamFs2.native,
                           streamPekko, streamPekko2,
                           probabilityMonad
                )
