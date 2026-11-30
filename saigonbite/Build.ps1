param([switch]$TestsOnly)
$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
 $taskJava = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin/java.exe' } elseif (Test-Path 'C:/Program Files/Java/jdk-22/bin/java.exe') {'C:/Program Files/Java/jdk-22/bin/java.exe'} else {'java'}
 $taskMaven = '.tools/apache-maven-3.9.9'
 if (!(Test-Path "$taskMaven/boot/plexus-classworlds-2.8.0.jar")) {
  New-Item -ItemType Directory -Path '.tools' -Force | Out-Null
  Invoke-WebRequest 'https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.9/apache-maven-3.9.9-bin.zip' -OutFile '.tools/maven.zip'
  Expand-Archive -LiteralPath '.tools/maven.zip' -DestinationPath '.tools' -Force
 }
 $taskGoal = if ($TestsOnly) {'test'} else {'package'}
 & $taskJava "-Dmaven.home=$taskMaven" "-Dclassworlds.conf=$taskMaven/bin/m2.conf" '-Dmaven.multiModuleProjectDirectory=.' -cp "$taskMaven/boot/*" org.codehaus.plexus.classworlds.launcher.Launcher $taskGoal
 if ($LASTEXITCODE -ne 0) { throw "Build failed with exit code $LASTEXITCODE" }
} finally { Pop-Location }
