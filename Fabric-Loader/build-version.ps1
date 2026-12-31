param(
    [Parameter(Mandatory=$true)]
    [string]$version
)

Write-Host "========================================"
Write-Host "Building Molten Veins for Minecraft $version"
Write-Host "========================================"

$originalClient = Get-Content "src/client/java/com/moltenveins/MoltenVeinsClient.java" -Raw
$originalPayload = Get-Content "src/main/java/com/moltenveins/VeinMineKeyPayload.java" -Raw
$originalLang = Get-Content "src/main/resources/assets/moltenveins/lang/en_us.json" -Raw
$originalProps = Get-Content "gradle.properties" -Raw
$originalBuildGradle = Get-Content "build.gradle" -Raw
$originalFabricMod = Get-Content "src/main/resources/fabric.mod.json" -Raw
$originalMixins = Get-Content "src/main/resources/moltenveins.mixins.json" -Raw
$originalConfigScreen = Get-Content "src/client/java/com/moltenveins/MoltenVeinsConfigScreen.java" -Raw
$originalMoltenVeins = Get-Content "src/main/java/com/moltenveins/MoltenVeins.java" -Raw
$originalClientMixins = Get-Content "src/client/resources/moltenveins.client.mixins.json" -Raw
$originalMouseMixin = Get-Content "src/client/java/com/moltenveins/mixin/client/MouseHandlerMixin.java" -Raw
$originalOreRegistry = Get-Content "src/main/java/com/moltenveins/OreSmeltingRegistry.java" -Raw
$originalAutoSmelter = Get-Content "src/main/java/com/moltenveins/AutoSmelter.java" -Raw
$originalBlockMixin = Get-Content "src/main/java/com/moltenveins/mixin/BlockMixin.java" -Raw
$originalModMineCompat = Get-Content "src/main/java/com/moltenveins/ModMineCompat.java" -Raw

$wrapperProps = "gradle/wrapper/gradle-wrapper.properties"
$originalWrapper = Get-Content $wrapperProps -Raw

function Set-GradleWrapper([string]$gradleVersion) {
    Write-Host "  using Gradle $gradleVersion for this build"
    $w = Get-Content $wrapperProps -Raw
    if ($w -notmatch "gradle-[0-9.]+-bin\.zip") { throw "gradle-wrapper.properties has no gradle-<version>-bin.zip URL to patch" }
    $w = $w -replace "gradle-[0-9.]+-bin\.zip", "gradle-$gradleVersion-bin.zip"
    Set-Content $wrapperProps $w -NoNewline
}

function Set-Prop([string]$text, [string]$key, [string]$value) {
    $pattern = "(?m)^$([regex]::Escape($key))=[^\r\n]*"
    if ($text -notmatch $pattern) { throw "gradle.properties has no '$key=' line to patch" }
    return [regex]::Replace($text, $pattern, "$key=$value".Replace('$', '$$'))
}

function Restore-Defaults {
    Write-Host "Project restored to 1.21.8 defaults"
    Set-Content $wrapperProps $originalWrapper -NoNewline
    Set-Content "src/client/java/com/moltenveins/MoltenVeinsClient.java" $originalClient -NoNewline
    Set-Content "src/main/java/com/moltenveins/VeinMineKeyPayload.java" $originalPayload -NoNewline
    Set-Content "src/main/resources/assets/moltenveins/lang/en_us.json" $originalLang -NoNewline
    Set-Content "gradle.properties" $originalProps -NoNewline
    Set-Content "build.gradle" $originalBuildGradle -NoNewline
    Set-Content "src/main/resources/fabric.mod.json" $originalFabricMod -NoNewline
    Set-Content "src/main/resources/moltenveins.mixins.json" $originalMixins -NoNewline
    Set-Content "src/client/java/com/moltenveins/MoltenVeinsConfigScreen.java" $originalConfigScreen -NoNewline
    Set-Content "src/main/java/com/moltenveins/MoltenVeins.java" $originalMoltenVeins -NoNewline
    Set-Content "src/client/resources/moltenveins.client.mixins.json" $originalClientMixins -NoNewline
    Set-Content "src/client/java/com/moltenveins/mixin/client/MouseHandlerMixin.java" $originalMouseMixin -NoNewline
    Set-Content "src/main/java/com/moltenveins/OreSmeltingRegistry.java" $originalOreRegistry -NoNewline
    Set-Content "src/main/java/com/moltenveins/AutoSmelter.java" $originalAutoSmelter -NoNewline
    Set-Content "src/main/java/com/moltenveins/mixin/BlockMixin.java" $originalBlockMixin -NoNewline
    Set-Content "src/main/java/com/moltenveins/ModMineCompat.java" $originalModMineCompat -NoNewline
}

$is26 = $version.StartsWith("26.")

try {
    $props = Get-Content "gradle.properties" -Raw

    switch ($version) {
        "1.21.8" {
            $props = Set-Prop $props 'minecraft_version' '1.21.8'
            $props = Set-Prop $props 'fabric_version' '0.136.1+1.21.8'
        }
        "1.21.9" {
            $props = Set-Prop $props 'minecraft_version' '1.21.9'
            $props = Set-Prop $props 'fabric_version' '0.134.1+1.21.9'
            Write-Host "Applying 1.21.9+ KeyMapping changes..."
            Copy-Item "versions/1.21.9/MoltenVeinsClient.java" "src/client/java/com/moltenveins/MoltenVeinsClient.java" -Force
            Copy-Item "versions/1.21.9/en_us.json" "src/main/resources/assets/moltenveins/lang/en_us.json" -Force
        }
        "1.21.10" {
            $props = Set-Prop $props 'minecraft_version' '1.21.10'
            $props = Set-Prop $props 'fabric_version' '0.136.0+1.21.10'
            Write-Host "Applying 1.21.9+ KeyMapping changes..."
            Copy-Item "versions/1.21.9/MoltenVeinsClient.java" "src/client/java/com/moltenveins/MoltenVeinsClient.java" -Force
            Copy-Item "versions/1.21.9/en_us.json" "src/main/resources/assets/moltenveins/lang/en_us.json" -Force
        }
        "1.21.11" {
            $props = Set-Prop $props 'minecraft_version' '1.21.11'
            $props = Set-Prop $props 'fabric_version' '0.136.1+1.21.11'
            Write-Host "Applying 1.21.9+ KeyMapping changes..."
            Copy-Item "versions/1.21.9/MoltenVeinsClient.java" "src/client/java/com/moltenveins/MoltenVeinsClient.java" -Force
            Write-Host "Applying 1.21.11 Identifier changes..."
            Copy-Item "versions/1.21.11/MoltenVeinsClient.java" "src/client/java/com/moltenveins/MoltenVeinsClient.java" -Force
            Copy-Item "versions/1.21.11/VeinMineKeyPayload.java" "src/main/java/com/moltenveins/VeinMineKeyPayload.java" -Force
            Copy-Item "versions/1.21.11/en_us.json" "src/main/resources/assets/moltenveins/lang/en_us.json" -Force
            Copy-Item "versions/1.21.11/OreSmeltingRegistry.java" "src/main/java/com/moltenveins/OreSmeltingRegistry.java" -Force
        }
        {$_ -in "26.1", "26.1.1", "26.1.2", "26.2", "26.3", "26.4"} {
            Write-Host "Applying 26.1+ changes (unobfuscated, Java 25, new Loom)..."
            
            switch ($version) {
                "26.1"   { 
                    $props = Set-Prop $props 'minecraft_version' '26.1'
                    $props = Set-Prop $props 'fabric_version' '0.145.1+26.1'
                }
                "26.1.1" { 
                    $props = Set-Prop $props 'minecraft_version' '26.1.1'
                    $props = Set-Prop $props 'fabric_version' '0.145.3+26.1.1'
                }
                "26.1.2" { 
                    $props = Set-Prop $props 'minecraft_version' '26.1.2'
                    $props = Set-Prop $props 'fabric_version' '0.145.4+26.1.2'
                }
                "26.2"   { 
                    $props = Set-Prop $props 'minecraft_version' '26.2'
                    $props = Set-Prop $props 'fabric_version' '0.152.1+26.2'
                }
                "26.3"   {
                    $props = Set-Prop $props 'minecraft_version' '26.3'
                    $props = Set-Prop $props 'fabric_version' '0.161.0+26.3'
                }
                "26.4"   {
                    $props = Set-Prop $props 'minecraft_version' '26.4'
                    $props = Set-Prop $props 'fabric_version' '0.169.4+26.4'
                }
            }
            
            if ($version -eq "26.4") {
                $props = Set-Prop $props 'loader_version' '0.20.1'
                $props = Set-Prop $props 'loom_version' '1.19-SNAPSHOT'
                Set-GradleWrapper "9.8.2"
            } elseif ($version -eq "26.3") {
                $props = Set-Prop $props 'loader_version' '0.19.5'
                $props = Set-Prop $props 'loom_version' '1.17-SNAPSHOT'
                Set-GradleWrapper "9.6.0"
            } elseif ($version -eq "26.2") {
                $props = Set-Prop $props 'loader_version' '0.18.6'
                $props = Set-Prop $props 'loom_version' '1.17-SNAPSHOT'
                Set-GradleWrapper "9.6.0"
            } else {
                $props = Set-Prop $props 'loader_version' '0.18.6'
                $props = Set-Prop $props 'loom_version' '1.15-SNAPSHOT'
            }
            
            if ($version -eq "26.4") {
                $verDir = "versions/26.4"
            } elseif ($version -eq "26.3") {
                $verDir = "versions/26.3"
            } elseif ($version -eq "26.2") {
                $verDir = "versions/26.2"
            } else {
                $verDir = "versions/26.1"
            }
            
            Copy-Item "$verDir/build.gradle" "build.gradle" -Force
            
            Copy-Item "$verDir/fabric.mod.json" "src/main/resources/fabric.mod.json" -Force
            
            Copy-Item "$verDir/moltenveins.mixins.json" "src/main/resources/moltenveins.mixins.json" -Force
            Copy-Item "$verDir/moltenveins.client.mixins.json" "src/client/resources/moltenveins.client.mixins.json" -Force
            
            if ($version -eq "26.2" -or $version -eq "26.3" -or $version -eq "26.4") {
                Copy-Item "$verDir/MouseHandlerMixin.java" "src/client/java/com/moltenveins/mixin/client/MouseHandlerMixin.java" -Force
            }
            
            Copy-Item "$verDir/MoltenVeinsClient.java" "src/client/java/com/moltenveins/MoltenVeinsClient.java" -Force
            Copy-Item "$verDir/VeinMineKeyPayload.java" "src/main/java/com/moltenveins/VeinMineKeyPayload.java" -Force
            Copy-Item "$verDir/MoltenVeinsConfigScreen.java" "src/client/java/com/moltenveins/MoltenVeinsConfigScreen.java" -Force
            Copy-Item "$verDir/MoltenVeins.java" "src/main/java/com/moltenveins/MoltenVeins.java" -Force
            Copy-Item "$verDir/en_us.json" "src/main/resources/assets/moltenveins/lang/en_us.json" -Force

            Copy-Item "$verDir/OreSmeltingRegistry.java" "src/main/java/com/moltenveins/OreSmeltingRegistry.java" -Force
            Copy-Item "$verDir/AutoSmelter.java" "src/main/java/com/moltenveins/AutoSmelter.java" -Force

            if (Test-Path "$verDir/ModMineCompat.java") {
                Copy-Item "$verDir/ModMineCompat.java" "src/main/java/com/moltenveins/ModMineCompat.java" -Force
            }

            if (Test-Path "$verDir/BlockMixin.java") {
                Copy-Item "$verDir/BlockMixin.java" "src/main/java/com/moltenveins/mixin/BlockMixin.java" -Force
                Write-Host "  applied $verDir/BlockMixin.java"
            }
        }
        default {
            Write-Host "Unknown version: $version"
            Write-Host "Supported versions: 1.21.8, 1.21.9, 1.21.10, 1.21.11, 26.1, 26.1.1, 26.1.2, 26.2, 26.3, 26.4"
            exit 1
        }
    }
    
    Set-Content "gradle.properties" $props

    if (-not $is26) {
        $fabricMod = Get-Content "src/main/resources/fabric.mod.json" -Raw
        if ($fabricMod -notmatch '"minecraft":\s*"[^"]*"') { throw "fabric.mod.json has no minecraft dependency to pin" }
        $fabricMod = $fabricMod -replace '"minecraft":\s*"[^"]*"', ('"minecraft": "' + $version + '"')
        Set-Content "src/main/resources/fabric.mod.json" $fabricMod -NoNewline
    }

    Write-Host "Running Gradle build..."
    ./gradlew build --no-daemon
    
    if ($LASTEXITCODE -eq 0) {
        $modVersion = (Get-Content "gradle.properties" | Select-String "^mod_version=(.*)").Matches.Groups[1].Value
        if (-not $modVersion) { throw "gradle.properties has no mod_version= line" }
        $sourceJar = "build/libs/moltenveins-$modVersion.jar"
        
        if ($version -eq "26.1") {
            $targetJar = "build/libs/moltenveins-$modVersion-mc26.1-26.1.1-26.1.2.jar"
        } else {
            $targetJar = "build/libs/moltenveins-$modVersion-mc$version.jar"
        }
        
        if (Test-Path $sourceJar) {
            Copy-Item $sourceJar $targetJar -Force
            Write-Host ""
            Write-Host "BUILD SUCCESSFUL"
            Write-Host "Output: $targetJar"
        }
    } else {
        Write-Host "BUILD FAILED"
    }
}
finally {
    Restore-Defaults
}
