@echo off
REM ============================================================================
REM Home Appliances Application Launcher (Batch)
REM Запуск програми "Розумний дім - Облік електроприладів"
REM ============================================================================

setlocal enabledelayedexpansion

echo.
echo 🏠 Запуск програми "Розумний дім - Облік електроприладів"
echo.

REM Перевірка наявності скомпільованого коду
if not exist "target\classes" (
    echo.
    echo ⚠️  Програма не скомпільована. Компілюю...
    echo.
    call "C:\Users\Roman\.maven\maven-3.9.15\bin\mvn.cmd" clean compile -q
    if !ERRORLEVEL! neq 0 (
        echo.
        echo ❌ ПОМИЛКА: Не вдалось скомпілювати код!
        echo.
        echo Спробуйте вручну:
        echo   mvn clean compile
        echo.
        exit /b 1
    )
    echo ✅ Компіляція успішна!
    echo.
)

REM Налаштування шляхів
set JAVA=C:\Users\Roman\.jdk\jdk-25.0.2\bin\java.exe
set JAVAFX_PATH=C:\Users\Roman\.m2\repository\org\openjfx
set LOG4J_PATH=C:\Users\Roman\.m2\repository\org\apache\logging\log4j
set M2_REPO=C:\Users\Roman\.m2\repository

REM Перевірка Java
if not exist "%JAVA%" (
    echo ❌ ПОМИЛКА: JDK 25.0.2 не знайдено!
    echo    Очікуваний шлях: %JAVA%
    exit /b 1
)

REM Побудова Classpath
set CLASSPATH=target\classes
set CLASSPATH=!CLASSPATH!;%JAVAFX_PATH%\javafx-base\21.0.2\javafx-base-21.0.2-win.jar
set CLASSPATH=!CLASSPATH!;%JAVAFX_PATH%\javafx-controls\21.0.2\javafx-controls-21.0.2-win.jar
set CLASSPATH=!CLASSPATH!;%JAVAFX_PATH%\javafx-graphics\21.0.2\javafx-graphics-21.0.2-win.jar
set CLASSPATH=!CLASSPATH!;%JAVAFX_PATH%\javafx-fxml\21.0.2\javafx-fxml-21.0.2-win.jar
set CLASSPATH=!CLASSPATH!;%LOG4J_PATH%\log4j-core\2.23.1\log4j-core-2.23.1.jar
set CLASSPATH=!CLASSPATH!;%LOG4J_PATH%\log4j-api\2.23.1\log4j-api-2.23.1.jar
set CLASSPATH=!CLASSPATH!;%M2_REPO%\org\xerial\sqlite-jdbc\3.45.3.0\sqlite-jdbc-3.45.3.0.jar
set CLASSPATH=!CLASSPATH!;%M2_REPO%\org\slf4j\slf4j-api\1.7.36\slf4j-api-1.7.36.jar
set CLASSPATH=!CLASSPATH!;%M2_REPO%\javax\mail\mail\1.6.2\mail-1.6.2.jar

REM Module Path для JavaFX (необхідний для JPMS)
set JAVAFX_MODS=%JAVAFX_PATH%\javafx-base\21.0.2\javafx-base-21.0.2-win.jar
set JAVAFX_MODS=!JAVAFX_MODS!;%JAVAFX_PATH%\javafx-controls\21.0.2\javafx-controls-21.0.2-win.jar
set JAVAFX_MODS=!JAVAFX_MODS!;%JAVAFX_PATH%\javafx-graphics\21.0.2\javafx-graphics-21.0.2-win.jar
set JAVAFX_MODS=!JAVAFX_MODS!;%JAVAFX_PATH%\javafx-fxml\21.0.2\javafx-fxml-21.0.2-win.jar

echo ✅ Всі залежності знайдені
echo 💾 База даних: home_appliances.db
echo.
echo Запуск програми...
echo.

REM Запуск Java програми
"%JAVA%" --module-path "%JAVAFX_MODS%" --add-modules javafx.controls,javafx.fxml,javafx.graphics -cp "%CLASSPATH%" ua.lpnu.homeappliances.App

REM Обробка результату
if %ERRORLEVEL% equ 0 (
    echo.
    echo ✅ Програма завершилась успішно
) else (
    echo.
    echo ❌ Програма завершилась з помилкою ^(код: %ERRORLEVEL%^)
)

endlocal
