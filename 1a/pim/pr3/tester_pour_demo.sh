#!/bin/bash

NB_TESTS=20
TAILLE_MAX=10000





function pause {
	echo "Appuyez sur Entree pour continuer..."
	read inutile
}





function comparer {
	#valgrind ./build/compresser -s essai.bf
	#valgrind ./build/decompresser -s essai.bf.hff
	./build/compresser -s essai.bf
	./build/decompresser -s essai.bf.hff

	comparaison=$(cmp -b essai.bf essai.bf.hff.d | wc -l)
	infos_fichier_comp=($(ls -l essai.bf.hff))
	if [[ "$2" != "0" ]]
	then
		taux_comp=$(echo "${infos_fichier_comp[4]} / $2" | bc -l)
	else
		taux_comp="aucun, taille apres compression : ${infos_fichier_comp[4]}"
	fi
	
	if [[ "$comparaison" == "0" ]]
	then
		echo "Test fichier $1 : OK (Taille : $2) (Taux de compression : $taux_comp)"
	else
		echo "Test fichier $1 : ERREUR (Taille : $2) (Taux de compression : $taux_comp)"
	fi
}





# Compilation
./nettoyer.sh
printf "\n\n\n"
./compiler.sh
printf "\n\n\n"
pause





# Tests

# Tests unitaires

printf "\n----------\nTests unitaires\n----------\n"

printf "\n----------\nTest arbre Huffman\n----------\n"

./build/test_arbre_huffman
pause

printf "\n----------\nTest utils\n----------\n"

printf "\n----------\nAfficher_Caractere\n----------\n"
./build/test_utils_lancement_unique 1
pause

printf "\n----------\nEcrire_Bits_8\n----------\n"
./build/test_utils_lancement_unique 2
echo "Attendu (hex) : aaf040"
echo "Ecrit (hex) :   $(xxd -p bits_ecrits.bin)"
if [[ $(xxd -p bits_ecrits.bin) == "aaf040" ]]
then
	echo "OK"
else
	echo "ERREUR"
fi
rm -f bits_ecrits.bin
pause

printf "\n----------\nLire_Bit\n----------\n"
sortie=$(./build/test_utils_lancement_unique 3)
echo "Attendu : 0101100000001010"
echo "Ecrit :   $sortie"
if [[ "$sortie" == "0101100000001010" ]]
then
	echo "OK"
else
	echo "ERREUR"
fi
pause

printf "\n----------\nEcrire_Structure_Arbre\n______12\n| | |_46\n| |_94\n|___-1\n  |_174\n----------\n"
sortie=$(./build/test_utils_lancement_unique 4)
echo "Attendu (bin) : 000111011"
echo "Sortie (bin) :  $sortie"
echo "Attendu (hex) : 1d80"
echo "Ecrit (hex) :   $(xxd -p structure_arbre.bin)"
if [[ "$sortie" == "000111011" && $(xxd -p structure_arbre.bin) == "1d80" ]]
then
	echo "OK"
else
	echo "ERREUR"
fi
rm -f structure_arbre.bin
pause

printf "\n----------\nEcrire_Code\n______12\n| | |_46\n| |_94\n|___-1\n  |_174\nValeur codees : 12 12 94 174 94 -1\n----------\n"
./build/test_utils_lancement_unique 5
echo "Attendu (hex) : 01d8"
echo "Ecrit (hex) :   $(xxd -p codes_ecrits.bin)"
if [[ $(xxd -p codes_ecrits.bin) == "01d8" ]]
then
	echo "OK"
else
	echo "ERREUR"
fi
rm -f codes_ecrits.bin
pause

printf "\n----------\nLire_Arguments\n----------\n"
sortie=$(./build/test_utils_lancements_multiples)
echo "Commande : ./build/test_utils_lancements_multiples"
echo "Attendu : Arguments manquants"
echo "Sortie :  $sortie"
if [[ "$sortie" == "Arguments manquants" ]]
then
	echo "OK"
else
	echo "ERREUR"
fi

sortie=$(./build/test_utils_lancements_multiples fichier.test)
echo "Commande : ./build/test_utils_lancements_multiples fichier.test"
echo "Attendu : BAVARD fichier.test"
echo "Sortie :  $sortie"
if [[ "$sortie" == "BAVARD fichier.test" ]]
then
	echo "OK"
else
	echo "ERREUR"
fi

sortie=$(./build/test_utils_lancements_multiples -b fichier.t)
echo "Commande : ./build/test_utils_lancements_multiples -b fichier.t"
echo "Attendu : BAVARD fichier.t"
echo "Sortie :  $sortie"
if [[ "$sortie" == "BAVARD fichier.t" ]]
then
	echo "OK"
else
	echo "ERREUR"
fi
echo " "

sortie=$(./build/test_utils_lancements_multiples -s fichier)
echo "Commande : ./build/test_utils_lancements_multiples -s fichier"
echo "Attendu : SILENCIEUX fichier"
echo "Sortie :  $sortie"
if [[ "$sortie" == "SILENCIEUX fichier" ]]
then
	echo "OK"
else
	echo "ERREUR"
fi
echo " "

sortie=$(./build/test_utils_lancements_multiples --silencieux fichier)
echo "Commande : ./build/test_utils_lancements_multiples --silencieux fichier"
echo "Attendu : SILENCIEUX fichier"
echo "Sortie :  $sortie"
if [[ "$sortie" == "SILENCIEUX fichier" ]]
then
	echo "OK"
else
	echo "ERREUR"
fi
echo " "

sortie=$(./build/test_utils_lancements_multiples --silencieux -b plop fichier)
echo "Commande : ./build/test_utils_lancements_multiples --silencieux -b plop fichier"
echo "Attendu : BAVARD fichier"
echo "Sortie :  $sortie"
if [[ "$sortie" == "BAVARD fichier" ]]
then
	echo "OK"
else
	echo "ERREUR"
fi
echo " "

sortie=$(./build/test_utils_lancements_multiples --silencieux -s -s -b -s fichier)
echo "Commande : ./build/test_utils_lancements_multiples --silencieux -s -s -b -s fichier"
echo "Attendu : SILENCIEUX fichier"
echo "Sortie :  $sortie"
if [[ "$sortie" == "SILENCIEUX fichier" ]]
then
	echo "OK"
else
	echo "ERREUR"
fi
pause





# Tests automatiques

printf "\n\n\n\n\n----------\nTests automatiques\n----------\n"

rm -f essai*

# Tests fichier vide
touch essai.bf

comparer "vide" 0

rm -f essai*

echo ""
pause



# Tests fichier valeur unique
taille=$(($RANDOM%($TAILLE_MAX+1)))
printf "v%.0s" $(seq $taille) > essai.bf

comparer "valeur unique" $taille

rm -f essai*

echo ""
pause



# Tests aleatoires

echo "*"
echo "Nombre de tests : $NB_TESTS"
echo "Taille max des fichiers testes : $TAILLE_MAX"
echo "*"

for i in $(seq $NB_TESTS); do
	taille=$(($RANDOM%($TAILLE_MAX+1)))
	dd if=/dev/urandom of=essai.bf bs=1 count=$taille status='none'

	comparer "aleatoire $i" $taille

	rm -f essai*
done

echo ""
pause





# Test sur PDF

printf "\n\n\n\n\n----------\nTest sur PDF\n----------\n"

rm -f essai*

cp livrables/rapport.pdf essai.bf
infos=($(ls -l essai.bf))
 
comparer "PDF" ${infos[4]}

mv essai.bf.hff.d fichiers_pour_tests/rapport_comp_decomp.pdf
rm -f essai*





# Test sur texte

printf "\n\n\n----------\nTest sur texte\n----------\n"

rm -f essai*

cp fichiers_pour_tests/notre_dame_de_paris.txt essai.bf
infos=($(ls -l essai.bf))
 
comparer "texte" ${infos[4]}

mv essai.bf.hff.d fichiers_pour_tests/notre_dame_de_paris_comp_decomp.txt
rm -f essai*





# Test sur texte

printf "\n\n\n----------\nTest sur image\n----------\n"

rm -f essai*

cp fichiers_pour_tests/logo_n7.png essai.bf
infos=($(ls -l essai.bf))
 
comparer "texte" ${infos[4]}

mv essai.bf.hff.d fichiers_pour_tests/logo_n7_comp_decomp.png
rm -f essai*





# Test sur audio

printf "\n\n\n----------\nTest sur audio\n----------\n"

rm -f essai*

cp fichiers_pour_tests/celtic_harp_arpeggio_dyA.wav essai.bf
infos=($(ls -l essai.bf))
 
comparer "audio" ${infos[4]}

mv essai.bf.hff.d fichiers_pour_tests/celtic_harp_arpeggio_dyA_comp_decomp.wav
rm -f essai*

echo ""
