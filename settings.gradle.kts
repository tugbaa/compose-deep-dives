pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "compose-deep-dives"

include(":app")

// One module per article, in series order.
include(":samples:modifier-node")   // 01 · Modifier.Node
include(":samples:input-system")    // 02 · Input System
include(":samples:layout-engine")   // 03 · Layout Engine
