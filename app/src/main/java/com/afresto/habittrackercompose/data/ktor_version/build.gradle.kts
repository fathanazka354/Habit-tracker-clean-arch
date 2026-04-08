// shared/build.gradle.kts — dependency untuk Ktor KMP

val ktorVersion = "2.3.12"

kotlin {
    sourceSets {
        commonMain.dependencies {
            // Ktor core
            implementation("io.ktor:ktor-client-core:$ktorVersion")

            // JSON serialization (kotlinx, bukan Gson)
            implementation("io.ktor:ktor-client-content-negotiation:$ktorVersion")
            implementation("io.ktor:ktor-serialization-kotlinx-json:$ktorVersion")

            // Auth plugin (Bearer token + auto refresh)
            implementation("io.ktor:ktor-client-auth:$ktorVersion")

            // Logging
            implementation("io.ktor:ktor-client-logging:$ktorVersion")

            // Retry
            implementation("io.ktor:ktor-client-resources:$ktorVersion")

            // kotlinx.serialization
            implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")

            // Koin DI
            implementation("io.insert-koin:koin-core:4.0.0")
        }

        androidMain.dependencies {
            // OkHttp engine untuk Android
            implementation("io.ktor:ktor-client-okhttp:$ktorVersion")
        }

        iosMain.dependencies {
            // Darwin engine untuk iOS (native URLSession)
            implementation("io.ktor:ktor-client-darwin:$ktorVersion")
        }

        val desktopMain by getting {
            dependencies {
                // CIO engine untuk Desktop JVM
                implementation("io.ktor:ktor-client-cio:$ktorVersion")
            }
        }

        commonTest.dependencies {
            implementation("io.ktor:ktor-client-mock:$ktorVersion")
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.0")
        }
    }
}
