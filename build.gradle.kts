plugins {
    `maven-publish`
    id("java")
    id("co.uzzu.dotenv.gradle") version "4.0.0"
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
}

dependencies {
    implementation("com.fasterxml.jackson.core:jackson-databind:2.17.1")
    implementation("net.bit41:blockdata:0.1.0-20250715.074650-5")
    implementation("net.bit41:codegenerator:0.1.0-20250712.085916-17")

    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
}

tasks.test {
    useJUnitPlatform()
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

tasks.test {
    useJUnitPlatform()
}

publishing {
    publications {
        create<MavenPublication>("library") {
            from(components["java"])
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
