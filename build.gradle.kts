plugins {
    `maven-publish`
    id("java")
    id("co.uzzu.dotenv.gradle") version "4.0.0"
    id("com.gradleup.shadow") version "8.3.8"
}

repositories {
    mavenCentral()

    maven {
        name = "GitLab Registry BlockData"
        url = uri("https://gitlab.bit41.net/api/v4/projects/19/packages/maven")
        credentials(HttpHeaderCredentials::class) {
            name = "Deploy-Token"
            value = env.fetchOrNull("PACKAGE_READ_TOKEN")
        }
        authentication {
            create("header", HttpHeaderAuthentication::class)
        }
    }
    maven {
        name = "GitLab Registry BlockGenerator"
        url = uri("https://gitlab.bit41.net/api/v4/projects/17/packages/maven")
        credentials(HttpHeaderCredentials::class) {
            name = "Deploy-Token"
            value = env.fetchOrNull("PACKAGE_READ_TOKEN")
        }
        authentication {
            create("header", HttpHeaderAuthentication::class)
        }
    }
    maven {
        name = "GitLab Registry BlockIntelliSense"
        url = uri("https://gitlab.bit41.net/api/v4/projects/15/packages/maven")
        credentials(HttpHeaderCredentials::class) {
            name = "Deploy-Token"
            value = env.fetchOrNull("PACKAGE_READ_TOKEN")
        }
        authentication {
            create("header", HttpHeaderAuthentication::class)
        }
    }
    maven {
        name = "GitLab Registry BlockPreprocessor"
        url = uri("https://gitlab.bit41.net/api/v4/projects/16/packages/maven")
        credentials(HttpHeaderCredentials::class) {
            name = "Deploy-Token"
            value = env.fetchOrNull("PACKAGE_READ_TOKEN")
        }
        authentication {
            create("header", HttpHeaderAuthentication::class)
        }
    }
    maven {
        name = "GitLab Registry CodeGenerator"
        url = uri("https://gitlab.bit41.net/api/v4/projects/8/packages/maven")
        credentials(HttpHeaderCredentials::class) {
            name = "Deploy-Token"
            value = env.fetchOrNull("PACKAGE_READ_TOKEN")
        }
        authentication {
            create("header", HttpHeaderAuthentication::class)
        }
    }
    maven {
        name = "GitLab Registry BlockOptimizer"
        url = uri("https://gitlab.bit41.net/api/v4/projects/20/packages/maven")
        credentials(HttpHeaderCredentials::class) {
            name = "Deploy-Token"
            value = env.fetchOrNull("PACKAGE_READ_TOKEN")
        }
        authentication {
            create("header", HttpHeaderAuthentication::class)
        }
    }
}

dependencies {
    implementation("net.bit41:blockdata:0.1.0-20250807.114149-16")
    implementation("net.bit41:blockgenerator:0.1.0-20250707.142945-2")
    implementation("net.bit41:blockintellisense:0.1.0-20250813.020215-44")
    implementation("net.bit41:blockpreprocessor:0.1.0-20250808.002748-20")
    implementation("net.bit41:codegenerator:0.1.0-20250808.002900-32")
    implementation("net.bit41:blockoptimizer:0.1.0-20250808.021307-33")

    implementation("com.fasterxml.jackson.core:jackson-databind:2.17.1")

    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }

    withSourcesJar()
}

tasks.assemble {
    dependsOn("shadowJar")
}

tasks.test {
    useJUnitPlatform()
}

publishing {
    publications {
        create<MavenPublication>("library") {
            from(components["shadow"])
        }
    }

    repositories {
        maven {
            url = uri("${System.getenv("CI_SERVER_PROTOCOL")}://${System.getenv("CI_SERVER_HOST")}/api/v4/projects/${System.getenv("CI_PROJECT_ID")}/packages/maven")
            credentials(HttpHeaderCredentials::class) {
                name = "Job-Token"
                value = System.getenv("CI_JOB_TOKEN")
            }
            authentication {
                create("header", HttpHeaderAuthentication::class)
            }
        }
    }
}
