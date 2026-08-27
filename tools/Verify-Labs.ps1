[CmdletBinding()]
param(
    [switch]$Build
)

$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent $PSScriptRoot
$manifestPath = Join-Path $PSScriptRoot 'lab-manifest.json'
$manifest = Get-Content -LiteralPath $manifestPath -Raw | ConvertFrom-Json
$courseReadme = Get-Content -LiteralPath (Join-Path $repoRoot 'README.md') -Raw
$errors = [System.Collections.Generic.List[string]]::new()
$coordinates = [System.Collections.Generic.HashSet[string]]::new()

function Get-SourceFingerprint([string]$sourceRoot) {
    $records = Get-ChildItem -LiteralPath $sourceRoot -Recurse -File |
        Sort-Object FullName |
        ForEach-Object {
            $relativePath = $_.FullName.Substring($sourceRoot.Length + 1).Replace('\', '/')
            "$relativePath=$((Get-FileHash -LiteralPath $_.FullName -Algorithm SHA256).Hash)"
        }
    $bytes = [Text.Encoding]::UTF8.GetBytes(($records -join "`n"))
    return [Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($bytes))
}

foreach ($lab in $manifest.labs) {
    $number = [int]$lab.number
    $numberPadded = '{0:D2}' -f $number
    $labRoot = Join-Path $repoRoot "lab$number"
    $pomPath = Join-Path $labRoot 'pom.xml'
    $guidePath = Join-Path $labRoot 'README.md'
    $applicationPath = Join-Path $labRoot 'src\main\resources\application.yml'

    try {
        [xml]$pom = Get-Content -LiteralPath $pomPath -Raw
    }
    catch {
        $errors.Add("Lab $number POM is not valid XML: $($_.Exception.Message)")
        continue
    }

    $expectedName = "Storefront API - $($manifest.courseId) Lab ${numberPadded}: $($lab.title)"
    if ($pom.project.groupId -ne $manifest.groupId) {
        $errors.Add("Lab $number groupId is '$($pom.project.groupId)', expected '$($manifest.groupId)'.")
    }
    if ($pom.project.artifactId -ne $lab.artifactId) {
        $errors.Add("Lab $number artifactId is '$($pom.project.artifactId)', expected '$($lab.artifactId)'.")
    }
    if ($pom.project.version -ne $manifest.version) {
        $errors.Add("Lab $number version is '$($pom.project.version)', expected '$($manifest.version)'.")
    }
    if ($pom.project.name -ne $expectedName) {
        $errors.Add("Lab $number project name does not match the canonical lesson title.")
    }
    if ($pom.project.properties.'java.version' -ne $manifest.javaVersion) {
        $errors.Add("Lab $number Java version is '$($pom.project.properties.'java.version')', expected '$($manifest.javaVersion)'.")
    }

    $coordinate = "$($pom.project.groupId):$($pom.project.artifactId):$($pom.project.version)"
    if (-not $coordinates.Add($coordinate)) {
        $errors.Add("Duplicate Maven coordinate: $coordinate")
    }

    if (-not (Test-Path -LiteralPath $guidePath)) {
        $errors.Add("Lab $number is missing README.md.")
    }
    else {
        $guide = Get-Content -LiteralPath $guidePath -Raw
        $expectedHeading = "# Lab $numberPadded — $($lab.title)"
        if (-not $guide.StartsWith($expectedHeading)) {
            $errors.Add("Lab $number guide heading does not match the canonical lesson title.")
        }
        foreach ($heading in @('## Build and run', '## Learning objectives', '## Lab focus', '## Reinforcement path', '## Environment')) {
            if (-not $guide.Contains($heading)) {
                $errors.Add("Lab $number guide is missing '$heading'.")
            }
        }
        if (-not $guide.Contains("target/$($lab.jar)")) {
            $errors.Add("Lab $number guide does not name its expected executable JAR.")
        }
        if ($lab.reusesPreviousSource -and -not $guide.Contains('Reinforcement note:')) {
            $errors.Add("Lab $number guide does not explain its deliberate source reuse.")
        }
    }

    $expectedTableRow = "| [lab$number](lab$number/) | $number | $($lab.title) |"
    if (-not $courseReadme.Contains($expectedTableRow)) {
        $errors.Add("Course table entry for lab $number does not match the canonical lesson title.")
    }

    $application = Get-Content -LiteralPath $applicationPath -Raw
    if ($application -notmatch "(?m)^\s+name:\s+$([regex]::Escape($manifest.runtimeApplicationName))\s*$") {
        $errors.Add("Lab $number runtime application name is not '$($manifest.runtimeApplicationName)'.")
    }

    if ($lab.reusesPreviousSource) {
        $previousSource = Join-Path $repoRoot "lab$($number - 1)\src"
        $currentSource = Join-Path $labRoot 'src'
        if ((Get-SourceFingerprint $previousSource) -ne (Get-SourceFingerprint $currentSource)) {
            $errors.Add("Lab $number is marked as deliberate source reuse but differs from lab $($number - 1).")
        }
    }

    if ($Build) {
        Write-Host "[build] lab$number"
        $buildOutput = & mvn -q -f $pomPath clean package 2>&1
        $buildExitCode = $LASTEXITCODE
        if ($buildExitCode -ne 0) {
            $errors.Add("Lab $number Maven package failed with exit code ${buildExitCode}:`n$($buildOutput -join "`n")")
        }
        elseif (-not (Test-Path -LiteralPath (Join-Path $labRoot "target\$($lab.jar)"))) {
            $errors.Add("Lab $number did not produce target/$($lab.jar).")
        }
    }
}

$staleReferences = & git -C $repoRoot grep -n 'storefront-api-1\.0\.jar' -- . 2>$null
if ($LASTEXITCODE -eq 0) {
    $errors.Add("Stale executable JAR references remain:`n$($staleReferences -join "`n")")
}
elseif ($LASTEXITCODE -gt 1) {
    $errors.Add("git grep failed with exit code $LASTEXITCODE.")
}

if ($errors.Count -gt 0) {
    Write-Error ("Lab verification failed:`n- " + ($errors -join "`n- "))
    exit 1
}

Write-Host "Verified $($manifest.labs.Count) labs: canonical identities, unique coordinates, reinforcement guides, runtime names, and intentional source reuse."
if ($Build) {
    Write-Host 'All Maven packages and expected executable JARs verified.'
}
