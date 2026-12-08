#!/bin/bash

# On utilise Java 21
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64/
export PATH=$JAVA_HOME/bin:$PATH

# Emplacement du script
# On peut donc le lancer de n'importe où
script_dir=$( cd -- "$( dirname -- "$0" )" &> /dev/null && pwd )

# Lancement de la base de données
cd $script_dir/hsqldb
java -cp hsqldb.jar org.hsqldb.util.DatabaseManagerSwing