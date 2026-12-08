#!/bin/bash

# Tester si le home tomcat existe
if [ -z "${TOMCAT_HOME+x}" ]; then
    echo "Home tomcat non défini. Abandon."
    exit 1
fi

# Emplacement du script
# On peut donc le lancer de n'importe où
script_dir=$( cd -- "$( dirname -- "$0" )" &> /dev/null && pwd )

# Compilation back et déplacement des servlets
cd $script_dir/backend
export $(grep -v '^#' $script_dir/.env | xargs)
chmod u+x mvnw
./mvnw package
cp target/serveur.war $TOMCAT_HOME/webapps/monopoly.war