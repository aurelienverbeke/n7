if compgen -G  "livrables/*.jar" > /dev/null; then
	dernierFichier=$(ls livrables/*.jar | tail -1)
	dernierNumero=${dernierFichier:17:1}
	numero=$(($dernierNumero + 1))
else
	numero=1
fi

/usr/lib/jvm/java-17-openjdk-amd64/bin/jar cvf livrables/sources$numero.jar src/
