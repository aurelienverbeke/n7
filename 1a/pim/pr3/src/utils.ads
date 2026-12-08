with Ada.Strings.Unbounded;	use Ada.Strings.Unbounded;
with Ada.Direct_IO;
with Interfaces;		use Interfaces;
with P_Arbre_Huffman;		use P_Arbre_Huffman;



-- Utilitaires divers
package Utils is
	
	package Unsigned_8_Direct_IO is new Ada.Direct_IO(Unsigned_8);

	
	
	-- Types generaux
	type T_Mode_Affichage is (BAVARD, SILENCIEUX);
	
	
	
	-- Types pour la compression uniquement
	type T_Tableau_Occurrences is array (Unsigned_8(0)..Unsigned_8(255)) of Unsigned_32;

	type T_Tableau_Creation_Arbre_Interne is array (Unsigned_16(0)..Unsigned_16(256)) of T_Arbre_Huffman;
	
	type T_Tableau_Creation_Arbre is record
		Elements : T_Tableau_Creation_Arbre_Interne;
		Nb_Elements : Unsigned_16;
	end record;

	type T_Tableau_Code is array (Unsigned_8(0)..Unsigned_8(31)) of Unsigned_8;

	type T_Element_Table_Huffman is record
		Valeur : Integer_16;
		Code : T_Tableau_Code;
		Nb_Bits_Code : Unsigned_16;
	end record;

	type T_Table_Huffman_Tableau is array (Unsigned_16(0)..Unsigned_16(256)) of T_Element_Table_Huffman;

	type T_Table_Huffman is record
		Elements : T_Table_Huffman_Tableau;
		Nb_Elements : Unsigned_16;
	end record;
	

	
	Erreur_Arguments_Manquants : Exception;



	-- Lire le mode d’affichage et le nom du fichier donnés en arguments lors du lancement
	--
	-- Paramètres :
	-- - Mode_Affichage : mode d'affiche dans la suite du programme (bavar ou silencieux)
	-- - Nom_Fichier : nom du fichier texte a (de)compresser
	procedure Lire_Arguments (Mode_Affichage : out T_Mode_Affichage ; Nom_Fichier : out Unbounded_String);



	-- Affiche un caractere code en ASCII
	-- On n'affiche que des caracteres affichables (pas sauts de ligne, NUL...) (indices 32 à 126 inclus)
	-- Sinon, on affiche le code entre crochets
	--
	-- Paramètres :
	-- - Code : code ASCII du caractere
	procedure Afficher_Caractere (Code : in Unsigned_8);

	
	
	-- Afficher l'arbre avec des caracteres
	procedure Afficher_Caracteres is new P_Arbre_Huffman.Afficher(Afficher_Valeur => Afficher_Caractere);
	
	
	
	-- Cree la table de Huffman en parcourant l'arbre recursivement
	-- On code 0 en descendant a gauche d'un noeud, et 1 en descendant a droite
	--
	-- Parametres :
	-- - Arbre : Noeud a traiter
	-- - Table : Table de Huffman a completer
	-- - Bits_Precedents : Bits de codage lus aux etapes precedentes du parcours de l'arbre
	-- - Nb_Bits_Precedents : Nombre de bits utilises pour le codage (profondeur du noeud a laquelle on se trouve)
	-- 			C'est necessaire puisque Bits_Precedents contient forcement 256 bits
	procedure Creer_Table_Huffman (Arbre : in T_Arbre_Huffman ;
					Table : in out T_Table_Huffman ;
					Bits_Precedents : in T_Tableau_Code ;
					Nb_Bits_Precedents : in Unsigned_16);



	-- Ecrit un maximum de 8 bits dans un fichier
	-- Utiliser Fermer_Securise pour fermer le buffer, sinon il peut y avoir des bits non ecrits a cause de l'octet tampon
	--
	-- Paramètres :
	-- - Buffer : fichier dans lequel ecrire
	-- - Bits : bits a ecrire (on les colle a droite)
	-- - Nb_Bits : nombre de bits de Bits a ecrure
	-- - Octet_En_Cours : on n'ecrit pas des octets entiers, il faut donc un octet tampon
	-- - Bits_Dernier_Octet_Libres : nombre de bits de l'octet tampon non utilises
	--
	-- Exemple :
	-- Pour Bits=10010110 et Nb_Bits=5, on ecrit 10110
	procedure Ecrire_Bits_8 (Buffer : in Unsigned_8_Direct_IO.File_Type ;
				Bits : in Unsigned_8 ;
				Nb_Bits : in Unsigned_8 ;
				Octet_En_Cours : in out Unsigned_8 ;
				Bits_Dernier_Octet_Libres : in out Unsigned_8);

	
	
	-- Parcours infixement l'arbre et ecrit le code dans le fichier compresse
	-- Utiliser Fermer_Securise pour fermer le buffer, sinon il peut y avoir des bits non ecrits a cause de l'octet tampon
	--
	-- Paramètres :
	-- - Buffer : fichier dans lequel ecrire
	-- - Arbre : Noeud ou on est positionne a une etape du parcours infixe
	-- - Octet_En_Cours : on n'ecrit pas des octets entiers, il faut donc un octet tampon
	-- - Bits_Dernier_Octet_Libres : nombre de bits de l'octet tampon non utilises
	-- - Mode_Affichage : mode d'affichage, BAVARD si on veut afficher le code de l'arbre par parcours infixe
	--
	-- Pre-condition : l'arbre ecrit doit etre binaire localement complet (ou binaire strict)
	procedure Ecrire_Structure_Arbre (Buffer : in Unsigned_8_Direct_IO.File_Type ;
					Arbre : in T_Arbre_Huffman ;
					Octet_En_Cours : in out Unsigned_8 ;
					Bits_Dernier_Octet_Libres : in out Unsigned_8 ;
					Mode_Affichage : in T_Mode_Affichage);				



	-- Ecrit le code compresse correspondant a une valeur dans le fichier a compresser, dans le fichier compresse
	-- Utiliser Fermer_Securise pour fermer le buffer, sinon il peut y avoir des bits non ecrits a cause de l'octet tampon
	--
	-- Parametres :
	-- - Buffer : fichier dans lequel ecrire
	-- - Table : table de Huffman utilisee pour la compression (correspondances valeurs a compresser <-> codes compresses)
	-- - Valeur : valeur du fichier a compresser a coder
	-- - Octet_En_Cours : on n'ecrit pas des octets entiers, il faut donc un octet tampon
	-- - Bits_Dernier_Octet_Libres : nombre de bits de l'octet tampon non utilises
	--
	-- Pre-condition : Valeur est dans Table
	procedure Ecrire_Code (Buffer : in Unsigned_8_Direct_IO.File_Type ;
				Table : T_Table_Huffman ;
				Valeur : in Integer_16 ;
				Octet_En_Cours : in out Unsigned_8 ;
				Bits_Dernier_Octet_Libres : in out Unsigned_8);
	

	
	-- Lit un bit dans un fichier binaire
	--
	-- Paramètres :
	-- - Buffer : buffer dans lequel lire
	-- - Position_Tete : position actuelle de la tete de lecture
	-- - Octet_En_Cours : octet tampon
	-- - Bits_Dernier_Octet_Lus : bits de l'octet tampon deja lus
	--
	-- Retourne : valeur du bit suivant disponible
	function Lire_Bit (Buffer : in Unsigned_8_Direct_IO.File_Type ;
			Position_Tete : in out Unsigned_32 ;
			Octet_En_Cours : in out Unsigned_8 ;
			Bits_Dernier_Octet_Lus : in out Unsigned_8) return Unsigned_8;
	


	-- Ferme un buffer de facon securisee
	-- S'assure qu'il ne reste pas des bits non ecrits dans Octet_En_Cours
	--
	-- Paramètres :
	-- - Buffer : buffer a fermer
	-- - Octet_En_Cours : octet tampon
	-- - Bits_Dernier_Octet_Libres : nombre de bits de l'octet tampon non utilises
	procedure Fermer_Securise (Buffer : in out Unsigned_8_Direct_IO.File_Type ;
				Octet_En_Cours : in Unsigned_8 ;
				Bits_Dernier_Octet_Libres : in Unsigned_8);

end Utils;
