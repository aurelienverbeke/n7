with Ada.Text_IO;			use Ada.Text_IO;
with SDA_Exceptions;			use SDA_Exceptions;
with Ada.Unchecked_Deallocation;

package body LCA is

	procedure Free is
		new Ada.Unchecked_Deallocation (Object => T_Cellule, Name => T_LCA);


	procedure Initialiser(Sda: out T_LCA) is
	begin
		
		Sda := Null;

	end Initialiser;


	procedure Detruire (Sda : in out T_LCA) is
	begin
		
		if Sda /= Null then
			Detruire(Sda.All.Suivant);
			Free(Sda);
		end if;

	end Detruire;


	procedure Afficher_Debug (Sda : in T_LCA) is
		
		Curseur: T_LCA := Sda; -- Curseur pour parcourir la liste
	
	begin
		
		-- Afficher chaque couple
		while Curseur /= Null loop
			Put("-->[""");
			Afficher_Cle(Curseur.All.Cle);
			Put(" : ");
			Afficher_Donnee(Curseur.All.Valeur);
			Put("]");

			Curseur := Curseur.All.Suivant;
		end loop;

		-- Afficher la marque de fin de chaine
		Put("--E");
		New_Line;

	end Afficher_Debug;


	function Est_Vide (Sda : T_LCA) return Boolean is
	begin

		return Sda = Null;
	
	end;


	function Taille (Sda : in T_LCA) return Integer is

		Compteur: Integer := 0; -- Compte le nombre d'elements dans la liste
		Curseur: T_LCA := Sda; -- Curseur pour parcourir la liste

	begin
		
		while Curseur /= Null loop
			Compteur := Compteur + 1;
			Curseur := Curseur.All.Suivant;
		end loop;

		return Compteur;
			
	end Taille;


	-- FONCTION INTERNE AJOUTEE
	-- FONCTION SURCHARGEE
	-- Chercher le pointeur vers le couple ayant la bonne cle
	--
	-- Parametres
	-- - Sda : La liste dans laquelle chercher
	-- - Cle : La cle a chercher
	--
	-- Retour : pointeur vers la cellule de cle Cle (Null si elle n'existe pas)
	function Chercher_Pointeur_Cellule_Pour_Cle (Sda : in T_LCA ; Cle : in T_Cle) return T_LCA
	is

		Curseur: T_LCA := Sda; -- Curseur pour parcourir la liste

	begin
		
		-- Avancer le curseur jusqu'au premier (et unique) couple dont la cle correspond
		-- Si aucune ne correspond, on arrivera a Curseur=Null
		while Curseur/=Null and then Curseur.All.Cle/=Cle loop
			Curseur := Curseur.All.Suivant;
		end loop;

		return Curseur;

	end Chercher_Pointeur_Cellule_Pour_Cle;


	-- FONCTION INTERNE AJOUTEE
	-- FONCTION SURCHARGEE
	-- Chercher le pointeur vers le couple ayant la bonne cle
	-- Renvoie aussi son predecesseur dans la liste
	--
	-- Parametres
	-- - Sda : La liste dans laquelle chercher
	-- - Cle : La cle a chercher
	-- - Precedent : Un pointeur dans lequel on pourra stocker le couple precedant le couple renvoye
	--
	-- Retour : pointeur vers la cellule de cle Cle (Null si elle n'existe pas)
	function Chercher_Pointeur_Cellule_Pour_Cle (Sda : in T_LCA ; Cle : in T_Cle ; Precedent : in out T_LCA) return T_LCA
	is

		Curseur: T_LCA := Sda; -- Curseur pour parcourir la liste

	begin
		
		Precedent := Null;
		
		-- Avancer le curseur jusqu'au premier (et unique) couple dont la cle correspond
		-- Si aucune ne correspond, on arrivera a Curseur=Null
		while Curseur/=Null and then Curseur.All.Cle/=Cle loop
			Precedent := Curseur;
			Curseur := Curseur.All.Suivant;
		end loop;

		return Curseur;

	end Chercher_Pointeur_Cellule_Pour_Cle;


	procedure Enregistrer (Sda : in out T_LCA ; Cle : in T_Cle ; Valeur : in T_Valeur) is

		Pointeur_Cle: T_LCA;
		Precedent: T_LCA;

	begin
		
		-- Recuperer le pointeur vers le couple ayant la bonne cle
		Pointeur_Cle := Chercher_Pointeur_Cellule_Pour_Cle(Sda, Cle, Precedent);

		if Pointeur_Cle = Null then
			-- La cle n'existe pas encore
			
			-- Creer un couple avec les valeurs demandees
			Pointeur_Cle := new T_Cellule'(Cle, Valeur, Null);

			-- L'ajouter a la liste
			if Precedent /= Null then
				-- La liste originelle n'etait pas vide
				Precedent.All.Suivant := Pointeur_Cle;
			else
				-- La liste originelle etait vide
				Sda := Pointeur_Cle;
			end if;

		else
			-- Le pointeur pointe sur un couple, la cle existe donc deja
			
			-- Remplacer l'ancienne valeur par la nouvelle
			Pointeur_Cle.All.Valeur := Valeur;
		
		end if;

	end Enregistrer;


	function Cle_Presente (Sda : in T_LCA ; Cle : in T_Cle) return Boolean is
	begin

		return Chercher_Pointeur_Cellule_Pour_Cle(Sda, Cle) /= Null;

	end;


	function La_Valeur (Sda : in T_LCA ; Cle : in T_Cle) return T_Valeur is

		Pointeur_Cle: T_LCA;

	begin
		
		Pointeur_Cle := Chercher_Pointeur_Cellule_Pour_Cle(Sda, Cle);

		if Pointeur_Cle=Null then
			raise Cle_Absente_Exception;
		end if;

		return Pointeur_Cle.All.Valeur;

	end La_Valeur;


	procedure Supprimer (Sda : in out T_LCA ; Cle : in T_Cle) is

		A_Supprimer: T_LCA;
		Precedent: T_LCA;

	begin

		A_Supprimer := Chercher_Pointeur_Cellule_Pour_Cle(Sda, Cle, Precedent);
		
		-- Lever une exception si la cle qu'on veut supprimer n'existe pas
		if A_Supprimer=Null then
			raise Cle_Absente_Exception;
		end if;

		-- Reorganiser la liste
		if Precedent=Null then
			-- Le couple a supprimer est le premier de la liste
			Sda := A_Supprimer.All.Suivant;
		else
			-- Le couple a supprimer n'est pas le premier de la liste
			Precedent.All.Suivant := A_Supprimer.All.Suivant;
		end if;

		Free(A_Supprimer);
		
	end Supprimer;


	procedure Pour_Chaque (Sda : in T_LCA) is

		Curseur: T_LCA := Sda; -- Curseur pour parcourir la liste

	begin

		while Curseur/=Null loop
			begin
				Traiter(Curseur.All.Cle, Curseur.All.Valeur);
			exception
				when others => null;
			end;

			Curseur := Curseur.All.Suivant;
		end loop;
		
	end Pour_Chaque;


end LCA;
