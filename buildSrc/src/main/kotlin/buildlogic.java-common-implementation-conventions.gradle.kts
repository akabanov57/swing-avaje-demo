plugins {
    id("buildlogic.java-common-conventions")
}

dependencies {
    implementation("io.avaje:avaje-inject:12.7")
    annotationProcessor("io.avaje:avaje-inject-generator:12.7")
    // Use JUnit Jupiter for testing.
    testImplementation("org.junit.jupiter:junit-jupiter:6.0.1")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

