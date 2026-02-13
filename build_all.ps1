$versions = @{
    "1.21.4" = @{
        "minecraft_version" = "1.21.4"
        "yarn_mappings"     = "1.21.4+build.4"
        "loader_version"    = "0.16.9"
        "fabric_version"    = "0.115.0+1.21.4"
        "java_version"      = "21"
    }
    "1.21.1" = @{
        "minecraft_version" = "1.21.1"
        "yarn_mappings"     = "1.21.1+build.2"
        "loader_version"    = "0.16.5"
        "fabric_version"    = "0.106.0+1.21.1"
        "java_version"      = "21"
    }
    "1.21"   = @{
        "minecraft_version" = "1.21"
        "yarn_mappings"     = "1.21+build.2"
        "loader_version"    = "0.15.11"
        "fabric_version"    = "0.100.0+1.21"
        "java_version"      = "21"
    }
    "1.20.6" = @{
        "minecraft_version" = "1.20.6"
        "yarn_mappings"     = "1.20.6+build.1"
        "loader_version"    = "0.15.11"
        "fabric_version"    = "0.97.8+1.20.6"
        "java_version"      = "21"
    }
    "1.20.4" = @{
        "minecraft_version" = "1.20.4"
        "yarn_mappings"     = "1.20.4+build.3"
        "loader_version"    = "0.15.11"
        "fabric_version"    = "0.97.0+1.20.4"
        "java_version"      = "17"
    }
    "1.20.1" = @{
        "minecraft_version" = "1.20.1"
        "yarn_mappings"     = "1.20.1+build.10"
        "loader_version"    = "0.15.11"
        "fabric_version"    = "0.92.0+1.20.1"
        "java_version"      = "17"
    }
}

$gradlePropertiesPath = "gradle.properties"
$fabricModJsonPath = "src/main/resources/fabric.mod.json"
$buildsDir = "builds"

# Ensure builds directory exists
if (-not (Test-Path $buildsDir)) {
    New-Item -ItemType Directory -Force -Path $buildsDir
}

# Order versions? No, hash table is unordered. But we want to iterate all.
foreach ($versionKey in $versions.Keys) {
    Write-Host "Building for version: $versionKey"
    $props = $versions[$versionKey]

    # Update gradle.properties
    (Get-Content $gradlePropertiesPath) | ForEach-Object {
        if ($_ -match "^minecraft_version=") { "minecraft_version=$($props.minecraft_version)" }
        elseif ($_ -match "^yarn_mappings=") { "yarn_mappings=$($props.yarn_mappings)" }
        elseif ($_ -match "^loader_version=") { "loader_version=$($props.loader_version)" }
        elseif ($_ -match "^fabric_version=") { "fabric_version=$($props.fabric_version)" }
        elseif ($_ -match "^java_version=") { "java_version=$($props.java_version)" }
        else { $_ }
    } | Set-Content $gradlePropertiesPath

    # Update fabric.mod.json dependency
    $jsonContent = Get-Content $fabricModJsonPath
    $jsonContent = $jsonContent -replace '"minecraft": ".*"', """minecraft"": ""~$($props.minecraft_version)"""
    $jsonContent = $jsonContent -replace '"java": ".*"', """java"": "">=$($props.java_version)"""
    $jsonContent | Set-Content $fabricModJsonPath

    # Run build
    # Redirecting to allow capturing output if run manually, but ensuring execution
    Write-Host "Running Gradle clean build..."
    
    # We use cmd /c to ensure gradlew.bat runs properly and waits
    $process = Start-Process -FilePath "cmd.exe" -ArgumentList "/c gradlew.bat clean build" -Wait -NoNewWindow -PassThru
    
    if ($process.ExitCode -eq 0) {
        Write-Host "Build successful for $versionKey"
        # Find the jar
        $jarFile = Get-ChildItem "build/libs" -Filter "armor-hud-*.jar" | Where-Object { $_.Name -notmatch "-sources.jar" -and $_.Name -notmatch "-dev.jar" } | Select-Object -First 1
        
        if ($jarFile) {
            $destPath = Join-Path $buildsDir "armor-hud-$versionKey.jar"
            Copy-Item $jarFile.FullName -Destination $destPath -Force
            Write-Host "Copied to $destPath"
        }
        else {
            Write-Host "Output jar not found after successful build!"
        }
    }
    else {
        Write-Host "Build failed for $versionKey with exit code $($process.ExitCode)"
    }
}

Write-Host "All builds completed."
