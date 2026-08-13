@echo off
set JAVA_HOME=C:\Program Files\Java\jdk-19
call gradlew.bat bootRun --args="--spring.profiles.active=local"
