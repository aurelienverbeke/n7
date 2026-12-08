with LCA;

-- Définition de structures de données associatives sous forme d'une table de hachage (TH).
generic
	type T_Cle is private;
	type T_Valeur is private;
	Nb_Valeurs_Hachage: Integer;
	with function Hacher(Cle: in T_Cle) return Integer;

package TH is

	type T_TH is limited private;

	--package LCA_Interne is private;

	-- Initialiser une Th. La Th est vide.
	procedure Initialiser(Th: out T_TH) with
		Post => Est_Vide (Th);


	-- Détruire une Th.  Elle ne devra plus être utilisée.
	procedure Detruire (Th : in out T_TH);


	-- Est-ce qu'une Th est vide ?
	function Est_Vide (Th : in T_TH) return Boolean;


	-- Obtenir le nombre d'éléments d'une Th. 
	function Taille (Th : in T_TH) return Integer with
		Post => Taille'Result >= 0
			and (Taille'Result = 0) = Est_Vide (Th);


	-- Enregistrer une valeur associée à une Clé dans une Th.
	-- Si la clé est déjà présente dans la Th, sa valeur est changée.
	procedure Enregistrer (Th : in out T_TH ; Cle : in T_Cle ; Valeur : in T_Valeur) with
		Post => Cle_Presente (Th, Cle) and (La_Valeur (Th, Cle) = Valeur)   -- valeur insérée
				and (not (Cle_Presente (Th, Cle)'Old) or Taille (Th) = Taille (Th)'Old)
				and (Cle_Presente (Th, Cle)'Old or Taille (Th) = Taille (Th)'Old + 1);

	-- Supprimer la valeur associée à une Clé dans une Th.
	-- Exception : Cle_Absente_Exception si Clé n'est pas utilisée dans la Th
	procedure Supprimer (Th : in out T_TH ; Cle : in T_Cle) with
		Post =>  Taille (Th) = Taille (Th)'Old - 1 -- un élément de moins
			and not Cle_Presente (Th, Cle);         -- la clé a été supprimée


	-- Savoir si une Clé est présente dans une Th.
	function Cle_Presente (Th : in T_TH ; Cle : in T_Cle) return Boolean;


	-- Obtenir la valeur associée à une Cle dans la Th.
	-- Exception : Cle_Absente_Exception si Clé n'est pas utilisée dans l'Th
	function La_Valeur (Th : in T_TH ; Cle : in T_Cle) return T_Valeur;


	-- Appliquer un traitement (Traiter) pour chaque couple d'une Th.
	generic
		with procedure Traiter (Cle : in T_Cle; Valeur: in T_Valeur);
	procedure Pour_Chaque (Th : in T_TH);


	-- Afficher la Th en révélant sa structure interne.
	-- Voici un exemple d'affichage.
	-- 0 -->["vingt-et-un" : 21]--E
	-- 1 --E
	-- 2 -->["un" : 1]--E
	-- 3 --E
	-- 4 -->["deux" : 2]-->["cinq" : 5]--E
	-- 5 -->["trois" : 3]--E
	-- 6 -->["quatre" : 4]--E
	-- 7 --E
	-- 8 --E
	-- 9 --E
	-- 10 -->["quatre-vingt-dix-neuf" : 99]--E
	generic
		with procedure Afficher_Cle (Cle : in T_Cle);
		with procedure Afficher_Donnee (Valeur : in T_Valeur);
	procedure Afficher_Debug (Th : in T_TH);


private
	
	package LCA_Interne is
		new LCA(T_Cle => T_Cle, T_Valeur => T_Valeur);
	use LCA_Interne;

	subtype Indices is Integer range 0..Nb_Valeurs_Hachage-1;

	type T_TH is array (Indices) of T_LCA;

end TH;
