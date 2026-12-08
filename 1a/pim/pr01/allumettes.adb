with Ada.Text_IO;
use Ada.Text_IO;
with Ada.Integer_Text_IO;
use Ada.Integer_Text_IO;
with Alea;

--------------------------------------------------------------------------------
--  Auteur   : Aurélien VERBEKE groupe G
--  Objectif : Jouer au jeu des allumettes face à la machine
--------------------------------------------------------------------------------

procedure Allumettes is

	package Alea_1_3 is
		new Alea (1, 3);
	use Alea_1_3;

	type Niveaux_Machine is (Naif, Distrait, Rapide, Expert); -- niveaux de difficulte disponibles pour la machine
	type Joueurs is (Machine, Joueur); -- joueurs possibles

	NOMBRE_ALLUMETTES_INITIAL: constant Integer := 13; -- nombre d'allumettes au debut du jeu
	NOMBRE_LIGNES_AFFICHAGE_ALLUMETTES: constant Integer := 3; -- hauteur de l'allumette affichee
	TAILLE_GROUPE_AFFICHAGE_ALLUMETTES: constant Integer := 5; -- les allumettes sont groupees par ... a l'affichage
	
	Joueur_En_Cours: Joueurs; -- machine ou joueur
	Nombre_Allumettes: Integer; -- nombre d'allumettes restantes a un moement du jeu
	Nombre_Allumettes_Jouees: Integer; -- nombre d'allumettes jouees par le joueur ou la machine a un tour
	Niveau: Niveaux_Machine; -- niveau de difficulte de la machine
	Coup_Autorise: Boolean := False; -- le coup joue precedemment est legal
	Borne_Max: Integer; -- pour la generation de nombre aleatoire

	-- Buffers temporaires utiles uniquement a la lecture
	Niveau_Lu: Character;
	Joueur_Commence: Character;

begin
	-- Initialiser le nombre d'allumettes
	Nombre_Allumettes := NOMBRE_ALLUMETTES_INITIAL;





	-- Demander le niveau de jeu à l'utilisateur et lui confirmer
	Put("Niveau de l'ordinateur (n)aïf, (d)istrait, (r)apide ou (e)xpert ? ");
	Get(Niveau_Lu);
	Skip_Line;

	case Niveau_Lu is
		when 'n'|'N' =>
			Put_Line("Mon niveau est naïf.");
			Niveau := Naif;
		when 'd'|'D' =>
			Put_Line("Mon niveau est distrait.");
			Niveau := Distrait;
		when 'r'|'R' =>
			Put_Line("Mon niveau est rapide.");
			Niveau := Rapide;
		when others =>
			Put_Line("Mon niveau est expert.");
			Niveau := Expert;
	end case;





	-- Déterminer le premier joueur
	Put("Est-ce que vous commencez (o/n) ? ");
	Get(Joueur_Commence);
	Skip_Line;

	if Joueur_Commence='o' or Joueur_Commence='O' then
		Joueur_En_Cours := Joueur;
	else
		Joueur_En_Cours := Machine;
	end if;





	-- On veut afficher les allumettes la premiere fois
	Coup_Autorise := True;
	
	loop
		-- Jouer et verifier l'action
		
		-- Afficher les allumettes restantes si nécessaire
		if Coup_Autorise then
			-- Afficher les allumettes restantes
			New_Line;
			for Inutilise in 1..NOMBRE_LIGNES_AFFICHAGE_ALLUMETTES loop
				-- Afficher le nombre d'allumettes en "|" par groupe de TAILLE_GROUPE_AFFICHAGE_ALLUMETTES
				Put("| "); -- Si on affiche les allumettes, c’est qu’il en reste a minima une
				for Indice_Allumette in 1..(Nombre_Allumettes-1) loop
					-- Afficher une allumette en separant si necessaire
					if Indice_Allumette mod TAILLE_GROUPE_AFFICHAGE_ALLUMETTES = 0 then
						Put("  | ");
					else
						Put("| ");
					end if;
				end loop;
				New_Line;
			end loop;
			New_Line;
		end if;
		
		-- On part du principe que le coup à venir est faux, on l’autorisera ensuite
		Coup_Autorise := False;

		-- Jouer
		if Joueur_En_Cours=Machine then
			-- Faire jouer la machine
			case Niveau is
				when Naif =>
					-- Jouer en niveau naif
					Borne_Max := Integer'Min(Nombre_Allumettes, 3);
					-- On veut un nombre entre 1 et Borne_Max,
					-- mais le générateur ne permet que de faire entre 1 et 3,
					-- on boucle tant qu’on n’a pas ce que l’on cherche
					loop
						Get_Random_Number(Nombre_Allumettes_Jouees);
					exit when 1<=Nombre_Allumettes_Jouees and Nombre_Allumettes_Jouees<=Borne_Max;
					end loop;
				when Distrait => Get_Random_Number(Nombre_Allumettes_Jouees);
				when Rapide => Nombre_Allumettes_Jouees := Integer'Min(Nombre_Allumettes, 3);
				when Expert =>
					-- Jouer en niveau expert
					-- Il faut laisser [multiple de 4 + 1] allumettes
					if Nombre_Allumettes mod 4 = 0 then
						Nombre_Allumettes_Jouees := 3;
					elsif Nombre_Allumettes mod 4 <= 2 then
						-- Dans le cas où (Nombre_Allumettes mod 4 = 1),
						-- on n'est pas dans une position confortable,
						-- on n’en prend qu’une pour se laisser le temps de corriger le tir
						Nombre_Allumettes_Jouees := 1;
					else
						Nombre_Allumettes_Jouees := 2;
					end if;
			end case;
			
			-- Afficher le nombre d’allumettes jouées par la machine
			if Nombre_Allumettes_Jouees=1 then
				Put_Line("Je prends 1 allumette.");
			else
				Put("Je prends ");
				Put(Nombre_Allumettes_Jouees, 1);
				Put(" allumettes.");
				New_Line;
			end if;
		else
			-- Faire jouer le joueur
			Put("Combien d'allumettes prenez-vous ? ");
			Get(Nombre_Allumettes_Jouees);
		end if;
		
		-- Analyser le coup
		if Nombre_Allumettes_Jouees<=0 then
			Put_Line("Arbitre : Il faut prendre au moins une allumette.");
		elsif Nombre_Allumettes_Jouees>3 then
			Put_Line("Arbitre : Il est interdit de prendre plus de 3 allumettes.");
		elsif Nombre_Allumettes=2 and Nombre_Allumettes_Jouees>2 then
			Put_Line("Arbitre : Il reste seulement 2 allumettes.");
		elsif Nombre_Allumettes=1 and Nombre_Allumettes_Jouees>1 then
			Put_Line("Arbitre : Il reste une seule allumette.");
		else
			Coup_Autorise := True;
		end if;

		if Coup_Autorise then
			Nombre_Allumettes := Nombre_Allumettes - Nombre_Allumettes_Jouees;
			
			--Permuter le joueur
			if Joueur_En_Cours=Machine then
				Joueur_En_Cours := Joueur;
			else
				Joueur_En_Cours := Machine;
			end if;

		end if;
	exit when Nombre_Allumettes=0 and Coup_Autorise;
	-- On sort quand il ne reste plus d'allumettes et que le joueur a joue un coup legal
	end loop;
	




	-- Afficher le gagnant
	-- Le gagnant est dans Joueur_En_Cours
	New_Line;
	if Joueur_En_Cours=Joueur then
		Put_Line("Vous avez gagné.");
	else
		Put_Line("J'ai gagné.");
	end if;
	New_Line;

end Allumettes;
