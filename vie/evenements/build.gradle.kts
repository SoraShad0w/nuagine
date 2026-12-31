plugins { java }
group = "fr.nuagine"
version = "1.0.0"
repositories { maven("https://repo.papermc.io/repository/maven-public/"); mavenCentral { content { excludeGroup("io.papermc.paper") } } }
dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
}
sourceSets.main { java.srcDir("../commun") }       // petites classes partagées, recopiées dans chaque plugin
java { toolchain.languageVersion.set(JavaLanguageVersion.of(21)) }
tasks.withType<JavaCompile> { options.encoding = "UTF-8" }
tasks.processResources { filteringCharset = "UTF-8"; filesMatching("plugin.yml") { expand("version" to project.version) } }
tasks.jar { archiveFileName.set("NuagineEvenements.jar") }
