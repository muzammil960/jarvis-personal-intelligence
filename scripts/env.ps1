# J.A.R.V.I.S. development environment — run: . .\scripts\env.ps1
$env:JAVA_HOME = "D:\DevTools\jdk\jdk-17.0.21.1+2"
$env:ANDROID_HOME = "D:\DevTools\android-sdk"
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
$env:GRADLE_USER_HOME = "D:\DevTools\gradle-home"
$env:PATH = "$env:JAVA_HOME\bin;$env:ANDROID_HOME\cmdline-tools\latest\bin;$env:ANDROID_HOME\platform-tools;$env:ANDROID_HOME\build-tools\35.0.0;$env:PATH"
Write-Host "JAVA_HOME=$env:JAVA_HOME"
Write-Host "ANDROID_HOME=$env:ANDROID_HOME"
java -version
adb version
