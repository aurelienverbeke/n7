with Ada.Command_Line;		use Ada.Command_Line;
with Ada.Text_IO;		use Ada.Text_IO;



package body Utils is

	package Unsigned_8_Text_IO is new Ada.Text_IO.Modular_IO(Unsigned_8);
	use Unsigned_8_Text_IO;

	use Unsigned_8_Direct_IO;

	
	
	procedure Lire_Arguments (Mode_Affichage : out T_Mode_Affichage ; Nom_Fichier : out Unbounded_String) is
	begin
		if Argument_Count = 0 then
			-- Il faut a minima le nom du fichier a traiter
			raise Erreur_Arguments_Manquants;
		end if;

		Mode_Affichage := BAVARD; -- Mode bavard par defaut

		Nom_Fichier := To_Unbounded_String(Argument(Argument_Count));

		-- On ne prend en compte que le dernier argument avant le nom du fichier, s’il y en a un
		if Argument_Count >= 2 and then (Argument(Argument_Count-1)="-s" or else Argument(Argument_Count-1)="--silencieux") then
			Mode_Affichage := SILENCIEUX;
		end if;
		
	end Lire_Arguments;





	procedure Afficher_Caractere (Code : in Unsigned_8) is
	begin
		if 32 <= Code and Code <= 126 then
			Put("'");
			Put(Character'Val(Code));
			Put("'");
		else
			Put("[");
			Put(Code, 1);
			Put("]");
		end if;
	end Afficher_Caractere;





	procedure Creer_Table_Huffman (Arbre : in T_Arbre_Huffman ;
					Table : in out T_Table_Huffman ;
					Bits_Precedents : in T_Tableau_Code ;
					Nb_Bits_Precedents : in Unsigned_16) is
	begin
		if Est_Feuille(Arbre) then
			Table.Elements(Table.Nb_Elements).Valeur := Get_Valeur(Arbre);
			Table.Elements(Table.Nb_Elements).Code := Bits_Precedents;
			Table.Elements(Table.Nb_Elements).Nb_Bits_Code := Nb_Bits_Precedents;
			Table.Nb_Elements := Table.Nb_Elements + 1;
		else
			declare
				Bits_Temp : T_Tableau_Code := Bits_Precedents;
				Indice_Octet_A_Modifier : constant Unsigned_8 := Unsigned_8(Nb_Bits_Precedents/8);
			begin
				Creer_Table_Huffman(Get_Fils_Gauche(Arbre), Table, Bits_Precedents, Nb_Bits_Precedents+1);
				Bits_Temp(Indice_Octet_A_Modifier) := Bits_Temp(Indice_Octet_A_Modifier)
								or Shift_Left(Unsigned_8(1), Natural(7-(Nb_Bits_Precedents mod 8)));
				Creer_Table_Huffman(Get_Fils_Droit(Arbre), Table, Bits_Temp, Nb_Bits_Precedents+1);
			end;
		end if;
	end Creer_Table_Huffman;





	procedure Ecrire_Bits_8 (Buffer : in Unsigned_8_Direct_IO.File_Type ;
				Bits : in Unsigned_8 ;
				Nb_Bits : in Unsigned_8 ;
				Octet_En_Cours : in out Unsigned_8 ;
				Bits_Dernier_Octet_Libres : in out Unsigned_8) is

	begin

		if Bits_Dernier_Octet_Libres = Nb_Bits then
			
			Octet_En_Cours := Octet_En_Cours or Bits;
			Write(Buffer, Octet_En_Cours);
			Octet_En_Cours := 0;
			Bits_Dernier_Octet_Libres := 8;

		elsif Bits_Dernier_Octet_Libres < Nb_Bits then
			
			Octet_En_Cours := Octet_En_Cours or Shift_Right(Bits, Natural(Nb_Bits-Bits_Dernier_Octet_Libres));
			Write(Buffer, Octet_En_Cours);
			Octet_En_Cours := Shift_Left(Bits, Natural(8+Bits_Dernier_Octet_Libres-Nb_Bits));
			Bits_Dernier_Octet_Libres := 8+Bits_Dernier_Octet_Libres-Nb_Bits;

		else -- Bits_Dernier_Octet_Libres > Nb_Bits

			Octet_En_Cours := Octet_En_Cours or Shift_Left(Bits, Natural(Bits_Dernier_Octet_Libres-Nb_Bits));
			Bits_Dernier_Octet_Libres := Bits_Dernier_Octet_Libres-Nb_Bits;

		end if;

	end Ecrire_Bits_8;





	procedure Ecrire_Structure_Arbre(Buffer : in Unsigned_8_Direct_IO.File_Type ;
					Arbre : in T_Arbre_Huffman ;
					Octet_En_Cours : in out Unsigned_8 ;
					Bits_Dernier_Octet_Libres : in out Unsigned_8 ;
					Mode_Affichage : in T_Mode_Affichage) is
	begin
		if Est_Feuille(Arbre) then
			-- Ajouter un 1 au code de l'arbre
			Ecrire_Bits_8(Buffer, 1, 1, Octet_En_Cours, Bits_Dernier_Octet_Libres);

			if Mode_Affichage = BAVARD then
				-- Afficher le code du parcours infixe
				Put("1");
			end if;
		else
			-- Ajouter un 0 au code de l'arbre
			Ecrire_Bits_8(Buffer, 0, 1, Octet_En_Cours, Bits_Dernier_Octet_Libres);

			if Mode_Affichage = BAVARD then
				-- Afficher le code du parcours infixe
				Put("0");
			end if;

			Ecrire_Structure_Arbre(Buffer, Get_Fils_Gauche(Arbre), Octet_En_Cours, Bits_Dernier_Octet_Libres, Mode_Affichage);

			Ecrire_Structure_Arbre(Buffer, Get_Fils_Droit(Arbre), Octet_En_Cours, Bits_Dernier_Octet_Libres, Mode_Affichage);
		end if;
	end Ecrire_Structure_Arbre;





	procedure Ecrire_Code (Buffer : in Unsigned_8_Direct_IO.File_Type ;
				Table : T_Table_Huffman ;
				Valeur : in Integer_16 ;
				Octet_En_Cours : in out Unsigned_8 ;
				Bits_Dernier_Octet_Libres : in out Unsigned_8) is

		Indice_1_Interne : Unsigned_16 := 0;
		Indice_2_Interne : Unsigned_8 := 0;
	begin
		-- Trouver le code d’Octet et son nombre de bits de codage dans la table de Huffman
		Indice_1_Interne := 0;
		while Table.Elements(Indice_1_Interne).Valeur /= Valeur loop
			Indice_1_Interne := Indice_1_Interne + 1;
		end loop;

		-- Ecrire son code compresse

		-- Ecrire tous les octets remplis
		Indice_2_Interne := 0;
		while Indice_2_Interne < Unsigned_8(Table.Elements(Indice_1_Interne).Nb_Bits_Code / 8) loop
			Ecrire_Bits_8(Buffer, Table.Elements(Indice_1_Interne).Code(Indice_2_Interne),
					8, Octet_En_Cours, Bits_Dernier_Octet_Libres);
			Indice_2_Interne := Indice_2_Interne + 1;
		end loop;

		-- Ecrire le dernier octet non rempli, s'il existe
		if Table.Elements(Indice_1_Interne).Nb_Bits_Code mod 8 /= 0 then
			Ecrire_Bits_8(Buffer,
					Shift_Right(Table.Elements(Indice_1_Interne).Code(Indice_2_Interne),
						Natural(8 - (Table.Elements(Indice_1_Interne).Nb_Bits_Code mod 8))),
					Unsigned_8(Table.Elements(Indice_1_Interne).Nb_Bits_Code mod 8),
					Octet_En_Cours,
					Bits_Dernier_Octet_Libres);
		end if;

	end Ecrire_Code;





	function Lire_Bit (Buffer : in Unsigned_8_Direct_IO.File_Type ;
			Position_Tete : in out Unsigned_32 ;
			Octet_En_Cours : in out Unsigned_8 ;
			Bits_Dernier_Octet_Lus : in out Unsigned_8) return Unsigned_8 is
	begin
		if Bits_Dernier_Octet_Lus = 8 then
			Read(Buffer, Octet_En_Cours, Unsigned_8_Direct_IO.Count(Position_Tete));
			Bits_Dernier_Octet_Lus := 0;
			Position_Tete := Position_Tete + 1;
		end if;
			
		Bits_Dernier_Octet_Lus := Bits_Dernier_Octet_Lus + 1;
		return Shift_Right(Octet_En_Cours, Natural(8-Bits_Dernier_Octet_Lus)) and Unsigned_8(1);

	end Lire_Bit;
	
	
	
	
	
	procedure Fermer_Securise (Buffer : in out Unsigned_8_Direct_IO.File_Type ;
				Octet_En_Cours : in Unsigned_8 ;
				Bits_Dernier_Octet_Libres : in Unsigned_8) is
	begin
		-- Vider le tampon dans le buffer s'il reste des bits a ecrire
		if Bits_Dernier_Octet_Libres /= 8 then
			Write(Buffer, Octet_En_Cours);
		end if;

		-- Fermer le buffer
		Close(Buffer);
	end Fermer_Securise;

end Utils;
