#!/bin/bash

# Pour que le Ctrl+C arrête proprement les services
cleanup() {
    echo -e "\n[INFO] Arrêt des services en cours..."
    # On tue tous les processus enfants de ce script (DB + Backend)
    kill $(jobs -p) 2>/dev/null
    exit
}
trap cleanup SIGINT

# On utilise Java 21
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64/
export PATH=$JAVA_HOME/bin:$PATH

# Emplacement du script
# On peut donc le lancer de n'importe où
script_dir=$( cd -- "$( dirname -- "$0" )" &> /dev/null && pwd )

# Lancement de la base de données
cd $script_dir/hsqldb
java -cp hsqldb.jar org.hsqldb.server.Server --database.0 file:mydb --dbname.0 xdb &

sleep 2

# Compilation serveur
cd $script_dir/backend
set -a
source $script_dir/.env
set +a
chmod u+x mvnw
./mvnw spring-boot:run

cleanup