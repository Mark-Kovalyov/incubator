$env:SCALA_HOME = "c:\scala\3.9.0"
$env:JAVA_HOME = "c:\jdk\21"
$env:PATH = "$env:SCALA_HOME\bin;$env:JAVA_HOME\bin;$env:PATH"

sbt run