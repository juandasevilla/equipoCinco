plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.google.services)
    jacoco
}

android {
    namespace = "com.univalle.dogapp"
    compileSdk {
        version = release(37)
    }
    buildFeatures {
        viewBinding = true
        dataBinding = true
    }

    defaultConfig {
        applicationId = "com.univalle.dogapp"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            // Records which lines the unit tests run (JaCoCo), used by jacocoTestReport
            enableUnitTestCoverage = true
        }
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    testCoverage {
        jacocoVersion = libs.versions.jacoco.get()
    }
    testOptions {
        // Android classes used indirectly (e.g. by Firebase) return default values instead of failing
        unitTests.isReturnDefaultValues = true
    }
}

jacoco {
    toolVersion = libs.versions.jacoco.get()
}

/**
 * Unit test coverage report: ./gradlew :app:jacocoTestReport
 * HTML: app/build/reports/jacoco/jacocoTestReport/html/index.html
 * Like the teacher's jacoco.gradle, it only counts the testable logic (ViewModels and
 * Repositories): views, DI, models, utils, the API interface and generated code are excluded.
 */
tasks.register<JacocoReport>("jacocoTestReport") {
    group = "verification"
    dependsOn("testDebugUnitTest")
    reports {
        xml.required.set(true)
        html.required.set(true)
    }
    val excludedClasses = listOf(
        "**/di/**", "**/view/**", "**/data/**", "**/model/**", "**/utils/**", "**/webservice/**",
        "**/databinding/**", "**/DogApp*", "**/Hilt_*", "**/*_HiltModules*", "**/*_Factory*",
        "**/*_MembersInjector*", "**/BuildConfig*", "**/R.class", "**/R$*.class", "**/BR.class",
        "**/DataBinderMapperImpl*", "**/DataBindingTriggerClass*"
    )
    classDirectories.setFrom(
        fileTree(layout.buildDirectory.dir("intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes")) {
            exclude(excludedClasses)
        }
    )
    sourceDirectories.setFrom(files("src/main/java"))
    executionData.setFrom(
        layout.buildDirectory.file("outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec")
    )
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    testImplementation(libs.mockito.core)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.androidx.arch.core.testing)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    // Navigation Component
    val navVersion = "2.7.7"
    implementation("androidx.navigation:navigation-fragment-ktx:$navVersion")
    implementation("androidx.navigation:navigation-ui-ktx:$navVersion")
    implementation("androidx.navigation:navigation-common:$navVersion")

    //cardview
    implementation("androidx.cardview:cardview:1.0.0")

    // ViewModel + LiveData + Fragment KTX (MVVM)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.livedata.ktx)
    implementation(libs.androidx.fragment.ktx)

    // Biometric authentication (HU-01 Login)
    implementation(libs.androidx.biometric)

    // Lottie animations (login fingerprint)
    implementation(libs.lottie)

    // Retrofit + Gson (Dog API, HU-03)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)

    // Coroutines
    implementation(libs.kotlinx.coroutines.android)

    // Room (local database, HU-03)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Glide (image loading)
    implementation(libs.glide)

    // Hilt (dependency injection)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    // Firebase Authentication (HU 1.0 Login y Registro)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    // await() for Firebase Tasks inside coroutines
    implementation(libs.kotlinx.coroutines.play.services)

}
