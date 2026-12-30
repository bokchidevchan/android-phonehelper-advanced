plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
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
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        aidl = true  // .aidl 파일로 통신용 코드를 만듭니다
    }
    // 유닛 테스트에서 android.util.Log 같은 안드로이드 함수가 에러 대신 기본값을 돌려주게 합니다
    testOptions {
        unitTests.isReturnDefaultValues = true
        // 실패하면 기대한 값과 실제 값을 로그에 남깁니다. AI도 이 줄을 읽고 고칩니다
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

    // Navigation: 화면 이동. 목적지를 @Serializable 클래스로 적습니다
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.serialization.core)

    // Room: 표 형태 데이터, DataStore: 설정 값 몇 개
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.datastore.preferences)

    // Media3: 재생기(ExoPlayer)와 백그라운드 재생, 미디어 알림(Session)
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.session)

    // LeakCanary: 디버그 빌드에서만 메모리 누수를 찾아 줍니다. 코드는 필요 없습니다
    debugImplementation(libs.leakcanary.android)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.androidx.lifecycle.runtime.testing)

    // 에뮬레이터에서 도는 테스트
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    // Compose UI 테스트가 끌어오는 옛 Espresso는 Android 17에서 실패해 버전을 올려 둡니다
    androidTestImplementation(libs.androidx.test.espresso.core)
    androidTestImplementation(libs.androidx.test.uiautomator)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
