plugins { java }
group = "fr.nuagine"
version = "1.4.0"
repositories { maven("https://repo.papermc.io/repository/maven-public/"); mavenCentral { content { excludeGroup("io.papermc.paper") } } }
dependencies { compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT"); compileOnly("fr.nuagine:Nuagine") }
java { toolchain.languageVersion.set(JavaLanguageVersion.of(21)) }
tasks.withType<JavaCompile> { options.encoding = "UTF-8" }
tasks.jar { archiveFileName.set("NuagineSpawn.jar") }
tasks.processResources { from("../positions.yml") }
