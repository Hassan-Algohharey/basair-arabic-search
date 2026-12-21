plugins {
    kotlin("jvm") version "2.2.10"
    application
}

repositories {
    maven("https://hassan-algohharey.github.io/basair-arabic-search/maven/") {
        content { includeGroup("io.github.hassan-algohharey") }
    }
    mavenCentral()
}

dependencies {
    implementation("io.github.hassan-algohharey:basair-arabic-search:0.1.0")
}

kotlin { jvmToolchain(17) }

application {
    mainClass.set("CatalogKt")
    applicationDefaultJvmArgs = listOf("-Dfile.encoding=UTF-8")
}
