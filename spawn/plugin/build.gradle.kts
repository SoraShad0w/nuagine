plugins { java }
group = "fr.nuagine"
version = "1.3.0"
repositories { maven("https://repo.papermc.io/repository/maven-public/"); mavenCentral { content { excludeGroup("io.papermc.paper") } } }
val api by sourceSets.creating   // extrait de l'API de Nuagine, pour compiler seulement
dependencies { compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT"); compileOnly(api.output); "apiCompileOnly"("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT") }
java { toolchain.languageVersion.set(JavaLanguageVersion.of(21)) }
tasks.withType<JavaCompile> { options.encoding = "UTF-8" }
tasks.jar { archiveFileName.set("NuagineSpawn.jar") }
tasks.processResources { from("../positions.yml") }
