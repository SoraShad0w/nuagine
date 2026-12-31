plugins { java }
group = "fr.nuagine"
version = "1.0.0"
repositories { maven("https://repo.papermc.io/repository/maven-public/"); mavenCentral { content { excludeGroup("io.papermc.paper") } } }
val api: SourceSet by sourceSets.creating   // extrait de l'API de Nuagine, pour compiler seulement
dependencies { "apiCompileOnly"("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT"); compileOnly(api.output); compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT"); testImplementation("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT"); testImplementation("org.junit.jupiter:junit-jupiter:5.11.4"); testRuntimeOnly("org.junit.platform:junit-platform-launcher") }
tasks.test { useJUnitPlatform() }
java { toolchain.languageVersion.set(JavaLanguageVersion.of(21)) }
tasks.withType<JavaCompile> { options.encoding = "UTF-8"; options.compilerArgs.add("-Xlint:-deprecation") }
tasks.processResources { filteringCharset = "UTF-8"; filesMatching("plugin.yml") { expand("version" to project.version) } }
tasks.jar { archiveFileName.set("NuagineNuage.jar") }
