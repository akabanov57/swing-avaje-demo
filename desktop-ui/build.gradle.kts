
plugins {
    id("buildlogic.java-application-conventions")
}

dependencies {
    implementation(project(":core-api"))
    runtimeOnly(project(":core"))
    // UI: FlatLaf & MiGLayout
    implementation("com.formdev:flatlaf:3.8")
    implementation("com.miglayout:miglayout-swing:11.5.2")
}

application {
    mainModule.set("swing.avaje.demo.desktop.ui")
    mainClass.set("com.example.ui.AppLauncher")
}