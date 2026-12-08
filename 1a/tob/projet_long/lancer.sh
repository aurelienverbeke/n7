#/usr/lib/jvm/java-17-openjdk-amd64/bin/java $ENV_JAVA $1

# Usage : ./lancer.sh [classe a lancer] [argument1 argument2...]
# Exemple : ./lancer.sh catalogue.catalogueWindow

export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64/
mvn exec:java -Dexec.mainClass="fr.can7.outil.$1" -Dexec.args="${@:2}"
