with Interfaces;	use Interfaces;



-- Types et fonctions de representation generale d'un arbre de Huffman
package P_Arbre_Huffman is
	type T_Arbre_Huffman is private;

	
	
	Erreur_Fils_Occupe : Exception; -- Le fils cible du noeud existe deja
	Erreur_Fils_Inexistant : Exception; -- Le fils cible du noeud n'existe pas
	Erreur_Parent_Inexistant : Exception; -- Le parent du noeud n'existe pas

	
	
	-- Cree la racine de l'arbre
	--
	-- Parametres :
	-- - Arbre : Pointeur vers la racine de l'arbre cree
	procedure Initialiser (Arbre : out T_Arbre_Huffman);

	-- Supprime l'arbre
	--
	-- Parametres :
	-- - Arbre : Pointeur vers l'arbre a detruire
	procedure Detruire (Arbre : in out T_Arbre_Huffman);


	
	

	-- Cree un fils gauche (resp. droit) a un noeud
	--
	-- Parametres :
	-- - Arbre : Pointeur vers le noeud a traiter
	procedure Creer_Fils_Gauche (Arbre : in T_Arbre_Huffman);
	procedure Creer_Fils_Droit (Arbre : in T_Arbre_Huffman);

	
	
	
	
	-- Descend vers le fils gauche (resp. droit) d'un noeud
	--
	-- Parametres :
	-- - Arbre : Pointeur vers le noeud de base
	procedure Descendre_Fils_Gauche (Arbre : in out T_Arbre_Huffman);
	procedure Descendre_Fils_Droit (Arbre : in out T_Arbre_Huffman);

	
	
	
	
	-- Attribue un sous arbre comme fils gauche (resp. droit) a un noeud
	-- Il est necessaire que la place pour un fils gauche (resp. droit) soit libre
	-- 
	-- Parametres :
	-- - Arbre : Noeud sur lequel ajouter l'arbre
	procedure Set_Fils_Gauche (Arbre : in T_Arbre_Huffman ; Nouveau_Fils_Gauche : in T_Arbre_Huffman);
	procedure Set_Fils_Droit (Arbre : in T_Arbre_Huffman ; Nouveau_Fils_Droit : in T_Arbre_Huffman);





	-- Donne le fils gauche (resp. droit) d'un noeud
	-- 
	-- Parametres :
	-- - Arbre : Noeud a partir duquel recuperer le fils
	function Get_Fils_Droit (Arbre : in T_Arbre_Huffman) return T_Arbre_Huffman;
	function Get_Fils_Gauche (Arbre : in T_Arbre_Huffman) return T_Arbre_Huffman;
	
	
	
	
	
	-- Pointer sur le noeud parent du noeud fourni
	--
	-- Parametres :
	-- - Arbre : noeud initial a partir duquel remonter
	procedure Remonter_Parent (Arbre : in out T_Arbre_Huffman);
	
	
	
	
	-- Attribuer une valeur à un noeud
	-- 
	-- Parametres :
	-- - Arbre : Noeud a traiter
	procedure Set_Valeur (Arbre : in T_Arbre_Huffman ; Valeur : in Integer_16);
	-- Recuperer la valeur d'un noeud
	-- 
	-- Parametres :
	-- - Arbre : Noeud a traiter
	function Get_Valeur (Arbre : in T_Arbre_Huffman) return Integer_16;
	
	
	
	
	-- Attribuer un poids à un noeud
	-- 
	-- Parametres :
	-- - Arbre : Noeud a traiter
	procedure Set_Poids (Arbre : in T_Arbre_Huffman ; Poids : in Unsigned_32);
	-- Recuperer le poids d'un noeud
	-- 
	-- Parametres :
	-- - Arbre : Noeud a traiter
	function Get_Poids (Arbre : in T_Arbre_Huffman) return Unsigned_32;
	
	
	
	
	-- Dire si le noeud est une feuille
	-- 
	-- Parametres :
	-- - Arbre : Noeud a traiter
	function Est_Feuille (Arbre : in T_Arbre_Huffman) return Boolean;

	-- Dire si le noeud a son fils gauche libre
	-- 
	-- Parametres :
	-- - Arbre : Noeud a traiter
	function Est_Fils_Gauche_Libre (Arbre : in T_Arbre_Huffman) return Boolean;

	-- Dire si le noeud a son fils droit libre
	-- 
	-- Parametres :
	-- - Arbre : Noeud a traiter
	function Est_Fils_Droit_Libre (Arbre : in T_Arbre_Huffman) return Boolean;
	
	
	
	
	-- Afficher l'arbre
	-- 
	-- Parametres :
	-- - Arbre : Arbre a afficher
	--
	-- Parametres de genericite :
	-- - Afficher_Valeur : methode affichant la propriete Valeur du noeud (qui peut representer un entier, un caractere...)
	generic
		with procedure Afficher_Valeur (Valeur : in Unsigned_8);
	procedure Afficher (Arbre : in T_Arbre_Huffman ; Afficher_Poids : in Boolean);

private
	-- Represente un noeud
	type T_Noeud is record
		Valeur : Integer_16;
		Poids : Unsigned_32;
		Parent : T_Arbre_Huffman;
		Fils_Gauche : T_Arbre_Huffman;
		Fils_Droit : T_Arbre_Huffman;
	end record;

	-- Pointeur sur noeud
	type T_Arbre_Huffman is access T_Noeud;

end P_Arbre_Huffman;
