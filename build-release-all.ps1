param(
    [string]$ModVersion = '',
    [ValidateSet('Both','Fabric','NeoForge')]
    [string]$Only = 'Both'
)

$root      = $PSScriptRoot
$origPath  = $env:PATH

function Get-ModVersion([string]$loaderDir) {
    $propsFile = Join-Path $loaderDir 'gradle.properties'
    $hit = Select-String -Path $propsFile -Pattern '^mod_version=(.+)$' | Select-Object -First 1
    if (-not $hit) { throw "No mod_version= line in $propsFile" }
    return $hit.Matches[0].Groups[1].Value.Trim()
}
$fabricVersion = Get-ModVersion (Join-Path $root 'Fabric-Loader')
$neoVersion    = Get-ModVersion (Join-Path $root 'Neoforge-Loader')
if ($fabricVersion -ne $neoVersion) { throw "mod_version differs: Fabric-Loader has $fabricVersion, Neoforge-Loader has $neoVersion" }
if (-not $ModVersion) { $ModVersion = $fabricVersion }
if ($ModVersion -ne $fabricVersion) { throw "-ModVersion $ModVersion does not match gradle.properties ($fabricVersion)" }
Write-Host "Mod version   : $ModVersion"
function Resolve-Jdk([string[]]$patterns, [string]$label) {
    foreach ($pattern in $patterns) {
        $hit = Get-ChildItem -Path $pattern -Directory -ErrorAction SilentlyContinue |
               Where-Object { Test-Path (Join-Path $_.FullName 'bin\java.exe') } |
               Sort-Object Name -Descending | Select-Object -First 1
        if ($hit) { return $hit.FullName }
    }
    throw "No $label found. Looked in: $($patterns -join ', ')"
}
$jdk23     = Resolve-Jdk @('C:\Program Files\Java\jdk-23*',
                           'C:\Program Files\Java\jdk-21*',
                           (Join-Path $env:USERPROFILE '.jdks\*-21*')) 'JDK 21/23 for 1.21.x'
$jdk25     = Resolve-Jdk @('C:\Program Files\Java\jdk-25*',
                           (Join-Path $env:USERPROFILE '.jdks\*-25.*')) 'JDK 25 for 26.x'
Write-Host "JDK for 1.21.x: $jdk23"
Write-Host "JDK for 26.x  : $jdk25"
$buildVers = @('1.21.8','1.21.9','1.21.10','1.21.11','26.1','26.2','26.3','26.4')

$neoSkip = @()

$loaders = @(
    [pscustomobject]@{ Name='Fabric';   Dir=(Join-Path $root 'Fabric-Loader');   RelPrefix="moltenveins-$ModVersion-";          Skip=@() },
    [pscustomobject]@{ Name='NeoForge'; Dir=(Join-Path $root 'Neoforge-Loader'); RelPrefix="moltenveins-neoforge-$ModVersion-"; Skip=$neoSkip }
)
if ($Only -ne 'Both') { $loaders = $loaders | Where-Object { $_.Name -eq $Only } }

function Get-VersionKey([string]$ver) {
    if ($ver -eq '26.1') { return 'mc26.1-26.1.1-26.1.2' } else { return "mc$ver" }
}

$snapRoot = Join-Path $root '.basesnapshot'

$newerApiPattern = 'resources\.Identifier|KeyMapping\.Category|GuiGraphicsExtractor|sendOverlayMessage|KeyMappingHelper|BreakBlockEvent|extractRenderState'

function Test-BaseClean([string]$loaderDir) {
    $hits = Get-ChildItem -Path (Join-Path $loaderDir 'src') -Recurse -File -Include *.java -ErrorAction SilentlyContinue |
            Select-String -Pattern $newerApiPattern -List
    return -not $hits
}

$snapFiles = @('gradle.properties', 'build.gradle', 'gradle\wrapper\gradle-wrapper.properties')

function New-BaseSnapshot([string]$loaderDir, [string]$snapDir) {
    New-Item -ItemType Directory -Force -Path $snapDir | Out-Null
    Copy-Item (Join-Path $loaderDir 'src') $snapDir -Recurse -Force
    foreach ($f in $snapFiles) {
        $p = Join-Path $loaderDir $f
        if (Test-Path $p) {
            $target = Join-Path $snapDir $f
            New-Item -ItemType Directory -Force -Path (Split-Path $target -Parent) | Out-Null
            Copy-Item $p $target -Force
        }
    }
}

function Restore-BaseSnapshot([string]$loaderDir, [string]$snapDir) {
    Remove-Item (Join-Path $loaderDir 'src') -Recurse -Force -ErrorAction SilentlyContinue
    Copy-Item (Join-Path $snapDir 'src') $loaderDir -Recurse -Force
    foreach ($f in $snapFiles) {
        $p = Join-Path $snapDir $f
        if (Test-Path $p) { Copy-Item $p (Join-Path $loaderDir $f) -Force }
    }
}

foreach ($loader in $loaders) {
    $snapDir = Join-Path $snapRoot $loader.Name
    if (-not (Test-BaseClean $loader.Dir)) {
        Write-Host "ABORT: $($loader.Name) base sources already contain newer-version APIs." -ForegroundColor Red
        Write-Host "       A previous build left a per-version file behind. Fix the base tree, then re-run." -ForegroundColor Red
        exit 1
    }
    Remove-Item $snapDir -Recurse -Force -ErrorAction SilentlyContinue
    New-BaseSnapshot $loader.Dir $snapDir
    Write-Host "Captured pristine base snapshot for $($loader.Name)" -ForegroundColor DarkGray
}

$ok = @(); $bad = @()

foreach ($loader in $loaders) {
    $releases = Join-Path $loader.Dir 'releases'
    New-Item -ItemType Directory -Force -Path $releases | Out-Null

    foreach ($ver in $buildVers) {
        if ($loader.Skip -contains $ver) {
            Write-Host ""
            Write-Host "==== $($loader.Name)  MC $ver  SKIPPED (not buildable upstream yet) ====" -ForegroundColor DarkYellow
            continue
        }
        $jdk = if ($ver.StartsWith('26.')) { $jdk25 } else { $jdk23 }
        $env:JAVA_HOME = $jdk
        $env:PATH      = "$jdk\bin;$origPath"

        Write-Host ""
        Write-Host "==== $($loader.Name)  MC $ver  (JDK $(Split-Path $jdk -Leaf)) ====" -ForegroundColor Cyan

        Restore-BaseSnapshot $loader.Dir (Join-Path $snapRoot $loader.Name)

        Push-Location $loader.Dir
        try {
            $key = Get-VersionKey $ver
            $src = Join-Path $loader.Dir "build/libs/moltenveins-$ModVersion-$key.jar"
            $dst = Join-Path $releases "$($loader.RelPrefix)$key.jar"
            if (Test-Path $src) { Remove-Item $src -Force }
            $plain = Join-Path $loader.Dir "build/libs/moltenveins-$ModVersion.jar"
            if (Test-Path $plain) { Remove-Item $plain -Force }
            $startedAt = Get-Date

            & .\build-version.ps1 -version $ver | Out-Host
            if ((Test-Path $src) -and ((Get-Item $src).LastWriteTime -ge $startedAt)) {
                Copy-Item $src $dst -Force
                Write-Host "STAGED -> $(Split-Path $dst -Leaf)" -ForegroundColor Green
                $ok += "$($loader.Name) $ver"
            } else {
                Write-Host "NO JAR produced for $($loader.Name) $ver" -ForegroundColor Red
                $bad += "$($loader.Name) $ver"
            }
        }
        finally { Pop-Location }
    }
}

$env:PATH = $origPath

foreach ($loader in $loaders) {
    $snapDir = Join-Path $snapRoot $loader.Name
    if (Test-Path (Join-Path $snapDir 'src')) {
        Restore-BaseSnapshot $loader.Dir $snapDir
        Remove-Item $snapDir -Recurse -Force -ErrorAction SilentlyContinue
    }
}

Write-Host ""
Write-Host "======== RELEASE BUILD SUMMARY ========" -ForegroundColor Cyan
Write-Host ("Staged: {0}   Failed: {1}" -f $ok.Count, $bad.Count)
if ($bad.Count) { $bad | ForEach-Object { Write-Host "  FAILED $_" -ForegroundColor Red } }
