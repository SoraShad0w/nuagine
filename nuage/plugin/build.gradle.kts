plugins { java }
group = "fr.nuagine"
version = "1.0.2"
repositories { maven("https://repo.papermc.io/repository/maven-public/"); mavenCentral { content { excludeGroup("io.papermc.paper") } } }
dependencies { compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT"); compileOnly("fr.nuagine:Nuagine"); testImplementation("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT"); testImplementation("org.junit.jupiter:junit-jupiter:5.11.4"); testRuntimeOnly("org.junit.platform:junit-platform-launcher") }   // Nuagine : compilé depuis ../../plugin, ou -Pnuagine=<dossier>
tasks.test { useJUnitPlatform() }
java { toolchain.languageVersion.set(JavaLanguageVersion.of(21)) }
tasks.withType<JavaCompile> { options.encoding = "UTF-8"; options.compilerArgs.add("-Xlint:-deprecation") }
tasks.processResources { inputs.property("version", version); inputs.property("version", version); filteringCharset = "UTF-8"; filesMatching("plugin.yml") { expand("version" to project.version) } }
tasks.jar { archiveFileName.set("NuagineNuage.jar") }
