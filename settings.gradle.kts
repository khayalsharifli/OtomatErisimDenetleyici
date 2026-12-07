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

rootProject.name = "OtomatErisimDenetleyici"

// Katmanlar (Clean Architecture):
//   :domain        -> saf Kotlin; otomatlar, politikalar ve TÜM iş mantığı (use case'ler)
//   :presentation  -> ViewModel'ler ve UiState; yalnızca use case'leri çağırır
//   :ui            -> Jetpack Compose ekranları; yalnızca UiState'i çizer, olayları ViewModel'e iletir
//   :app           -> Activity, bağımlılık konteyneri, manifest
include(":domain", ":presentation", ":ui", ":app")
