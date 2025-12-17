@echo off
echo 启动西门子 S7 温箱控制器...
echo.

set "APP_PATH=%~dp0"
set "LIB_PATH=%APP_PATH%lib"
set "SRC_LIB_PATH=%APP_PATH%src\lib"

echo 应用路径: %APP_PATH%
echo 库路径: %LIB_PATH%
echo.

REM 如果lib文件夹不存在，从src/lib复制DLL
if not exist "%LIB_PATH%" (
    echo 创建 lib 文件夹...
    mkdir "%LIB_PATH%"
)

if not exist "%LIB_PATH%\snap7.dll" (
    if exist "%SRC_LIB_PATH%\snap7.dll" (
        echo 从 src\lib 复制 snap7.dll 到 lib 文件夹...
        copy "%SRC_LIB_PATH%\snap7.dll" "%LIB_PATH%\snap7.dll"
    ) else (
        echo 错误: 找不到 Snap7 库文件!
        echo 请确保以下位置之一存在 snap7.dll:
        echo   1. %LIB_PATH%\snap7.dll
        echo   2. %SRC_LIB_PATH%\snap7.dll
        pause
        exit /b 1
    )
)

if not exist "%APP_PATH%target\S7-1.0-SNAPSHOT-jar-with-dependencies.jar" (
    echo 错误: 找不到主程序 JAR 文件!
    echo 请先通过 Maven 构建项目
    pause
    exit /b 1
)

set PATH=%PATH%;%LIB_PATH%
java -Djava.library.path=%LIB_PATH% -jar "%APP_PATH%target\S7-1.0-SNAPSHOT-jar-with-dependencies.jar"

if errorlevel 1 (
    echo.
    echo 程序启动失败，错误码: %errorlevel%
    echo 请检查:
    echo 1. 是否安装了 JDK 8 或 JRE 8
    echo 2. lib\snap7.dll 是否与系统匹配 (64位)
    echo 3. 是否缺少 Visual C++ 2010 运行库
    echo    下载地址: https://aka.ms/vs/16/release/vc_redist.x64.exe
    pause
)