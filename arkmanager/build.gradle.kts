plugins {
    id("java")
    id("com.gradleup.shadow") version "8.3.8"
}

dependencies {
    implementation(project(":blockdata"))
    implementation(project(":blockgenerator"))
    implementation(project(":blockintellisense"))
    implementation(project(":blockpreprocessor"))
    implementation(project(":codegenerator"))
    implementation(project(":blockoptimizer"))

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
