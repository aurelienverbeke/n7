#!/bin/bash

# On utilise Java 21
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64/
export PATH=$JAVA_HOME/bin:$PATH

# Emplacement du script
# On peut donc le lancer de n'importe où
script_dir=$( cd -- "$( dirname -- "$0" )" &> /dev/null && pwd )

# Récupération des types TypeScript à partir du backend Java
cd $script_dir/backend
chmod u+x mvnw
./mvnw process-classes
cp target/typescript-generator/serveur.d.ts $script_dir/frontend/src/lib/backend.d.ts

# Compilation front et intégration dans back
cd $script_dir/frontend
npm install
npm run build
cp -r build $script_dir/backend/src/main/resources
rm -rf $script_dir/backend/src/main/resources/static
mv $script_dir/backend/src/main/resources/build $script_dir/backend/src/main/resources/static