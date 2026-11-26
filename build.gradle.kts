plugins {
    id("java")
//    id("io.qameta.allure") version "4.3.0"
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
//    testImplementation(platform("org.junit:junit-bom:6.0.0"))
//    testImplementation("org.junit.jupiter:junit-jupiter")
//    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("com.microsoft.playwright:playwright:1.64.0")
    testImplementation("org.testng:testng:7.12.0")
    testImplementation("com.jayway.jsonpath:json-path:3.0.0")
    // Used by DataProviderUtil; declared directly instead of relying on Playwright's copy
    testImplementation("com.google.code.gson:gson:2.14.0")
    testImplementation(platform("io.qameta.allure:allure-bom:3.0.0"))
    testImplementation("io.qameta.allure:allure-testng")

}



tasks.test {
    useTestNG {
        suites(
            "src/test/resources/testng.xml"
        )
//        includeGroups("smoke")
        System.getProperty("browser")?.let { systemProperty("browser", it) }
        System.getProperty("env")?.let { systemProperty("env", it) }

    }

    testLogging {
        events(
            "passed", "failed",
            "skipped"
        )
        showStandardStreams = false
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }

}

// Runs the Playwright CLI, e.g. ./gradlew playwright --args="install --with-deps"
tasks.register<JavaExec>("playwright") {
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.microsoft.playwright.CLI")
}