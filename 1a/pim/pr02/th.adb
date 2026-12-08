with Ada.Text_IO;			use Ada.Text_IO;
with Ada.Integer_Text_IO;		use Ada.Integer_Text_IO;

package body TH is

	procedure Initialiser(Th: out T_TH) is
	begin
		
		-- Initialiser toutes les LCA
		for I in Indices loop
			Initialiser(Th(I));
		end loop;

	end Initialiser;


	procedure Detruire (Th : in out T_TH) is
	begin
		
		-- Detruire toutes les LCA
		for I in Indices loop
			Detruire(Th(I));
		end loop;

	end Detruire;


	procedure Afficher_Debug (Th : in T_TH) is
		procedure Afficher_Debug_Interne is
			new LCA_Interne.Afficher_Debug(Afficher_Cle => Afficher_Cle, Afficher_Donnee => Afficher_Donnee);
	
	begin
		
		-- Afficher chaque Lca de la table de hachage
		for I in Indices loop
			Put(I, 1);
			Put(" ");
			Afficher_Debug_Interne(Th(I));
		end loop;

	end Afficher_Debug;


	function Est_Vide (Th : T_TH) return Boolean is
		Lca_Vide: Boolean := True;
		I: Integer := 0;
	begin

		-- Parcourir toutes les LCA de la table de hachage jusqu'a en trouver une vide
		while I<Nb_Valeurs_Hachage and then Lca_Vide loop
			Lca_Vide := Est_Vide(Th(I));
			I := I+1;
		end loop;

		-- Toutes les LCA de la table de hachage sont vides
		return Lca_Vide;
	
	end Est_Vide;


	function Taille (Th : in T_TH) return Integer is

		Somme: Integer := 0; -- On y ajoute le nombre d'elements de chaque LCA

	begin
		
		-- Recuperer et somme le nombre d'elements dans chaque LCA de la table de hachage
		for I in Indices loop
			Somme := Somme + Taille(Th(I));
		end loop;

		return Somme;
			
	end Taille;


	procedure Enregistrer (Th : in out T_TH ; Cle : in T_Cle ; Valeur : in T_Valeur) is
	begin
		
		Enregistrer(Th(Hacher(Cle) mod Nb_Valeurs_Hachage), Cle, Valeur);

	end Enregistrer;


	function Cle_Presente (Th : in T_TH ; Cle : in T_Cle) return Boolean is
	begin

		return Cle_Presente(Th(Hacher(Cle) mod Nb_Valeurs_Hachage), Cle);

	end Cle_Presente;


	function La_Valeur (Th : in T_TH ; Cle : in T_Cle) return T_Valeur is
	begin
		
		return La_Valeur(Th(Hacher(Cle) mod Nb_Valeurs_Hachage), Cle);

	end La_Valeur;


	procedure Supprimer (Th : in out T_TH ; Cle : in T_Cle) is
	begin

		Supprimer(Th(Hacher(Cle) mod Nb_Valeurs_Hachage), Cle);
		
	end Supprimer;


	procedure Pour_Chaque (Th : in T_TH) is
		procedure Pour_Chaque_Interne is
			new LCA_Interne.Pour_Chaque(Traiter => Traiter);

	begin

		for I in Indices loop
			Pour_Chaque_Interne(Th(I));
		end loop;
		
	end Pour_Chaque;


end TH;
