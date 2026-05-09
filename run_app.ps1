$ErrorActionPreference = 'Stop'

$mavenVersion = "3.9.6"
$mavenZip = "apache-maven-$mavenVersion-bin.zip"
$mavenDir = "apache-maven-$mavenVersion"
$mavenCmd = ".\$mavenDir\bin\mvn.cmd"

if (-Not (Test-Path $mavenCmd)) {
    Write-Host "Descargando Maven localmente (esto solo tomará unos segundos)..."
    Invoke-WebRequest "https://archive.apache.org/dist/maven/maven-3/$mavenVersion/binaries/$mavenZip" -OutFile $mavenZip
    Write-Host "Extrayendo Maven..."
    Expand-Archive $mavenZip -DestinationPath . -Force
    Remove-Item $mavenZip
}

Write-Host "Iniciando Spring Boot con Maven local..."
& $mavenCmd spring-boot:run
