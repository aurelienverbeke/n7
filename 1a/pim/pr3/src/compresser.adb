with P_Arbre_Huffman;			use P_Arbre_Huffman;
with Interfaces;			use Interfaces;
with Ada.Text_IO;			use Ada.Text_IO;
with Ada.Integer_Text_IO;		use Ada.Integer_Text_IO;
with Ada.Strings.Unbounded;		use Ada.Strings.Unbounded;
with Ada.Text_IO.Unbounded_IO;		use Ada.Text_IO.Unbounded_IO;
with Utils;				use Utils;



procedure Compresser is
	
	use Utils.Unsigned_8_Direct_IO;

	Mode_Affichage : T_Mode_Affichage;
	Nom_Fichier : Unbounded_String;

	Buffer_A_Compresser : Unsigned_8_Direct_IO.File_Type;
	Buffer_Compresse : Unsigned_8_Direct_IO.File_Type;

	Octet_Lu : Unsigned_8;

	Occurrences : T_Tableau_Occurrences := (others => 0);
	Tableau_Creation_Arbre : T_Tableau_Creation_Arbre;
	Table_Huffman : T_Table_Huffman;

	Arbre_Huffman: T_Arbre_Huffman;
	Noeud_Temp : T_Arbre_Huffman;

	Indice_1 : Unsigned_16 := 0;
	Indice_2 : Unsigned_16;

	Bits_Dernier_Octet_Libres : Unsigned_8 := 8;
	Octet_En_Cours : Unsigned_8 := 0;
	
begin
	
	-- Lire le mode d’affichage et le nom du fichier donnés en arguments lors du lancement
	Lire_Arguments(Mode_Affichage, Nom_Fichier);

	
	
	
	
	if Mode_Affichage = BAVARD then
		New_Line;
		Put("----------");
		New_Line;
		Put("Debut de la compression...");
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





	-- Ouvrir Nom_Fichier en mode lecture dans Buffer_A_Compresser
	Open(Buffer_A_Compresser, In_File, To_String(Nom_Fichier));





	-- Le fichier est vide, on ne le compresse pas
	if Size(Buffer_A_Compresser) = 0 then
		if Mode_Affichage = BAVARD then
			New_Line;
			Put("----------");
			New_Line;
			Put("Fichier vide. Pas de compression.");
			New_Line;
			Put("----------");
			New_Line;
		end if;

		Create(Buffer_Compresse, Out_File, To_String(Nom_Fichier & To_Unbounded_String(".hff")));

		goto Fin;
	end if;
	
	
	
	

	----------
	-- Calculer l'arbre de Huffman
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

	-- Calculer les occurrences de chaque octet en lisant chaque octet du fichier
	while not End_Of_File(Buffer_A_Compresser) loop
		Read(Buffer_A_Compresser, Octet_Lu);
		Occurrences(Octet_Lu) := Occurrences(Octet_Lu) + 1;
	end loop;

	if Mode_Affichage = BAVARD then
		New_Line;
		Put("----------");
		New_Line;
		Put("Occurrences :");
		New_Line;

		for Indice in Unsigned_8(0)..Unsigned_8(255) loop
			Put(Integer(Indice), 1);
			Put(" : ");
			Put(Integer(Occurrences(Indice)), 1);
			Put("     ");
		end loop;
		
		New_Line;
		Put("----------");
		New_Line;
	end if;





	-- Creer l'arbre de Huffman a partir des occurrences
	
	-- Initialiser Tableau_Creation_Arbre avec des noeuds uniques correspondant à chaque symbole d’occurrence non nulle
	Tableau_Creation_Arbre.Nb_Elements := 0;

	for Indice in Unsigned_8(0)..Unsigned_8(255) loop
		if Occurrences(Indice) > 0 then
			Initialiser(Tableau_Creation_Arbre.Elements(Tableau_Creation_Arbre.Nb_Elements));

			Set_Valeur(Tableau_Creation_Arbre.Elements(Tableau_Creation_Arbre.Nb_Elements), Integer_16(Indice));
			Set_Poids(Tableau_Creation_Arbre.Elements(Tableau_Creation_Arbre.Nb_Elements), Occurrences(Indice));
			
			Tableau_Creation_Arbre.Nb_Elements := Tableau_Creation_Arbre.Nb_Elements + 1;
		end if;
	end loop;

	-- Ajouter à Tableau_Creation_Arbre un noeud de poids nul et de valeur -1 pour le marqueur de fin de fichier
	Initialiser(Tableau_Creation_Arbre.Elements(Tableau_Creation_Arbre.Nb_Elements));

	Set_Valeur(Tableau_Creation_Arbre.Elements(Tableau_Creation_Arbre.Nb_Elements), -1);
	Set_Poids(Tableau_Creation_Arbre.Elements(Tableau_Creation_Arbre.Nb_Elements), 0);
	
	Tableau_Creation_Arbre.Nb_Elements := Tableau_Creation_Arbre.Nb_Elements + 1;

	while Tableau_Creation_Arbre.Nb_Elements > 1 loop
		-- Trouver les 2 noeuds de poids les plus faibles 
		
		-- Trouver le 1er noeud de poids le plus faible
		Indice_1 := 0;
		for Indice in Unsigned_16(1)..Tableau_Creation_Arbre.Nb_Elements-1 loop
			if Get_Poids(Tableau_Creation_Arbre.Elements(Indice)) < Get_Poids(Tableau_Creation_Arbre.Elements(Indice_1)) then
				Indice_1 := Indice;
			end if;
		end loop;
			
		-- Trouver le 2e noeud de poids le plus faible
		
		-- On ne veut pas que les 2 indices des minimums soient les mêmes
		if Indice_1 = 0 then
			Indice_2 := 1;
		else
			Indice_2 := 0;
		end if;

		for Indice in Unsigned_16(0)..Tableau_Creation_Arbre.Nb_Elements-1 loop
			if Get_Poids(Tableau_Creation_Arbre.Elements(Indice)) < Get_Poids(Tableau_Creation_Arbre.Elements(Indice_2))
					and Indice /= Indice_1 then
				Indice_2 := Indice;
			end if;
		end loop;



		-- Creer un noeud qui sera leur parent et les y relier
		-- Mettre a jour le poids comme leur somme
		Initialiser(Noeud_Temp);
		Set_Fils_Gauche(Noeud_Temp, Tableau_Creation_Arbre.Elements(Indice_1));
		Set_Fils_Droit(Noeud_Temp, Tableau_Creation_Arbre.Elements(Indice_2));
		Set_Poids(Noeud_Temp, Get_Poids(Tableau_Creation_Arbre.Elements(Indice_1)) + Get_Poids(Tableau_Creation_Arbre.Elements(Indice_2)));



		-- Remplacer le premier noeud par le parent dans Tableau_Creation_Arbre
		Tableau_Creation_Arbre.Elements(Indice_1) := Noeud_Temp;



		-- Déplacer tous les noeuds après le 2e noeud de poids minimal d’une case en arrière
		for Indice in Indice_2..Tableau_Creation_Arbre.Nb_Elements-2 loop
			 Tableau_Creation_Arbre.Elements(Indice) := Tableau_Creation_Arbre.Elements(Indice+1);
		end loop;
		Tableau_Creation_Arbre.Nb_Elements := Tableau_Creation_Arbre.Nb_Elements - 1;
	end loop;

	Arbre_Huffman := Tableau_Creation_Arbre.Elements(0);

	
	
	
	
	if Mode_Affichage = BAVARD then
		-- Afficher l'arbre de Huffman
		New_Line;
		Put("----------");
		New_Line;
		Put("Arbre :");
		New_Line;
		Afficher_Caracteres(Arbre_Huffman, True);
		New_Line;
		Put("----------");
		New_Line;
	end if;





	----------
	-- Calculer la table de Huffman
	----------
	
	Table_Huffman.Nb_Elements := 0;
	Creer_Table_Huffman(Arbre_Huffman, Table_Huffman, (others => 0), 0);

	
	
	
	
	if Mode_Affichage = BAVARD then
		-- Afficher la table de Huffman
		New_Line;
		Put("----------");
		New_Line;
		Put("Table :");
		New_Line;
		for Indice in Unsigned_16(0)..Table_Huffman.Nb_Elements-1 loop
			if Table_Huffman.Elements(Indice).Valeur = -1 then
				Put("'\$'");
			else
				Afficher_Caractere(Unsigned_8(Table_Huffman.Elements(Indice).Valeur));
			end if;
			Put(" --> ");
			for Indice_Bit in Unsigned_16(0)..Table_Huffman.Elements(Indice).Nb_Bits_Code-1 loop
				if (Shift_Right(Table_Huffman.Elements(Indice).Code(Unsigned_8(Indice_Bit/8)), Natural(7-(Indice_Bit mod 8))) and Unsigned_8(1)) = Unsigned_8(0) then
					Put("0");
				else
					Put("1");
				end if;
			end loop;
			New_Line;
		end loop;
		Put("----------");
		New_Line;
	end if;





	----------
	-- Encoder le fichier a l'aide de la table
	----------
	
	Create(Buffer_Compresse, Out_File, To_String(Nom_Fichier & To_Unbounded_String(".hff")));

	-- Ecrire les octets encodes en en-tete de Buffer_Compresse
	
	-- Ecrire la position du marqueur de fin de données sur 2 octets en convention big endian
	Indice_1 := 0;
	while Table_Huffman.Elements(Indice_1).Valeur /= -1 loop
		Indice_1 := Indice_1 + 1;
	end loop;
	Write(Buffer_Compresse, Unsigned_8(Shift_Right(Indice_1, 8)));
	Write(Buffer_Compresse, Unsigned_8(Indice_1 and Unsigned_16(255)));

	-- Ecrire tous les autres octets
	for Indice in Unsigned_16(0)..Table_Huffman.Nb_Elements-1 loop
		if Table_Huffman.Elements(Indice).Valeur /= -1 then
			Write(Buffer_Compresse, Unsigned_8(Table_Huffman.Elements(Indice).Valeur));
		end if;
	end loop;

	-- Doubler le dernier octet, même si c'est celui correspondant au marqueur de fin de données
	if Table_Huffman.Elements(Table_Huffman.Nb_Elements-1).Valeur = -1 then
		Write(Buffer_Compresse, 0); -- c'est le dernier, donc il est seul, donc il est en position 0
	else
		Write(Buffer_Compresse, Unsigned_8(Table_Huffman.Elements(Table_Huffman.Nb_Elements-1).Valeur));
	end if;
	



	
	
	-- Ecrire la structure de l’arbre dans Buffer_Compresse (parcours infixe recursif)
	
	if Mode_Affichage = BAVARD then
		-- Afficher le code du parcours infixe
		New_Line;
		Put("----------");
		New_Line;
		Put("Code du parcours infixe de l'arbre :");
		New_Line;
	end if;

	Octet_En_Cours := 0;
	Bits_Dernier_Octet_Libres := 8;
	
	Ecrire_Structure_Arbre(Buffer_Compresse, Arbre_Huffman, Octet_En_Cours, Bits_Dernier_Octet_Libres, Mode_Affichage);

	if Mode_Affichage = BAVARD then
		-- Afficher le code du parcours infixe
		New_Line;
		Put("----------");
		New_Line;
	end if;



	-- Ecrire les donnees compressees dans Buffer_Compresse
	
	-- Revenir au debut du fichier a compresser
	Set_Index(Buffer_A_Compresser, 1);
	
	-- Parcourir tous les octets du fichier a compresser et les coder
	while not End_Of_File(Buffer_A_Compresser) loop
		Read(Buffer_A_Compresser, Octet_Lu);
		
		Ecrire_Code(Buffer_Compresse, Table_Huffman, Integer_16(Octet_Lu), Octet_En_Cours, Bits_Dernier_Octet_Libres);
	end loop;

	-- Ajouter le marqueur de fin de données
	Ecrire_Code(Buffer_Compresse, Table_Huffman, -1, Octet_En_Cours, Bits_Dernier_Octet_Libres);

	
	
	
	
	<<Fin>>
	-- Fermer les fichiers ouverts
	Fermer_Securise(Buffer_Compresse, Octet_En_Cours, Bits_Dernier_Octet_Libres);
	Close(Buffer_A_Compresser);



	-- Desallouer la memoire
	Detruire(Arbre_Huffman);





	if Mode_Affichage = BAVARD then
		New_Line;
		Put("----------");
		New_Line;
		Put("Compression terminee...");
		New_Line;
		Put("Fichier compresse exporte dans ");
		Put(Nom_Fichier & To_Unbounded_String(".hff"));
		New_Line;
		Put("----------");
		New_Line;
		New_Line;
	end if;

end Compresser;
