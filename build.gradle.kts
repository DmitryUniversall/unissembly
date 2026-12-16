plugins {
    kotlin("jvm") version "2.3.10"
    application
}

group = "com.universall"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.yaml:snakeyaml:2.5")
    testImplementation(kotlin("test"))
}

application {
    mainClass.set("main.MainKt")
}

kotlin {
    jvmToolchain(17)
}

tasks.test {
    useJUnitPlatform()
}
