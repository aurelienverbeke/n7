with P_Arbre_Huffman;			use P_Arbre_Huffman;
with Interfaces;			use Interfaces;
with Ada.Text_IO;			use Ada.Text_IO;
with Ada.Integer_Text_IO;		use Ada.Integer_Text_IO;
with Ada.Strings.Unbounded;		use Ada.Strings.Unbounded;
with Ada.Text_IO.Unbounded_IO;		use Ada.Text_IO.Unbounded_IO;
with Utils;				use Utils;



procedure Decompresser is
	
	use Utils.Unsigned_8_Direct_IO;

	Mode_Affichage : T_Mode_Affichage;
	Nom_Fichier : Unbounded_String;

	Buffer_A_Decompresser : Unsigned_8_Direct_IO.File_Type;
	Buffer_Decompresse : Unsigned_8_Direct_IO.File_Type;

	Arbre_Huffman: T_Arbre_Huffman;
	Curseur_Arbre : T_Arbre_Huffman;

	Octet_Lu : Unsigned_8 := 0;
	Octet_Temp : Unsigned_8 := 0;

	Bit_Lu : Unsigned_8 := 0;

	Octet_En_Cours : Unsigned_8 := 0;
	Bits_Dernier_Octet_Lus : Unsigned_8 := 8;

	Position_Debut_Structure_Arbre : Unsigned_32 := 1;
	Position_Tete_Lecture_Bit_A_Bit : Unsigned_32 := 1;

	Position_Marqueur_Fin_Donnees : Unsigned_16;

	Erreur_Encodage_Fichier : Exception;

	Nb_Octets_Traites : Unsigned_16 := 0;

	Construction_Arbre_Finie : Boolean := False;
	Marqueur_Fin_Donnees_Atteint : Boolean := False;
	
begin
	
	-- Lire le mode d’affichage et le nom du fichier donnés en arguments lors du lancement
	Lire_Arguments(Mode_Affichage, Nom_Fichier);

	
	
	
	
	if Mode_Affichage = BAVARD then
		New_Line;
		Put("----------");
		New_Line;
		Put("Debut de la decompression...");
		New_Line;
		Put("----------");
		New_Line;
	end if;





	if Mode_Affichage = BAVARD then
		New_Line;
		Put("----------");
		New_Line;
		Put("Ouverture du fichier ");
		Put(Nom_Fichier);
		Put(" ...");
		New_Line;
		Put("----------");
		New_Line;
	end if;





	-- Ouvrir Nom_Fichier en mode lecture dans Buffer_A_Decompresser
	Open(Buffer_A_Decompresser, In_File, To_String(Nom_Fichier));





	-- Le fichier est vide, on ne le decompresse pas
	if Size(Buffer_A_Decompresser) = 0 then
		if Mode_Affichage = BAVARD then
			New_Line;
			Put("----------");
			New_Line;
			Put("Fichier vide. Pas de decompression.");
			New_Line;
			Put("----------");
			New_Line;
		end if;

		Create(Buffer_Decompresse, Out_File, To_String(Nom_Fichier & To_Unbounded_String(".d")));

		goto Fin;
	end if;
	
	



	----------
	-- Creer l'arbre de Huffman
	----------
	
	if Mode_Affichage = BAVARD then
		New_Line;
		Put("----------");
		New_Line;
		Put("Creation de l'arbre de Huffman...");
		New_Line;
		Put("----------");
		New_Line;
	end if;

	-- Initialiser un arbre vide
	Initialiser(Arbre_Huffman);

	
	
	-- Determiner la position du debut de la structure de l’arbre
	
	Read(Buffer_A_Decompresser, Octet_Lu, 3); -- On saute les 2 octets de position de marqueur de fin de données
	
	loop
		Octet_Temp := Octet_Lu;
		Read(Buffer_A_Decompresser, Octet_Lu);
	exit when Octet_Lu = Octet_Temp or else End_Of_File(Buffer_A_Decompresser);
	end loop;

	-- On doit avoir deux octets qui se repetent
	if(End_Of_File(Buffer_A_Decompresser)) then
		raise Erreur_Encodage_Fichier;
	end if;

	Position_Debut_Structure_Arbre := Unsigned_32(Index(Buffer_A_Decompresser));
	Position_Tete_Lecture_Bit_A_Bit := Position_Debut_Structure_Arbre;

	if Mode_Affichage = BAVARD then
		New_Line;
		Put("----------");
		New_Line;
		Put("Position de debut de la structure de l'arbre : ");
		Put(Integer(Position_Debut_Structure_Arbre), 1);
		New_Line;
		Put("----------");
		New_Line;
	end if;




	
	Read(Buffer_A_Decompresser, Octet_Lu, 1);
	Position_Marqueur_Fin_Donnees := Shift_Left(Unsigned_16(Octet_Lu), 8);
	Read(Buffer_A_Decompresser, Octet_Lu, 2);
	Position_Marqueur_Fin_Donnees := Position_Marqueur_Fin_Donnees or Unsigned_16(Octet_Lu);

	while not Construction_Arbre_Finie loop
		Bit_Lu := Lire_Bit(Buffer_A_Decompresser, Position_Tete_Lecture_Bit_A_Bit, Octet_En_Cours, Bits_Dernier_Octet_Lus);
		
		-- Mettre a jour l’arbre en fonction du bit de structure lu
		if Bit_Lu = 0 then

			-- Ajouter un noeud vide à l’arbre comme fils gauche et pointer dessus
			Creer_Fils_Gauche(Arbre_Huffman);
			Descendre_Fils_Gauche(Arbre_Huffman);

		else
			begin
				-- Attribuer la valeur correspondant au noeud pointe
				if Nb_Octets_Traites < Position_Marqueur_Fin_Donnees then
					Read(Buffer_A_Decompresser, Octet_Lu, Unsigned_8_Direct_IO.Count(3+Nb_Octets_Traites));
					Set_Valeur(Arbre_Huffman, Integer_16(Octet_Lu));
				elsif Nb_Octets_Traites = Position_Marqueur_Fin_Donnees then
					Set_Valeur(Arbre_Huffman, -1);
				else
					Read(Buffer_A_Decompresser, Octet_Lu, Unsigned_8_Direct_IO.Count(2+Nb_Octets_Traites));
					Set_Valeur(Arbre_Huffman, Integer_16(Octet_Lu));
				end if;

				-- Remonter au prochain noeud avec un fils droit libre
				loop
					Remonter_Parent(Arbre_Huffman);
				exit when Est_Fils_Droit_Libre(Arbre_Huffman);
				end loop;

				-- Ajouter un noeud vide à l’arbre comme fils droit et pointer dessus
				Creer_Fils_Droit(Arbre_Huffman);
				Descendre_Fils_Droit(Arbre_Huffman);

				Nb_Octets_Traites := Nb_Octets_Traites + 1;

			exception
				when Erreur_Parent_Inexistant =>
					-- On ne peut plus remonter dans l'arbre, on a atteint la racine
					Construction_Arbre_Finie := True;
			end;

		end if;
	end loop;
	
	
	
	
	
	if Mode_Affichage = BAVARD then
		-- Afficher l'arbre de Huffman
		New_Line;
		Put("----------");
		New_Line;
		Put("Arbre : ");
		Afficher_Caracteres(Arbre_Huffman, False);
		New_Line;
		Put("----------");
		New_Line;
	end if;
	
	
	
	
	
	----------
	-- Decompresser le buffer a l'aide de l'arbre
	----------
	
	if Mode_Affichage = BAVARD then
		New_Line;
		Put("----------");
		New_Line;
		Put("Decompression du buffer...");
		New_Line;
		Put("----------");
		New_Line;
	end if;

	
	
	-- Ouvrir Nom_Fichier.d en ecriture dans Buffer_Decompresse
	Create(Buffer_Decompresse, Out_File, To_String(Nom_Fichier & To_Unbounded_String(".d")));

	

	loop
		-- Avancer dans l’arbre jusqu’à la feuille correspondant au code lu

		-- Remise du curseur a la racine de l’arbre
		Curseur_Arbre := Arbre_Huffman;

		while not Est_Feuille(Curseur_Arbre) loop
			Bit_Lu := Lire_Bit(Buffer_A_Decompresser, Position_Tete_Lecture_Bit_A_Bit, Octet_En_Cours, Bits_Dernier_Octet_Lus);

			-- Avancer dans l’arbre en fonction de la valeur du bit (0 vers la gauche, 1 vers la droite)
			if Bit_Lu = 0 then
				Descendre_Fils_Gauche(Curseur_Arbre);
			else
				Descendre_Fils_Droit(Curseur_Arbre);
			end if;
		end loop;

		-- Ajouter l’octet pointe par l’arbre au buffer decompresse si ce n’est pas le marqueur de fin de donnees
		if Get_Valeur(Curseur_Arbre) /= -1 then
			Write(Buffer_Decompresse, Unsigned_8(Get_Valeur(Curseur_Arbre)));
		else
			Marqueur_Fin_Donnees_Atteint := True;
		end if;

	exit when Marqueur_Fin_Donnees_Atteint;
	end loop;


	
	
	
	-- Fermer les fichiers ouverts
	<<Fin>>
	Close(Buffer_Decompresse);
	Close(Buffer_A_Decompresser);



	-- Desallouer la memoire
	Detruire(Arbre_Huffman);
	




	if Mode_Affichage = BAVARD then
		New_Line;
		Put("----------");
		New_Line;
		Put("Decompression terminee...");
		New_Line;
		Put("Fichier decompresse exporte dans ");
		Put(Nom_Fichier & To_Unbounded_String(".d"));
		New_Line;
		Put("----------");
		New_Line;
		New_Line;
	end if;

end Decompresser;
