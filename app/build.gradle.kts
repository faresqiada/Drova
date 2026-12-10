import org.gradle.api.tasks.testing.Test

import com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.google.devtools.ksp)
  alias(libs.plugins.roborazzi)
  alias(libs.plugins.secrets)
  alias(libs.plugins.google.services)
}

/**
 * Support contact details belong to the owner, not to the source tree. They are read from the
 * untracked .env file (or the environment in CI) and injected as BuildConfig fields. When neither
 * has them the app shows "قنوات التواصل غير متاحة" instead of crashing.
 */
fun ownerSetting(name: String): String {
  val envFile = rootProject.file(".env")
  if (envFile.exists()) {
    envFile.readLines().forEach { line ->
      val trimmed = line.trim()
      if (trimmed.startsWith("$name=")) {
        return trimmed.removePrefix("$name=").trim().removeSurrounding("\"")
      }
    }
  }
  return System.getenv(name) ?: ""
}

android {
  namespace = "com.example"
  compileSdk = 37

  buildFeatures {
    resValues = true
  }

  defaultConfig {
    applicationId = "com.aistudio.drova.app"
    minSdk = 24
    targetSdk = 36
    // CI supplies an always-increasing build number, so a new APK installs straight over the old
    // one instead of asking for an uninstall. A local build falls back to 1.
    val buildNumber = System.getenv("DROVA_VERSION_CODE")?.toIntOrNull() ?: 1
    versionCode = buildNumber
    versionName = "1.0.$buildNumber"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

    // Owner contact details, never committed. Empty when .env and the environment have no value.
    val supportPhone = ownerSetting("DROVA_SUPPORT_PHONE")
    val facebookUrl = ownerSetting("DROVA_FACEBOOK_URL")
    val instagramUrl = ownerSetting("DROVA_INSTAGRAM_URL")
    val tiktokUsername = ownerSetting("DROVA_TIKTOK_USERNAME")
    buildConfigField("String", "DROVA_SUPPORT_PHONE", "\"$supportPhone\"")
    buildConfigField("String", "DROVA_FACEBOOK_URL", "\"$facebookUrl\"")
    buildConfigField("String", "DROVA_INSTAGRAM_URL", "\"$instagramUrl\"")
    buildConfigField("String", "DROVA_TIKTOK_USERNAME", "\"$tiktokUsername\"")
  }

  signingConfigs {
    create("release") {
      val keystorePath = System.getenv("KEYSTORE_PATH") ?: "${rootDir}/my-upload-key.jks"
      storeFile = file(keystorePath)
      storePassword = System.getenv("STORE_PASSWORD")
      keyAlias = "upload"
      keyPassword = System.getenv("KEY_PASSWORD")
    }
    create("debugConfig") {
      val debugKeystorePath = System.getenv("DROVA_DEBUG_KEYSTORE_PATH") ?: "${rootDir}/debug.keystore"
      storeFile = file(debugKeystorePath)
      storePassword = System.getenv("DROVA_DEBUG_KEYSTORE_PASSWORD") ?: "android"
      keyAlias = "androiddebugkey"
      keyPassword = System.getenv("DROVA_DEBUG_KEY_PASSWORD") ?: "android"
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      signingConfig = signingConfigs.getByName("release")
    }
    debug { signingConfig = signingConfigs.getByName("debugConfig") }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  testOptions { unitTests { isIncludeAndroidResources = true } }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
}

// Configure the Secrets Gradle Plugin to use .env and .env.example files
// to match the convention used in Web projects.
secrets {
  propertiesFileName = ".env"
  defaultPropertiesFileName = ".env.example"
  ignoreList.add("FIREBASE_APPCHECK_DEBUG_TOKEN")
  ignoreList.add("GEMINI_API_KEY")
}

googleServices { missingGoogleServicesStrategy = MissingGoogleServicesStrategy.WARN }

// Robolectric pulls its android-all jar from Maven Central at test time; GitHub runners
// get rate limited there, so point it at Google's Maven Central mirror.
tasks.withType<Test>().configureEach {
  systemProperty("robolectric.dependency.repo.url", "https://maven-central.storage-download.googleapis.com/maven2")
  systemProperty("robolectric.dependency.repo.id", "central")
  // A screen render can leave a coroutine in flight; a fresh JVM per test class keeps
  // that from failing the next render.
  forkEvery = 1
}

// Some unused dependencies are commented out below instead of being removed.
// This makes it easy to add them back in the future if needed.
dependencies {
  implementation(platform(libs.androidx.compose.bom))
  implementation(platform(libs.firebase.bom))
  // implementation(libs.accompanist.permissions)
  implementation(libs.androidx.activity.compose)
  // implementation(libs.androidx.camera.camera2)
  // implementation(libs.androidx.camera.core)
  // implementation(libs.androidx.camera.lifecycle)
  // implementation(libs.androidx.camera.view)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  // Offline Arabic OCR for the restaurant's order photo. Tesseract runs on the device; the
  // Arabic model ships in assets/tessdata, so reading a photo needs no network and no paid API.
  implementation(libs.tess.two)
  // implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  implementation(libs.androidx.navigation.compose)
  implementation(libs.androidx.room.ktx)
  implementation(libs.androidx.room.runtime)
  implementation(libs.coil.compose)
  implementation(libs.maplibre)
  implementation(libs.converter.moshi)
  implementation(libs.firebase.ai)
  implementation(libs.firebase.firestore)
  implementation(libs.firebase.storage)
  implementation(libs.firebase.database)
  implementation(libs.webrtc)

  implementation(libs.firebase.auth)
  implementation(libs.androidx.credentials)
  implementation(libs.androidx.credentials.play.services)
  implementation(libs.googleid)
  implementation(libs.kotlinx.coroutines.play.services)
  implementation(libs.firebase.appcheck.recaptcha)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  implementation(libs.logging.interceptor)
  implementation(libs.moshi.kotlin)
  implementation(libs.okhttp)
  implementation(libs.play.services.location)
  implementation(libs.mlkit.text.recognition)
  implementation(libs.retrofit)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  testImplementation(libs.roborazzi)
  testImplementation(libs.roborazzi.compose)
  testImplementation(libs.roborazzi.junit.rule)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
  "ksp"(libs.androidx.room.compiler)
  "ksp"(libs.moshi.kotlin.codegen)
}
