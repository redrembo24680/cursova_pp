# ============================================================================
# Home Appliances Application Launcher (PowerShell)
# Запуск програми "Розумний дім - Облік електроприладів"
# ============================================================================

Write-Host "🏠 Запуск програми 'Розумний дім - Облік електроприладів'" -ForegroundColor Green
Write-Host ""

# Поточна директорія (повинна бути home_appliances)
$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $scriptDir

# Перевірка наявності скомпільованого коду
if (-not (Test-Path "target\classes")) {
    Write-Host "⚠️  Програма не скомпільована. Компілюю..." -ForegroundColor Yellow
    $MAVEN = "C:\Users\Roman\.maven\maven-3.9.15\bin\mvn.cmd"
    & $MAVEN clean compile -q
    if ($LASTEXITCODE -ne 0) {
        Write-Host "❌ ПОМИЛКА: Не вдалось скомпілювати код!" -ForegroundColor Red
        Write-Host ""
        Write-Host "Спробуйте вручну:" -ForegroundColor Yellow
        Write-Host "  mvn clean compile" -ForegroundColor Cyan
        Write-Host ""
        exit 1
    }
    Write-Host "✅ Компіляція успішна!" -ForegroundColor Green
    Write-Host ""
}

# Налаштування шляхів
$JAVA = "C:\Users\Roman\.jdk\jdk-25.0.2\bin\java.exe"
$JAVAFX_PATH = "C:\Users\Roman\.m2\repository\org\openjfx"
$LOG4J_PATH = "C:\Users\Roman\.m2\repository\org\apache\logging\log4j"
$M2_REPO = "C:\Users\Roman\.m2\repository"

# Перевірка Java
if (-not (Test-Path $JAVA)) {
    Write-Host "❌ ПОМИЛКА: JDK 25.0.2 не знайдено!" -ForegroundColor Red
    Write-Host "   Очікуваний шлях: $JAVA" -ForegroundColor Yellow
    exit 1
}

# Список JAR залежностей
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
    "$M2_REPO\javax\mail\mail\1.6.2\mail-1.6.2.jar"
)

# Classpath для виконання
$classpath = $jars -join ";"

# Module Path для JavaFX (необхідний для JPMS)
$modulePath = @(
    "$JAVAFX_PATH\javafx-base\21.0.2\javafx-base-21.0.2-win.jar",
    "$JAVAFX_PATH\javafx-controls\21.0.2\javafx-controls-21.0.2-win.jar",
    "$JAVAFX_PATH\javafx-graphics\21.0.2\javafx-graphics-21.0.2-win.jar",
    "$JAVAFX_PATH\javafx-fxml\21.0.2\javafx-fxml-21.0.2-win.jar"
) -join ";"

Write-Host "✅ Всі залежності знайдені" -ForegroundColor Green
Write-Host "📍 Директорія: $scriptDir" -ForegroundColor Cyan
Write-Host "💾 База даних: home_appliances.db" -ForegroundColor Cyan
Write-Host ""
Write-Host "Запуск програми..." -ForegroundColor Green
Write-Host ""

# Запуск Java програми
& $JAVA `
    --module-path $modulePath `
    --add-modules javafx.controls,javafx.fxml,javafx.graphics `
    -cp $classpath `
    ua.lpnu.homeappliances.App

# Обробка результату
if ($LASTEXITCODE -eq 0) {
    Write-Host ""
    Write-Host "✅ Програма завершилась успішно" -ForegroundColor Green
} else {
    Write-Host ""
    Write-Host "❌ Програма завершилась з помилкою (код: $LASTEXITCODE)" -ForegroundColor Red
}
