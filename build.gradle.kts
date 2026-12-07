plugins {
    id("java-library")
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://jitpack.io")
    maven("https://repo.extendedclip.com/content/repositories/placeholderapi/")
    maven("https://repo.nexomc.com/releases")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.3.build.+")

    // Vault - opcjonalne nagrody pieniężne (klucz money w nagrodach)
    compileOnly("com.github.MilkBowl:VaultAPI:1.7.1") {
        isTransitive = false
    }

    // PlaceholderAPI - opcjonalne placeholdery w wiadomościach i menu oraz %dcquests_...%
    compileOnly("me.clip:placeholderapi:2.12.3")

    // Nexo - opcjonalne przedmioty Nexo w menu (material: "nexo:<id>") i w filtrach zadań
    compileOnly("com.nexomc:nexo:1.30.2") {
        isTransitive = false
    }

    // SQLite - sterownik dostarcza Paper w runtime
    compileOnly("org.xerial:sqlite-jdbc:3.49.1.0")
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(25)
}

tasks {
    withType<JavaCompile> {
        options.encoding = "UTF-8"
        options.release = 25
        // Pokazuje użycie przestarzałego API Bukkit/Paper
        options.compilerArgs.add("-Xlint:deprecation")
    }
    jar {
        archiveClassifier.set("")
    }
    processResources {
        filteringCharset = "UTF-8"
        val props = mapOf("version" to version)
        // Bez tego zmiana samej wersji nie unieważnia zadania i paper-plugin.yml w jarze zostaje ze starym numerem
        inputs.properties(props)
        filesMatching("paper-plugin.yml") {
            expand(props)
        }
    }
}
