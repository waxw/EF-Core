plugins {
  alias(libs.plugins.androidApplication)
  alias(libs.plugins.jetbrainsKotlinAndroid)
  alias(libs.plugins.jetbrainsKotlinCompose)
  alias(libs.plugins.ksp)
}

android {
  namespace = "com.miyako.core"
  compileSdk = 34

  defaultConfig {
    applicationId = "com.miyako.core"
    minSdk = 24
    targetSdk = 34
    versionCode = 1
    versionName = "1.0"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  signingConfigs.create("core") {
    storeFile = file("../ef_core.keystore")
    storePassword = "ef_core"
    keyAlias = "ef_core"
    keyPassword = "ef_core"
  }


  buildTypes {
    debug {
      signingConfig = signingConfigs.getByName("core")
    }
    release {
      signingConfig = signingConfigs.getByName("core")
      isMinifyEnabled = false
      proguardFiles(
        getDefaultProguardFile("proguard-android-optimize.txt"),
        "proguard-rules.pro"
      )
    }
  }

  buildFeatures {
    viewBinding = true
    compose = true
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
  kotlinOptions {
    jvmTarget = "17"
  }
}

dependencies {

  implementation(project(":core"))
  implementation(project(":core-android-extensions"))
  implementation(project(":core-compose"))
  implementation(project(":core-ksp"))
  ksp(project(":core-ksp"))
  compileOnly(project(":core-kcp"))
  testCompileOnly(project(":core-kcp"))
  add("kotlinCompilerPluginClasspath", project(":core-kcp"))

  // ComposeBubble 演示用
  implementation(platform(libs.compose.bom))
  implementation(libs.compose.ui)
  implementation(libs.compose.foundation)
  implementation(libs.compose.material3)

  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.appcompat)
  implementation(libs.material)
  testImplementation(libs.junit)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.espresso.core)
}
