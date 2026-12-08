with Ada.Text_IO;		use Ada.Text_IO;
with Interfaces;		use Interfaces;
with Utils;			use Utils;
with Ada.IO_Exceptions;
with Ada.Command_Line;		use Ada.Command_Line;
with P_Arbre_Huffman;		use P_Arbre_Huffman;

procedure Test_Utils_Lancement_Unique is

	use Utils.Unsigned_8_Direct_IO;

	package Unsigned_8_Text_IO is new Ada.Text_IO.Modular_IO(Unsigned_8);
	use Unsigned_8_Text_IO;
	


	-- Test de Afficher_Caractere
	procedure Test_Afficher_Caractere is
	begin
		for i in Unsigned_8 range 0..255 loop
			Afficher_Caractere(i);
			New_Line;
		end loop;
	end Test_Afficher_Caractere;

	
	
	-- Test de Ecrire_Bits_8 
	procedure Test_Ecrire_Bits_8 is
		Fichier: Unsigned_8_Direct_IO.File_Type;
		Octet_En_Cours : Unsigned_8 := 0;
		Bits_Libres : Unsigned_8 := 8;
	begin
		-- Création d'un fichier binaire pour écrire des bits
		Create(Fichier, Out_File, "bits_ecrits.bin");

		-- Écriture de 8 bits (10101010)
		Ecrire_Bits_8(Fichier, 170, 8, Octet_En_Cours, Bits_Libres);

		-- Écriture de 4 bits (1111)
		Ecrire_Bits_8(Fichier, 15, 4, Octet_En_Cours, Bits_Libres);

		-- Écriture de 7 bits (000001)
		Ecrire_Bits_8(Fichier, 1, 6, Octet_En_Cours, Bits_Libres);

		-- Fermeture du fichier 
		Fermer_Securise(Fichier, Octet_En_Cours, Bits_Libres);
	end Test_Ecrire_Bits_8;

	
	
	-- Test de Lire_Bit
	procedure Test_Lire_Bit is
		Fichier: Unsigned_8_Direct_IO.File_Type;
		Position : Unsigned_32 := 1;
		Octet_En_Cours : Unsigned_8 := 0;
		Bits_Lus : Unsigned_8 := 8;
		Bit : Unsigned_8;
	begin
		-- Ouvrir le fichier binaire contenant les bits à lire
		Open(Fichier, In_File, "liste_bits.bin");

		-- Lire tous les bits du fichier jusqu'à la fin
		while True loop
			Bit := Lire_Bit(Fichier, Position, Octet_En_Cours, Bits_Lus);
			Put(Bit, 1); -- Affiche chaque bit lu
		end loop;

	exception
		when ADA.IO_EXCEPTIONS.END_ERROR =>
			-- Fermeture du fichier
			Close(Fichier);
	end Test_Lire_Bit;



	-- Genere un arbre simple de test
	-- Structure :
	-- ______12
	-- | | |_46
	-- | |_94
	-- |___-1
	--   |_174
	procedure Generer_Arbre_Test(Arbre : in out T_Arbre_Huffman) is
	begin
		Initialiser(Arbre);
		Creer_Fils_Gauche(Arbre);
		Descendre_Fils_Gauche(Arbre);
		Creer_Fils_Gauche(Arbre);
		Descendre_Fils_Gauche(Arbre);
		Creer_Fils_Gauche(Arbre);
		Descendre_Fils_Gauche(Arbre);
		Set_Valeur(Arbre, 12);
		Remonter_Parent(Arbre);
		Creer_Fils_Droit(Arbre);
		Descendre_Fils_Droit(Arbre);
		Set_Valeur(Arbre, 46);
		Remonter_Parent(Arbre);
		Remonter_Parent(Arbre);
		Creer_Fils_Droit(Arbre);
		Descendre_Fils_Droit(Arbre);
		Set_Valeur(Arbre, 94);
		Remonter_Parent(Arbre);
		Remonter_Parent(Arbre);
		Creer_Fils_Droit(Arbre);
		Descendre_Fils_Droit(Arbre);
		Creer_Fils_Gauche(Arbre);
		Descendre_Fils_Gauche(Arbre);
		Set_Valeur(Arbre, -1);
		Remonter_Parent(Arbre);
		Creer_Fils_Droit(Arbre);
		Descendre_Fils_Droit(Arbre);
		Set_Valeur(Arbre, 174);
		Remonter_Parent(Arbre);
		Remonter_Parent(Arbre);
		--Afficher_Caracteres(Arbre, False);
	end Generer_Arbre_Test;



	-- Test de Ecrire_Structure_Arbre
	procedure Test_Ecrire_Structure_Arbre is
		Fichier : Unsigned_8_Direct_IO.File_Type;
		Arbre : T_Arbre_Huffman;
		Octet_En_Cours : Unsigned_8 := 0;
		Bits_Lus : Unsigned_8 := 8;
	begin
		-- Creation de l'arbre
		Generer_Arbre_Test(Arbre);

		-- Ecriture de sa structure
		Create(Fichier, Out_File, "structure_arbre.bin");
		Ecrire_Structure_Arbre(Fichier, Arbre, Octet_En_Cours, Bits_Lus, BAVARD);
		Fermer_Securise(Fichier, Octet_En_Cours, Bits_Lus);
	end Test_Ecrire_Structure_Arbre;



	-- Test de Ecrire_Code
	procedure Test_Ecrire_Code is
		Fichier : Unsigned_8_Direct_IO.File_Type;
		Arbre : T_Arbre_Huffman;
		Table : T_Table_Huffman;
		Octet_En_Cours : Unsigned_8 := 0;
		Bits_Lus : Unsigned_8 := 8;
	begin
		-- Creation de l'arbre
		Generer_Arbre_Test(Arbre);

		-- Creation de la table associee
		Creer_Table_Huffman(Arbre, Table, (others => 0), 0);

		-- Ecriture de quelques valeurs
		Create(Fichier, Out_File, "codes_ecrits.bin");
		Ecrire_Code(Fichier, Table, 12, Octet_En_Cours, Bits_Lus);
		Ecrire_Code(Fichier, Table, 12, Octet_En_Cours, Bits_Lus);
		Ecrire_Code(Fichier, Table, 94, Octet_En_Cours, Bits_Lus);
		Ecrire_Code(Fichier, Table, 174, Octet_En_Cours, Bits_Lus);
		Ecrire_Code(Fichier, Table, 94, Octet_En_Cours, Bits_Lus);
		Ecrire_Code(Fichier, Table, -1, Octet_En_Cours, Bits_Lus);
		Fermer_Securise(Fichier, Octet_En_Cours, Bits_Lus);
	end Test_Ecrire_Code;

begin
	
	-- Appeler les procedures de test en fonction de la valeur passee en argument
	if Argument(1) = "1" then
		Test_Afficher_Caractere;
	elsif Argument(1) = "2" then
		Test_Ecrire_Bits_8;
	elsif Argument(1) = "3" then
		Test_Lire_Bit;
	elsif Argument(1) = "4" then
		Test_Ecrire_Structure_Arbre;
	elsif Argument(1) = "5" then
		Test_Ecrire_Code;
	end if;

end Test_Utils_Lancement_Unique;
