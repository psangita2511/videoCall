@rem Gradle startup script for Windows
@if "%DEBUG%"=="" @echo off
set JAVA_OPTS=-Xmx64m -Xms64m
"%JAVA_HOME%\bin\java.exe" %JAVA_OPTS% -classpath "%APP_HOME%\gradle\wrapper\gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain %*
