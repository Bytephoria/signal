repositories {
    mavenCentral()
}

dependencies {
    api(project(":"))
    compileOnlyApi("org.spongepowered:configurate-core:4.2.0")
    testImplementation("org.spongepowered:configurate-core:4.2.0")
}