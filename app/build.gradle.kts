plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}
android {
    namespace = "com.korustudios.despesas"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.korustudios.despesas"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    // Chave fixa do APK de teste, fora do repositório. Sem ela, vale a chave padrão da máquina.
    val chaveTeste = System.getenv("CHAVE_TESTE_ARQUIVO")
    if (chaveTeste != null) {
        signingConfigs.getByName("debug") {
            storeFile = file(chaveTeste)
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }
    // Testes usam os IDs de teste do Google; só a versão da loja usa os da Koru Studios.
    buildTypes {
        fun ids(tipo: com.android.build.api.dsl.ApplicationBuildType, app: String, banner: String, cheia: String, premiado: String) {
            tipo.manifestPlaceholders["admobApp"] = app
            tipo.buildConfigField("String", "ANUNCIO_BANNER", "\"$banner\"")
            tipo.buildConfigField("String", "ANUNCIO_TELA_CHEIA", "\"$cheia\"")
            tipo.buildConfigField("String", "ANUNCIO_PREMIADO", "\"$premiado\"")
        }
        val teste = "ca-app-pub-3940256099942544"
        ids(getByName("debug"), "$teste~3347511713", "$teste/9214589741", "$teste/1033173712", "$teste/5224354917")
        val koru = "ca-app-pub-7025728482642148"
        ids(getByName("release"), "$koru~1012073882", "$koru/4775224927", "$koru/2853795286", "$koru/5933228070")
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.navigation:navigation-compose:2.8.5")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("com.google.mlkit:text-recognition:16.0.1")
    implementation("com.google.android.gms:play-services-ads:25.4.0")
    implementation("com.google.android.ump:user-messaging-platform:3.2.0")
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.12.01"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    testImplementation("junit:junit:4.13.2")
}
