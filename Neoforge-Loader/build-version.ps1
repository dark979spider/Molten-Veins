param(
    [Parameter(Mandatory=$true)]
    [string]$version,
    [string]$task = "build"
)

Write-Host "========================================"
Write-Host "Building Molten Veins (NeoForge) for Minecraft $version"
Write-Host "========================================"

$swapFiles = [ordered]@{
    "MoltenVeins.java"             = "src/main/java/com/moltenveins/MoltenVeins.java"
    "MoltenVeinsClient.java"       = "src/main/java/com/moltenveins/MoltenVeinsClient.java"
    "VeinMineKeyPayload.java"      = "src/main/java/com/moltenveins/VeinMineKeyPayload.java"
    "MoltenVeinsConfigScreen.java" = "src/main/java/com/moltenveins/MoltenVeinsConfigScreen.java"
    "MouseHandlerMixin.java"       = "src/main/java/com/moltenveins/mixin/client/MouseHandlerMixin.java"
    "moltenveins.mixins.json"      = "src/main/resources/moltenveins.mixins.json"
    "OreSmeltingRegistry.java"     = "src/main/java/com/moltenveins/OreSmeltingRegistry.java"
    "AutoSmelter.java"             = "src/main/java/com/moltenveins/AutoSmelter.java"
    "BlockMixin.java"              = "src/main/java/com/moltenveins/mixin/BlockMixin.java"
}

$cfg = @{
    "1.21.8"  = @{ src=$null;     neo="21.8.53";        range="[1.21.8]";    java="21"; suffix="1.21.8" }
    "1.21.9"  = @{ src="1.21.9";  neo="21.9.16-beta";   range="[1.21.9]";    java="21"; suffix="1.21.9" }
    "1.21.10" = @{ src="1.21.9";  neo="21.10.64";       range="[1.21.10]";   java="21"; suffix="1.21.10" }
    "1.21.11" = @{ src="1.21.11"; neo="21.11.42";       range="[1.21.11]";   java="21"; suffix="1.21.11" }
    "26.1"    = @{ src="26.1";    neo="26.1.2.78";      range="[26.1,26.2)"; java="25"; suffix="26.1-26.1.1-26.1.2" }
    "26.2"    = @{ src="26.2";    neo="26.2.0.8-beta";  range="[26.2,26.3)"; java="25"; suffix="26.2" }
    "26.3"    = @{ src="26.3";    neo="26.3.0.76";      range="[26.3,26.4)"; java="25"; suffix="26.3" }
    "26.4"    = @{ src="26.4";    neo="26.4.0.31-beta"; range="[26.4,26.5)"; java="25"; suffix="26.4" }
    "26.4.1"  = @{ src="26.4";    neo="26.4.1.7-beta";  range="[26.4,26.5)"; java="25"; suffix="26.4.1" }
}

if (-not $cfg.ContainsKey($version)) {
    Write-Host "Unknown version: $version"
    Write-Host "Supported: $(($cfg.Keys | Sort-Object { [version]$_ }) -join ', ')"
    exit 1
}
$v = $cfg[$version]

$backupDir = ".mvbackup"
New-Item -ItemType Directory -Force -Path $backupDir | Out-Null
foreach ($name in $swapFiles.Keys) {
    if (Test-Path $swapFiles[$name]) { Copy-Item $swapFiles[$name] "$backupDir/$name" -Force }
}
Copy-Item "gradle.properties" "$backupDir/gradle.properties" -Force

function Set-Prop([string]$text, [string]$key, [string]$value) {
    $pattern = "(?m)^$([regex]::Escape($key))=[^\r\n]*"
    if ($text -notmatch $pattern) { throw "gradle.properties has no '$key=' line to patch" }
    return [regex]::Replace($text, $pattern, "$key=$value".Replace('$', '$$'))
}

function Restore-Base {
    foreach ($name in $swapFiles.Keys) {
        if (Test-Path "$backupDir/$name") { Copy-Item "$backupDir/$name" $swapFiles[$name] -Force }
    }
    Copy-Item "$backupDir/gradle.properties" "gradle.properties" -Force
    Write-Host "Project restored to 1.21.8 base"
}

try {
    if ($v.src) {
        $vdir = "versions/$($v.src)"
        foreach ($name in $swapFiles.Keys) {
            $ov = Join-Path $vdir $name
            if (Test-Path $ov) { Copy-Item $ov $swapFiles[$name] -Force; Write-Host "  applied $name" }
        }
    }

    $props = Get-Content "gradle.properties" -Raw
    $props = Set-Prop $props 'neo_version' $v.neo
    $props = Set-Prop $props 'minecraft_version_range' $v.range
    $props = Set-Prop $props 'minecraft_version' $version
    $props = Set-Prop $props 'java_version' $v.java
    Set-Content "gradle.properties" $props -NoNewline

    if ($task -ne "build") {
        Write-Host "Running Gradle $task (neo $($v.neo), Java $($v.java))..."
        .\gradlew.bat $task --no-daemon
        return
    }

    Write-Host "Running Gradle build (neo $($v.neo), Java $($v.java))..."
    .\gradlew.bat build --no-daemon --stacktrace

    if ($LASTEXITCODE -eq 0) {
        $modVersion = ((Get-Content "gradle.properties" | Select-String "^mod_version=(.*)").Matches.Groups[1].Value)
        if (-not $modVersion) { throw "gradle.properties has no mod_version= line" }
        $srcJar = "build/libs/moltenveins-$modVersion.jar"
        $dstJar = "build/libs/moltenveins-$modVersion-mc$($v.suffix).jar"
        if (Test-Path $srcJar) {
            Copy-Item $srcJar $dstJar -Force
            Write-Host ""
            Write-Host "BUILD SUCCESSFUL"
            Write-Host "Output: $dstJar"
        }
    } else {
        Write-Host "BUILD FAILED for $version"
    }
}
finally {
    Restore-Base
}
