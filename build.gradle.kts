import org.jetbrains.dokka.gradle.DokkaTask

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.dokka)
    alias(libs.plugins.nmcp)
    id("maven-publish")
    id("signing")
}

// ---------------------------------------------------------------------------
// Coordinates — version-locked with mondonode-sdk
// ---------------------------------------------------------------------------
val sdkGroupId    = "com.systemhalted"
val sdkArtifactId = "mondonode-sdk-testing"
val sdkVersion    = "1.0.0"

// ---------------------------------------------------------------------------
// Android library
// ---------------------------------------------------------------------------
android {
    namespace  = "com.systemhalted.mondonode.sdk.testing"
    compileSdk = 35

    defaultConfig {
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        aidl = true
    }

    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }
}

dependencies {
    // Exposes all AIDL-generated stubs and SDK base classes that the fakes extend.
    api(project(":mondonode-sdk"))
}

// ---------------------------------------------------------------------------
// Dokka — KDoc → HTML Javadoc JAR
// ---------------------------------------------------------------------------
tasks.withType<DokkaTask>().configureEach {
    dokkaSourceSets {
        named("main") {
            moduleName.set("MondoNode SDK Testing")
            reportUndocumented.set(false)
            skipEmptyPackages.set(true)
            sourceLink {
                localDirectory.set(file("src/main/java"))
                remoteUrl.set(uri("[github repo]/blob/main/mondonode-sdk-testing/src/main/java").toURL())
                remoteLineSuffix.set("#L")
            }
        }
    }
}

val javadocJar by tasks.registering(Jar::class) {
    archiveClassifier.set("javadoc")
    from(tasks.named("dokkaHtml"))
}

// ---------------------------------------------------------------------------
// Publishing — POM metadata + signing
// ---------------------------------------------------------------------------
afterEvaluate {
    publishing {
        publications {
            create<MavenPublication>("release") {
                from(components["release"])
                artifact(javadocJar)

                groupId    = sdkGroupId
                artifactId = sdkArtifactId
                version    = sdkVersion

                pom {
                    name.set("MondoNode SDK Testing")
                    description.set(
                        "Instrumented test doubles for MondoNode plugin development: " +
                        "fake callbacks, fake host, and fake plugin host bridge. " +
                        "Add as androidTestImplementation in your plugin module."
                    )
                    url.set("[github repo]")
                    inceptionYear.set("2025")

                    licenses {
                        license {
                            name.set("MIT License")
                            url.set("[github repo]/blob/main/mondonode-sdk-testing/LICENSE")
                            distribution.set("repo")
                        }
                    }

                    developers {
                        developer {
                            id.set("systemhalted")
                            name.set("SystemHalted")
                            email.set("dev@systemhalted.com")
                            organization.set("SystemHalted")
                            organizationUrl.set("https://systemhalted.com")
                        }
                    }

                    scm {
                        url.set("[github repo]")
                        connection.set("scm:git:[github repo].git")
                        developerConnection.set("scm:git:[github repo].git")
                    }

                    issueManagement {
                        system.set("GitHub Issues")
                        url.set("[github repo]/issues")
                    }
                }
            }
        }
    }

    signing {
        val keyId   = findProperty("signing.keyId")    as String? ?: System.getenv("GPG_KEY_ID")
        val key     = findProperty("signing.key")      as String? ?: System.getenv("GPG_SIGNING_KEY")
        val keyPass = findProperty("signing.password") as String? ?: System.getenv("GPG_SIGNING_PASSWORD")
        useInMemoryPgpKeys(keyId, key, keyPass)
        sign(publishing.publications["release"])
    }
}

// ---------------------------------------------------------------------------
// Maven Central (new Central Portal) — upload via nmcp
// Publish command: ./gradlew :mondonode-sdk-testing:publishAllPublicationsToCentralPortal
// ---------------------------------------------------------------------------
nmcp {
    publishAllPublications {
        username = findProperty("centralPortalUsername") as String?
            ?: System.getenv("CENTRAL_PORTAL_USERNAME")
        password = findProperty("centralPortalPassword") as String?
            ?: System.getenv("CENTRAL_PORTAL_PASSWORD")
        publicationType = "USER_MANAGED"
    }
}
