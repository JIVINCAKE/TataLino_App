plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.tatalino.app"

    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.tatalino.app"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("5 issues were found when checking AAR metadata:\n" +
                        "\n" +
                        "  1.  Dependency 'androidx.activity:activity:1.13.0' requires libraries and applications that\n" +
                        "      depend on it to compile against version 36 or later of the\n" +
                        "      Android APIs.\n" +
                        "\n" +
                        "      :app is currently compiled against android-34.\n" +
                        "\n" +
                        "      Recommended action: Update this project to use a newer compileSdk\n" +
                        "      of at least 36, for example 37.2.\n" +
                        "\n" +
                        "      Note that updating a library or application's compileSdk (which\n" +
                        "      allows newer APIs to be used) can be done separately from updating\n" +
                        "      targetSdk (which opts the app in to new runtime behavior) and\n" +
                        "      minSdk (which determines which devices the app can be installed\n" +
                        "      on).\n" +
                        "\n" +
                        "  2.  Dependency 'androidx.activity:activity-ktx:1.13.0' requires libraries and applications that\n" +
                        "      depend on it to compile against version 36 or later of the\n" +
                        "      Android APIs.\n" +
                        "\n" +
                        "      :app is currently compiled against android-34.\n" +
                        "\n" +
                        "      Recommended action: Update this project to use a newer compileSdk\n" +
                        "      of at least 36, for example 37.2.\n" +
                        "\n" +
                        "      Note that updating a library or application's compileSdk (which\n" +
                        "      allows newer APIs to be used) can be done separately from updating\n" +
                        "      targetSdk (which opts the app in to new runtime behavior) and\n" +
                        "      minSdk (which determines which devices the app can be installed\n" +
                        "      on).\n" +
                        "\n" +
                        "  3.  Dependency 'androidx.core:core-ktx:1.18.0' requires libraries and applications that\n" +
                        "      depend on it to compile against version 36 or later of the\n" +
                        "      Android APIs.\n" +
                        "\n" +
                        "      :app is currently compiled against android-34.\n" +
                        "\n" +
                        "      Recommended action: Update this project to use a newer compileSdk\n" +
                        "      of at least 36, for example 37.2.\n" +
                        "\n" +
                        "      Note that updating a library or application's compileSdk (which\n" +
                        "      allows newer APIs to be used) can be done separately from updating\n" +
                        "      targetSdk (which opts the app in to new runtime behavior) and\n" +
                        "      minSdk (which determines which devices the app can be installed\n" +
                        "      on).\n" +
                        "\n" +
                        "  4.  Dependency 'androidx.core:core:1.18.0' requires libraries and applications that\n" +
                        "      depend on it to compile against version 36 or later of the\n" +
                        "      Android APIs.\n" +
                        "\n" +
                        "      :app is currently compiled against android-34.\n" +
                        "\n" +
                        "      Recommended action: Update this project to use a newer compileSdk\n" +
                        "      of at least 36, for example 37.2.\n" +
                        "\n" +
                        "      Note that updating a library or application's compileSdk (which\n" +
                        "      allows newer APIs to be used) can be done separately from updating\n" +
                        "      targetSdk (which opts the app in to new runtime behavior) and\n" +
                        "      minSdk (which determines which devices the app can be installed\n" +
                        "      on).\n" +
                        "\n" +
                        "  5.  Dependency 'androidx.navigationevent:navigationevent-android:1.0.0' requires libraries and applications that\n" +
                        "      depend on it to compile against version 36 or later of the\n" +
                        "      Android APIs.\n" +
                        "\n" +
                        "      :app is currently compiled against android-34.\n" +
                        "\n" +
                        "      Recommended action: Update this project to use a newer compileSdk\n" +
                        "      of at least 36, for example 37.2.\n" +
                        "\n" +
                        "      Note that updating a library or application's compileSdk (which\n" +
                        "      allows newer APIs to be used) can be done separately from updating\n" +
                        "      targetSdk (which opts the app in to new runtime behavior) and\n" +
                        "      minSdk (which determines which devices the app can be installed\n" +
                        "      on).\n" +
                        "Update minCompileSdk in modules with dependencies that require a higher minCompileSdk.androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)

    // RecyclerView
    implementation("androidx.recyclerview:recyclerview:1.3.2")

    // Room Database
    implementation("androidx.room:room-runtime:2.6.1")
    annotationProcessor("androidx.room:room-compiler:2.6.1")

    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}
