plugins {
    kotlin("jvm") version "2.4.21"
}

sourceSets {
    main {
        kotlin.srcDir("src")
    }
}

kotlin {
    jvmToolchain(26)                  // ← goes HERE, top-level
}

tasks {
    wrapper {
        gradleVersion = "9.9.3"
    }
}
