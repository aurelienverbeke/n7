#if [ "$#" -eq 0 ]; then
#	fichiers=$(find src -name *.java)
#else
#	fichiers="$@"
#fi
#/usr/lib/jvm/java-17-openjdk-amd64/bin/javac $ENV_JAVA $fichiers -Xlint:unchecked

export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64/
mvn compile
