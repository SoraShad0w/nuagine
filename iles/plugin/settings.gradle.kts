rootProject.name = "NuagineArbre"
// Demande Nuagine 0.6.2. Avant sa sortie : NUAGINE=<dossier plugin corrigé> gradle build --offline (voir iles/README.md)
includeBuild(System.getenv("NUAGINE") ?: "../../plugin")
