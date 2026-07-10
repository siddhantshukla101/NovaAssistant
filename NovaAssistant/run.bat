@echo off
title Nova AI Assistant - Build & Run
color 0B

echo.
echo  ███╗   ██╗ ██████╗ ██╗   ██╗ █████╗
echo  ████╗  ██║██╔═══██╗██║   ██║██╔══██╗
echo  ██╔██╗ ██║██║   ██║██║   ██║███████║
echo  ██║╚██╗██║██║   ██║╚██╗ ██╔╝██╔══██║
echo  ██║ ╚████║╚██████╔╝ ╚████╔╝ ██║  ██║
echo  ╚═╝  ╚═══╝ ╚═════╝   ╚═══╝  ╚═╝  ╚═╝
echo.
echo  AI Voice Assistant for Windows
echo  ================================
echo.

:: Check Java
java -version >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Java not found! Please install Java 17 or higher.
    echo Download from: https://adoptium.net/
    pause
    exit /b 1
)

echo [OK] Java found
java -version 2>&1 | findstr "version"

:: Check if JAR exists
if exist "target\NovaAssistant.jar" (
    echo [OK] JAR found, starting Nova...
    echo.
    java -jar target\NovaAssistant.jar
) else (
    echo [INFO] JAR not found, attempting to build...
    echo.

    :: Check Maven
    mvn -version >nul 2>&1
    if errorlevel 1 (
        echo [WARN] Maven not found. Trying manual compile...
        goto :manual_compile
    )

    echo [INFO] Building with Maven...
    mvn clean package -q
    if errorlevel 1 (
        echo [ERROR] Maven build failed!
        pause
        exit /b 1
    )

    echo [OK] Build successful!
    echo.
    java -jar target\NovaAssistant.jar
)

goto :end

:manual_compile
echo [INFO] Compiling manually...

:: Create bin directory
if not exist "bin" mkdir bin

:: Compile all Java files
dir /s /b src\main\java\*.java > sources.txt
javac -d bin -encoding UTF-8 @sources.txt
del sources.txt

if errorlevel 1 (
    echo [ERROR] Compilation failed!
    pause
    exit /b 1
)

:: Create manifest
echo Main-Class: com.nova.Main > manifest.txt
echo. >> manifest.txt

:: Create JAR
if not exist "target" mkdir target
jar cfm target\NovaAssistant.jar manifest.txt -C bin .
del manifest.txt

echo [OK] Manual build successful!
echo.
java -jar target\NovaAssistant.jar

:end
pause
