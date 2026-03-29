plugins {
    kotlin("jvm") version "2.1.21"
    kotlin("plugin.spring") version "2.1.21"
    id("org.springframework.boot") version "3.5.0"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "dev.earbook"
version = "0.0.1-SNAPSHOT"

val tailwindInput = layout.projectDirectory.file("src/main/frontend/styles.css")
val tailwindOutput = layout.projectDirectory.file("src/main/resources/static/css/app.css")

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-jdbc")
    implementation("org.springframework.boot:spring-boot-starter-thymeleaf")
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    runtimeOnly("org.xerial:sqlite-jdbc")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    compilerOptions {
        freeCompilerArgs.addAll("-Xjsr305=strict")
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}

val buildCss by tasks.registering(Exec::class) {
    group = "build"
    description = "Builds Tailwind CSS using the standalone binary managed by mise."
    inputs.file(tailwindInput)
    inputs.files(fileTree("src/main/resources/templates") { include("**/*.html") })
    outputs.file(tailwindOutput)
    commandLine(
        "mise", "exec", "--",
        "tailwindcss",
        "-i", tailwindInput.asFile.absolutePath,
        "-o", tailwindOutput.asFile.absolutePath,
        "--minify"
    )
}

val watchCss by tasks.registering(Exec::class) {
    group = "build"
    description = "Watches templates and rebuilds Tailwind CSS using the standalone binary."
    commandLine(
        "mise", "exec", "--",
        "tailwindcss",
        "-i", tailwindInput.asFile.absolutePath,
        "-o", tailwindOutput.asFile.absolutePath,
        "--watch"
    )
}

tasks.named("processResources") {
    dependsOn(buildCss)
}
