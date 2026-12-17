$ErrorActionPreference="Stop"
$j=Join-Path $env:JAVA_HOME "bin"
$d="./src/main/java/local/eyepause"
$files=Get-ChildItem ./tests/*.java | Select-Object -ExpandProperty FullName
& "$j\javac.exe" -d build/tests "$d/Gate.java" "$d/TapZone.java" "$d/Modes.java" "$d/Gaze.java" "$d/Adaptive.java" "$d/Shorts.java" "$d/Rules.java" $files
if($LASTEXITCODE -ne 0){throw 'Test build failed'}
foreach($t in @("RulesTest","ShortsTest","AdaptiveTest","GazeTest","ModesTest","GateTest","ZoneTest")){& "$j\java.exe" -ea -cp build/tests "local.eyepause.$t";if($LASTEXITCODE -ne 0){throw 'Test failed'}}
