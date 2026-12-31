plugins { java }
group = "fr.nuagine"
version = "1.0.1"
repositories { maven("https://repo.papermc.io/repository/maven-public/"); mavenCentral { content { excludeGroup("io.papermc.paper") } } }
dependencies { compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT"); compileOnly("fr.nuagine:Nuagine") }   // Nuagine : compilé depuis ../../plugin
sourceSets.main { java.srcDir("../commun") }       // petites classes partagées, recopiées dans chaque plugin
java { toolchain.languageVersion.set(JavaLanguageVersion.of(21)) }
tasks.withType<JavaCompile> { options.encoding = "UTF-8" }
tasks.processResources { val v = project.version.toString(); inputs.property("version", v); filesMatching("plugin.yml") { expand("version" to v) } }
tasks.jar { archiveFileName.set("NuagineEvenements.jar") }
