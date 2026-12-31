# Télécharge le dernier Paper 1.21.11 stable et vérifie le fichier
$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
$b = Invoke-RestMethod 'https://fill.papermc.io/v3/projects/paper/versions/1.21.11/builds/latest'
$d = $b.downloads.'server:default'
Invoke-WebRequest $d.url -OutFile 'paper.tmp' -UseBasicParsing
if ((Get-FileHash 'paper.tmp' -Algorithm SHA256).Hash -ne $d.checksums.sha256) { Remove-Item 'paper.tmp'; throw 'Fichier Paper corrompu, relance.' }
Move-Item 'paper.tmp' 'paper.jar' -Force
