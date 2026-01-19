import kotlinx.kover.gradle.plugin.dsl.AggregationType
import kotlinx.kover.gradle.plugin.dsl.MetricType
import org.gradle.api.Project

// URL del backend Java en la nube - Configurar mediante variable de entorno 'apiUrl' o en local.properties
// IMPORTANTE: No incluir /api/v1 en la URL base, ya está incluido en las rutas de la API
// URL actual: EC2 instance con DNS público
val defaultRemoteApiUrl = "http://ec2-52-71-241-196.compute-1.amazonaws.com:8081/"

fun Project.secretProperty(name: String): String? {
    val fromGradle = (findProperty(name) as? String)?.trim()?.takeIf { it.isNotEmpty() }
    val fromEnv = providers.environmentVariable(name).orNull?.trim()?.takeIf { it.isNotEmpty() }
    return fromGradle ?: fromEnv
}

fun normalizeBaseUrl(raw: String?, fallback: String): String {
    val resolved = raw?.trim()?.takeIf { it.isNotEmpty() } ?: fallback
    return if (resolved.endsWith('/')) resolved else "$resolved/"
}

fun Project.backendUrl(propertyName: String, fallback: String): String {
    val propertyValue = (findProperty(propertyName) as? String)
        ?: providers.environmentVariable(propertyName).orNull
    return normalizeBaseUrl(propertyValue, fallback)
}

val coverageTargets = listOf(
    "cl.duoc.levelupgamer.model.repository.CarritoRepository*",
    "cl.duoc.levelupgamer.model.repository.PedidoRepository*",
    "cl.duoc.levelupgamer.model.repository.ProductoRepository*",
    "cl.duoc.levelupgamer.data.remote.mapper.*"
)

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("org.jetbrains.kotlin.kapt")
    id("org.jetbrains.kotlinx.kover")
}

android {
    namespace = "cl.duoc.levelupgamer"
    compileSdk = 36

    defaultConfig {
        applicationId = "cl.duoc.levelupgamer"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    val remoteBaseUrl = project.backendUrl("apiUrl", defaultRemoteApiUrl)

    val keystorePath = project.secretProperty("KEYSTORE_PATH")
    val keystorePassword = project.secretProperty("KEYSTORE_PASSWORD")
    val signingKeyAlias = project.secretProperty("KEY_ALIAS")
    val signingKeyPassword = project.secretProperty("KEY_PASSWORD")

    flavorDimensions += "backend"
    productFlavors {
        create("offline") {
            dimension = "backend"
            buildConfigField("String", "API_BASE_URL", "\"http://localhost:8081/\"")
            buildConfigField("boolean", "OFFLINE_MODE", "true")
        }
        create("remote") {
            dimension = "backend"
            // Conecta con el backend Java en la nube
            // La URL debe ser la base del servidor (ej: https://api.ejemplo.com/)
            // El path /api/v1 ya está incluido en las rutas de LevelUpApi.kt
            buildConfigField("String", "API_BASE_URL", "\"$remoteBaseUrl\"")
            buildConfigField("boolean", "OFFLINE_MODE", "false")
        }
    }

    signingConfigs {
        create("release") {
            val keystoreFile = keystorePath?.let { rootProject.file(it) }
            if (keystoreFile != null && keystoreFile.exists() && 
                listOf(keystorePassword, signingKeyAlias, signingKeyPassword).all { it != null }) {
                storeFile = keystoreFile
                storePassword = keystorePassword!!
                keyAlias = signingKeyAlias!!
                keyPassword = signingKeyPassword!!
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            val releaseSigningConfig = signingConfigs.findByName("release")
            if (releaseSigningConfig != null && releaseSigningConfig.storeFile != null && releaseSigningConfig.storeFile!!.exists()) {
                signingConfig = releaseSigningConfig
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation("androidx.compose.material:material-icons-extended")

    implementation("io.coil-kt:coil-compose:2.5.0")

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    kapt(libs.androidx.room.compiler)

    implementation("org.commonmark:commonmark:0.21.0")
    implementation("org.commonmark:commonmark-ext-gfm-tables:0.21.0")

    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.datastore.preferences)

    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.google.code.gson:gson:2.8.9")
    implementation("androidx.security:security-crypto:1.1.0-alpha06")


    testImplementation("io.kotest:kotest-runner-junit5:5.9.1")
    testImplementation("io.kotest:kotest-assertions-core:5.9.1")
    testImplementation("com.google.truth:truth:1.1.3")
    testImplementation("io.mockk:mockk:1.13.10")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")


    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}

tasks.withType<Test> {
    useJUnitPlatform()
    
    // Configuración para tests unitarios
    testLogging {
        events("passed", "skipped", "failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        showStandardStreams = true
    }
    
    // Configurar memoria para tests
    minHeapSize = "128m"
    maxHeapSize = "512m"
    
    // Ejecutar tests en paralelo
    maxParallelForks = Runtime.getRuntime().availableProcessors().div(2).coerceAtLeast(1)
    
    // Incluir solo tests unitarios (excluir androidTest)
    filter {
        includeTestsMatching("*Test")
        excludeTestsMatching("*AndroidTest")
    }
}

// Tarea personalizada para ejecutar todos los tests unitarios
tasks.register("testUnit") {
    group = "verification"
    description = "Ejecuta todos los tests unitarios"
    dependsOn("test")
}

// Tarea para ejecutar tests y generar reporte de cobertura
tasks.register("testWithCoverage") {
    group = "verification"
    description = "Ejecuta tests y genera reporte de cobertura"
    dependsOn("test", "koverReport")
    
    doLast {
        println("Tests ejecutados. Reporte de cobertura disponible en: app/build/reports/kover/index.html")
    }
}

// Tarea para ejecutar tests de un paquete específico
tasks.register<Test>("testViewModels") {
    group = "verification"
    description = "Ejecuta tests de ViewModels"
    filter {
        includeTestsMatching("cl.duoc.levelupgamer.viewmodel.*Test")
    }
}

tasks.register<Test>("testRepositories") {
    group = "verification"
    description = "Ejecuta tests de Repositories"
    filter {
        includeTestsMatching("cl.duoc.levelupgamer.repository.*Test")
    }
}

koverReport {
    filters {
        includes {
            classes(*coverageTargets.toTypedArray())
            // Incluir ViewModels y Repositories para cobertura
            classes("cl.duoc.levelupgamer.viewmodel.*")
            classes("cl.duoc.levelupgamer.model.repository.*")
        }
        excludes {
            classes("cl.duoc.levelupgamer.BuildConfig")
            classes("cl.duoc.levelupgamer.R")
            classes("cl.duoc.levelupgamer.*_Factory")
            classes("cl.duoc.levelupgamer.*_HiltModules*")
        }
    }
    defaults {
        mergeWith("offlineDebug")
        verify {
            onCheck = true
            rule("Core repositories must keep 95% line coverage") {
                bound {
                    minValue = 95
                    metric = MetricType.LINE
                    aggregation = AggregationType.COVERED_PERCENTAGE
                }
            }
            rule("ViewModels must keep 80% line coverage") {
                bound {
                    minValue = 80
                    metric = MetricType.LINE
                    aggregation = AggregationType.COVERED_PERCENTAGE
                }
            }
        }
    }
}