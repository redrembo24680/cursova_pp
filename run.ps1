# ============================================================================
# Home Appliances Application Launcher (PowerShell)
# ============================================================================

Write-Host "Home Appliances launcher" -ForegroundColor Green
Write-Host ""

# Ensure script runs from the launcher folder
Set-Location $PSScriptRoot

# Maven detection and compile step
Write-Host "⚠️ Compiling application..." -ForegroundColor Yellow

$MAVEN = $null
if ($env:MAVEN_HOME) {
    $candidate = Join-Path $env:MAVEN_HOME "bin\mvn.cmd"
    if (Test-Path $candidate) { $MAVEN = $candidate }
}

if (-not $MAVEN) {
    $candidate = "C:\Users\Roman\.maven\maven-3.9.15\bin\mvn.cmd"
    if (Test-Path $candidate) { $MAVEN = $candidate }
}

if (-not $MAVEN) {
    try {
        $cmd = Get-Command mvn.cmd -ErrorAction Stop
        $MAVEN = $cmd.Source
    } catch {
    }
}

if (-not $MAVEN) {
    try {
        $cmd = Get-Command mvn -ErrorAction Stop
        $MAVEN = $cmd.Source
    } catch {
    }
}

if (-not $MAVEN) {
    Write-Host "❌ ERROR: Maven not found." -ForegroundColor Red
    Write-Host "   Install Maven or set MAVEN_HOME." -ForegroundColor Yellow
    Write-Host "   Expected path: C:\Users\Roman\.maven\maven-3.9.15\bin\mvn.cmd" -ForegroundColor Cyan
    exit 1
}

Write-Host "🔧 Using Maven: $MAVEN" -ForegroundColor Cyan
& "$MAVEN" clean compile -q
if ($LASTEXITCODE -ne 0) {
    Write-Host "❌ ERROR: Maven compile failed." -ForegroundColor Red
    Write-Host ""
    Write-Host "Run manually:" -ForegroundColor Yellow
    Write-Host "  & \"$MAVEN\" clean compile" -ForegroundColor Cyan
    exit 1
}
Write-Host "✅ Compilation succeeded." -ForegroundColor Green
Write-Host ""

# Paths
$JAVA = "C:\Users\Roman\.jdk\jdk-25.0.2\bin\java.exe"
$JAVAFX_PATH = "C:\Users\Roman\.m2\repository\org\openjfx"
$LOG4J_PATH = "C:\Users\Roman\.m2\repository\org\apache\logging\log4j"
$M2_REPO = "C:\Users\Roman\.m2\repository"

# SMTP settings for email alerts
$SMTP_HOST = if ($env:MAIL_SMTP_HOST) { $env:MAIL_SMTP_HOST } else { "smtp.gmail.com" }
$SMTP_PORT = if ($env:MAIL_SMTP_PORT) { $env:MAIL_SMTP_PORT } else { "587" }
$SMTP_USER = if ($env:MAIL_SMTP_USER) { $env:MAIL_SMTP_USER } else { "cisinskijroman@gmail.com" }
$SMTP_PASSWORD = if ($env:MAIL_SMTP_PASSWORD) { $env:MAIL_SMTP_PASSWORD } else { "auvsdntbpnjivolq" }
$MAIL_TO = if ($env:MAIL_TO) { $env:MAIL_TO } else { "cisinskijroman@gmail.com" }

# Java runtime check
if (-not (Test-Path $JAVA)) {
    Write-Host "❌ ERROR: JDK not found at $JAVA" -ForegroundColor Red
    exit 1
}

$jars = @(
    "target\classes",
    "$JAVAFX_PATH\javafx-base\21.0.2\javafx-base-21.0.2-win.jar",
    "$JAVAFX_PATH\javafx-controls\21.0.2\javafx-controls-21.0.2-win.jar",
    "$JAVAFX_PATH\javafx-graphics\21.0.2\javafx-graphics-21.0.2-win.jar",
    "$JAVAFX_PATH\javafx-fxml\21.0.2\javafx-fxml-21.0.2-win.jar",
    "$LOG4J_PATH\log4j-core\2.23.1\log4j-core-2.23.1.jar",
    "$LOG4J_PATH\log4j-api\2.23.1\log4j-api-2.23.1.jar",
    "$M2_REPO\org\xerial\sqlite-jdbc\3.45.3.0\sqlite-jdbc-3.45.3.0.jar",
    "$M2_REPO\org\slf4j\slf4j-api\1.7.36\slf4j-api-1.7.36.jar",
    "$M2_REPO\com\sun\mail\javax.mail\1.6.2\javax.mail-1.6.2.jar",
    "$M2_REPO\com\sun\activation\javax.activation\1.2.0\javax.activation-1.2.0.jar",
    "$M2_REPO\org\apache\logging\log4j\log4j-slf4j-impl\2.23.1\log4j-slf4j-impl-2.23.1.jar"
)

$classpath = $jars -join ";"

$modulePath = @(
    "$JAVAFX_PATH\javafx-base\21.0.2\javafx-base-21.0.2-win.jar",
    "$JAVAFX_PATH\javafx-controls\21.0.2\javafx-controls-21.0.2-win.jar",
    "$JAVAFX_PATH\javafx-graphics\21.0.2\javafx-graphics-21.0.2-win.jar",
    "$JAVAFX_PATH\javafx-fxml\21.0.2\javafx-fxml-21.0.2-win.jar"
) -join ";"

$javaProps = @()
$javaProps += "-Dlog4j2.debug=true"
if ($SMTP_USER -and $SMTP_PASSWORD -and $MAIL_TO) {
    Write-Host "✉️ Email alerts enabled." -ForegroundColor Green
    Write-Host "   SMTP host: $SMTP_HOST" -ForegroundColor Cyan
    Write-Host "   Mail to: $MAIL_TO" -ForegroundColor Cyan
    $javaProps += "-Dmail.smtp.host=$SMTP_HOST"
    $javaProps += "-Dmail.smtp.port=$SMTP_PORT"
    $javaProps += "-Dmail.smtp.user=$SMTP_USER"
    $javaProps += "-Dmail.smtp.password=$SMTP_PASSWORD"
    $javaProps += "-Dmail.to=$MAIL_TO"
    $javaProps += "-Dmail.smtp.auth=true"
    $javaProps += "-Dmail.smtp.starttls.enable=true"
    $javaProps += "-Dmail.debug=true"
    $javaProps += "-Dmail.smtp.debug=true"
} else {
    Write-Host "⚠️ Email alerts disabled. Set MAIL_SMTP_USER, MAIL_SMTP_PASSWORD and MAIL_TO." -ForegroundColor Yellow
}

Write-Host "✅ Dependencies configured." -ForegroundColor Green
Write-Host "📍 Directory: $PSScriptRoot" -ForegroundColor Cyan
Write-Host "💾 Database: home_appliances.db" -ForegroundColor Cyan
Write-Host ""
Write-Host "Starting application..." -ForegroundColor Green
Write-Host ""

& "$JAVA" --module-path "$modulePath" --add-modules javafx.controls,javafx.fxml,javafx.graphics -cp "$classpath" @javaProps ua.lpnu.homeappliances.App

if ($LASTEXITCODE -eq 0) {
    Write-Host "`n✅ Application finished successfully." -ForegroundColor Green
} else {
    Write-Host "`n❌ Application finished with error code: $LASTEXITCODE" -ForegroundColor Red
}
