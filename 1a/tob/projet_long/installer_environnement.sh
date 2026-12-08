#wget https://download2.gluonhq.com/openjfx/21.0.6/openjfx-21.0.6_linux-x64_bin-sdk.zip
#unzip openjfx-21.0.6_linux-x64_bin-sdk.zip
#rm -f openjfx-21.0.6_linux-x64_bin-sdk.zip
#rm -rf javafx-sdk-21.0.6/legal/ javafx-sdk-21.0.6/src.zip
#mv javafx-sdk-21.0.6/lib/* javafx-sdk-21.0.6/
#rmdir javafx-sdk-21.0.6/lib/



# Usage : source installer_environnement.sh

export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64/

origine="$( cd -- "$(dirname "$0")" >/dev/null 2>&1 ; pwd -P )/"

# installer maven si nécessaire
if ! command -v mvn 2>&1 >/dev/null
then
	echo "Installation de Maven..."
	cd ~
	mkdir outils
	cd outils
	wget https://dlcdn.apache.org/maven/maven-3/3.9.9/binaries/apache-maven-3.9.9-bin.tar.gz
	tar -xzvf apache-maven-3.9.9-bin.tar.gz
	rm -f apache-maven-3.9.9-bin.tar.gz
	echo "export PATH=\$HOME/outils/apache-maven-3.9.9/bin:\$PATH" >> ~/.bashrc
	source ~/.bashrc
else
	echo "Maven deja installe."
fi

cd $origine
echo "Installation des dependances..."
mvn clean install
