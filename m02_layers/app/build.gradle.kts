plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "com.example.phonehelper"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.phonehelper"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures { compose = true }
    // 유닛 테스트에서 android.util.Log 같은 안드로이드 함수가 에러 대신 기본값을 돌려주게 합니다
    testOptions {
        unitTests.isReturnDefaultValues = true
        // 실패하면 어긴 줄이 터미널에 보이게 합니다
        unitTests.all {
            // 소스를 글자로 읽는 테스트가 있어, 매니페스트나 주석만 바뀌어도 다시 돌게 합니다
            it.inputs.dir("src/main").withPathSensitivity(org.gradle.api.tasks.PathSensitivity.RELATIVE)
            it.testLogging.exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        // @ApplicationContext 같은 표시를 어디에 붙일지 컴파일러에 정해 줍니다(경고 제거)
        freeCompilerArgs.add("-Xannotation-default-target=param-property")
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.kotlinx.coroutines.android)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // Hilt: 실행에 쓰는 라이브러리와 빌드할 때 코드를 만드는 도구(ksp)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}

// LayerTest는 소스 파일을 글자로 읽습니다. 소스가 바뀌면 테스트를 건너뛰지 않고 다시 돌립니다
tasks.withType<Test>().configureEach { inputs.dir("src/main/java") }
