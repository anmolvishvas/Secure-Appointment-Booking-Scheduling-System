# Runs Maven Wrapper. Fixes common JAVA_HOME mistakes (e.g. pointing at ...\bin).
# Do not pass raw "-e" from PowerShell (it clashes with -ErrorAction). Use -ShowErrors instead.
[CmdletBinding()]
param(
    [switch] $ShowErrors,
    [Parameter(ValueFromRemainingArguments = $true)]
    [string[]]$MavenArgs
)

function Test-ValidJavaHome([string]$JavaHome) {
    if ([string]::IsNullOrWhiteSpace($JavaHome)) {
        return $false
    }
    $javaExe = Join-Path $JavaHome "bin\java.exe"
    return (Test-Path -LiteralPath $javaExe)
}

function Set-JavaHomeFromJavaOnPath {
    $javaCmd = Get-Command java -ErrorAction SilentlyContinue
    if (-not ($javaCmd -and $javaCmd.Source)) {
        return $false
    }
    $bin = Split-Path -Parent $javaCmd.Source
    $jdkRoot = Split-Path -Parent $bin
    if (Test-ValidJavaHome $jdkRoot) {
        $env:JAVA_HOME = $jdkRoot
        Write-Host "Using JAVA_HOME: $($env:JAVA_HOME)"
        return $true
    }
    return $false
}

# Normalize JAVA_HOME if user pointed it at ...\jdk\bin (wrong — should be JDK root)
if ($env:JAVA_HOME -and -not (Test-ValidJavaHome $env:JAVA_HOME)) {
    if ($env:JAVA_HOME -match '[\\/]bin\\?$') {
        $parent = Split-Path -Parent $env:JAVA_HOME.TrimEnd('\', '/')
        if (Test-ValidJavaHome $parent) {
            Write-Host "JAVA_HOME pointed at 'bin'; adjusting to JDK root: $parent"
            $env:JAVA_HOME = $parent
        }
    }
}

if (-not (Test-ValidJavaHome $env:JAVA_HOME)) {
    if ($env:JAVA_HOME) {
        Write-Host "JAVA_HOME is invalid or missing bin\java.exe; trying java from PATH..."
    }
    if (-not (Set-JavaHomeFromJavaOnPath)) {
        Write-Error "Could not find a valid JDK. Set JAVA_HOME to the JDK root (folder that contains bin\java.exe), or add java.exe to PATH."
        exit 1
    }
}

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$mvnArgs = @()
if ($ShowErrors) {
    $mvnArgs += '-e'
}
if ($MavenArgs) {
    $mvnArgs += $MavenArgs
}
& (Join-Path $scriptDir "mvnw.cmd") @mvnArgs
exit $LASTEXITCODE
