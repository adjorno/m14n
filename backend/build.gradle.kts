plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.spring)
    alias(libs.plugins.kotlin.jpa)
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
    alias(libs.plugins.detekt)
    jacoco
    application
}

application {
    mainClass.set("com.ifochka.m14n.rest.M14nApplicationKt")
}

group = "com.ifochka.m14n.rest"
version = "0.0.1"

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

kotlin {
    jvmToolchain(21)
}

repositories {
    mavenCentral()
}

dependencies {
    implementation(libs.kotlin.stdlib)
    implementation(libs.spring.boot.starter)
    implementation(libs.kotlin.reflect)
    implementation(libs.spring.boot.starter.web)
    implementation(libs.spring.boot.starter.actuator)
    implementation(libs.spring.boot.opentelemetry)
    implementation(libs.micrometer.registry.otlp)
    implementation(libs.spring.boot.starter.data.jpa)
    implementation(libs.postgresql)
    implementation(libs.jsoup)
    implementation(libs.caffeine)
    implementation(libs.bucket4j)
    implementation(libs.spring.ai.starter.mcp.server.webmvc)

    implementation(libs.firebase.admin)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.ktor.client.cio)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.serialization.kotlinx.json)
    implementation(libs.spring.boot.starter.security)
    implementation(libs.spring.boot.starter.oauth2.rs)
    implementation(libs.springdoc.openapi.webmvc.ui)

    implementation(platform(libs.spring.modulith.bom))
    implementation(libs.spring.modulith.starter.core)
    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.spring.modulith.starter.test)

    // Project dependencies
    implementation(project(":libraries:data-source:billboard"))
    implementation(project(":libraries:m14n-api"))
}

tasks.named<org.springframework.boot.gradle.tasks.run.BootRun>("bootRun") {
    args("--spring.profiles.active=local")
    if (project.findProperty("USE_FIREBASE_EMULATOR") == "true") {
        // Firebase Admin SDK requires this env var to route token verification to the emulator.
        environment["FIREBASE_AUTH_EMULATOR_HOST"] = "localhost:9099"
        environment["USE_FIREBASE_EMULATOR"] = "true"
    }
    project.findProperty("FIREBASE_SERVICE_ACCOUNT_PATH")?.let {
        environment["FIREBASE_SERVICE_ACCOUNT_PATH"] = it.toString()
    }
}

tasks.named<Test>("test") {
    useJUnitPlatform()
}

tasks.named<Jar>("jar") {
    enabled = false
}

tasks.named<org.springframework.boot.gradle.tasks.bundling.BootJar>("bootJar") {
    archiveClassifier.set("")
    archiveBaseName.set("M14N")
}
