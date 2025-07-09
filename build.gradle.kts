plugins {
	java
	id("org.springframework.boot") version "3.5.0"
	id("io.spring.dependency-management") version "1.1.7"
	id("co.uzzu.dotenv.gradle") version "4.0.0"
}

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(21)
	}
}

repositories {
	mavenCentral()

	maven {
		name = "GitLab Registry CodeGenerator"
		url = uri("https://gitlab.bit41.net/api/v4/projects/8/packages/maven")
		credentials(HttpHeaderCredentials::class) {
			name = "Private-Token"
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
			name = "Private-Token"
			value = env.fetchOrNull("PACKAGE_READ_TOKEN")
		}
		authentication {
			create("header", HttpHeaderAuthentication::class)
		}
	}
	maven {
		name = "GitLab Registry Preprocessor"
		url = uri("https://gitlab.bit41.net/api/v4/projects/16/packages/maven")
		credentials(HttpHeaderCredentials::class) {
			name = "Private-Token"
			value = env.fetchOrNull("PACKAGE_READ_TOKEN")
		}
		authentication {
			create("header", HttpHeaderAuthentication::class)
		}
	}
}

dependencies {
	implementation("org.springframework.boot:spring-boot-starter-actuator")
	implementation("org.springframework.boot:spring-boot-starter-data-jdbc")
	implementation("org.springframework.boot:spring-boot-starter-data-jpa")
	implementation("org.springframework.boot:spring-boot-starter-web")
	implementation("org.springframework.boot:spring-boot-starter-websocket")
	implementation("org.springframework.boot:spring-boot-starter-security")

	compileOnly("org.projectlombok:lombok")
	annotationProcessor("org.projectlombok:lombok")

	implementation("net.bit41:codegenerator:0.1.0-20250707.060313-9")
	implementation("net.bit41:blockintellisense:0.1.0-20250707.060434-10")
	implementation("net.bit41:blockpreprocessor:0.1.0-20250709.071706-3")

	implementation("org.zalando:logbook-spring-boot-starter:3.12.1")
	implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.9")
	implementation("org.testcontainers:testcontainers:1.21.1")

	developmentOnly("org.springframework.boot:spring-boot-devtools")

	runtimeOnly("com.h2database:h2")
	runtimeOnly("org.postgresql:postgresql")

	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testImplementation("org.springframework.security:spring-security-test")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test> {
	useJUnitPlatform()
}
