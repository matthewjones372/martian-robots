plugins {
    kotlin("jvm") version "2.5.0"
    application
    id("com.diffplug.spotless") version "8.12.0"
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("io.arrow-kt:arrow-core:2.3.0")

    testImplementation("io.kotest:kotest-runner-junit5:6.2.7")
    testImplementation("io.kotest:kotest-assertions-core:6.2.7")
    testImplementation("io.kotest:kotest-assertions-arrow:6.2.7")
    testImplementation("io.kotest:kotest-property:6.2.7")
}

kotlin {
    jvmToolchain(21)
}

application {
    mainClass = "com.matthewjones.martianrobots.app.MainKt"
}

tasks.named<JavaExec>("run") {
    standardInput = System.`in`
}

tasks.test {
    useJUnitPlatform()
}

spotless {
    kotlin { ktfmt("0.64").kotlinlangStyle() }
    kotlinGradle { ktlint("1.8.0") }
}
