plugins {
  id("java-library")
  alias(libs.plugins.jetbrainsKotlinJvm)
}

kotlin {
  jvmToolchain(17)
}

dependencies {
  compileOnly(libs.kotlin.compiler.embeddable)
  testImplementation(libs.junit)

  add("kotlinCompilerPluginClasspathTest", files(tasks.jar.flatMap { it.archiveFile }))
}
