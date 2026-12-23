@echo off
@REM FINAUSENTRY Maven Wrapper Script
setlocal

set "WRAPPER_MAVEN=C:\Users\MyLappy\.m2\wrapper\dists\apache-maven-3.9.16-bin\5grr65jo27hi51sujmtcldfovl\apache-maven-3.9.16\bin\mvn.cmd"

if exist "%WRAPPER_MAVEN%" (
    call "%WRAPPER_MAVEN%" %*
) else (
    call mvn %*
)

