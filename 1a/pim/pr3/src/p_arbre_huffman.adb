with Ada.Unchecked_Deallocation;
with Ada.Text_IO;			use Ada.Text_IO;



package body P_Arbre_Huffman is
	
	package Unsigned_32_Text_IO is new Ada.Text_IO.Modular_IO(Unsigned_32);
	use Unsigned_32_Text_IO;
	
	
	
	procedure Free is new Ada.Unchecked_Deallocation(Object => T_Noeud, Name => T_Arbre_Huffman);

	


	
	procedure Initialiser (Arbre : out T_Arbre_Huffman) is
	begin
		Arbre := new T_Noeud'(0, 0, Null, Null, Null);
	end Initialiser;

	


	
	procedure Detruire (Arbre : in out T_Arbre_Huffman) is
	begin
		if Arbre /= Null then
			Detruire(Arbre.all.Fils_Gauche);
			Detruire(Arbre.all.Fils_Droit);
			Free(Arbre);
		end if;
	end Detruire;





	procedure Creer_Fils_Gauche (Arbre : in T_Arbre_Huffman) is
	begin
		if Arbre.all.Fils_Gauche /= Null then
			raise Erreur_Fils_Occupe;
		end if;

		Arbre.all.Fils_Gauche := new T_Noeud'(0, 0, Arbre, Null, Null);
	end Creer_Fils_Gauche;



	procedure Creer_Fils_Droit (Arbre : in T_Arbre_Huffman) is
	begin
		if Arbre.all.Fils_Droit /= Null then
			raise Erreur_Fils_Occupe;
		end if;

		Arbre.all.Fils_Droit := new T_Noeud'(0, 0, Arbre, Null, Null);
	end Creer_Fils_Droit;





	procedure Descendre_Fils_Gauche (Arbre : in out T_Arbre_Huffman) is
	begin
		if Arbre.all.Fils_Gauche = Null then
			raise Erreur_Fils_Inexistant;
		end if;

		Arbre := Arbre.all.Fils_Gauche;
	end Descendre_Fils_Gauche;



	procedure Descendre_Fils_Droit (Arbre : in out T_Arbre_Huffman) is
	begin
		if Arbre.all.Fils_Droit = Null then
			raise Erreur_Fils_Inexistant;
		end if;

		Arbre := Arbre.all.Fils_Droit;
	end Descendre_Fils_Droit;





	procedure Set_Fils_Gauche (Arbre : in T_Arbre_Huffman ; Nouveau_Fils_Gauche : in T_Arbre_Huffman) is
	begin
		if Arbre.all.Fils_Gauche /= Null then
			raise Erreur_Fils_Occupe;
		end if;

		Arbre.all.Fils_Gauche := Nouveau_Fils_Gauche;

		Nouveau_Fils_Gauche.all.Parent := Arbre;
	end Set_Fils_Gauche;



	procedure Set_Fils_Droit (Arbre : in T_Arbre_Huffman ; Nouveau_Fils_Droit : in T_Arbre_Huffman) is
	begin
		if Arbre.all.Fils_Droit /= Null then
			raise Erreur_Fils_Occupe;
		end if;

		Arbre.all.Fils_Droit := Nouveau_Fils_Droit;

		Nouveau_Fils_Droit.all.Parent := Arbre;
	end Set_Fils_Droit;





	function Get_Fils_Gauche (Arbre : in T_Arbre_Huffman) return T_Arbre_Huffman is
	begin
		if Est_Feuille(Arbre) then
			raise Erreur_Fils_Inexistant;
		end if;

		return Arbre.all.Fils_Gauche;
	end Get_Fils_Gauche;



	function Get_Fils_Droit (Arbre : in T_Arbre_Huffman) return T_Arbre_Huffman is
	begin
		if Est_Feuille(Arbre) then
			raise Erreur_Fils_Inexistant;
		end if;

		return Arbre.all.Fils_Droit;
	end Get_Fils_Droit;





	procedure Remonter_Parent (Arbre : in out T_Arbre_Huffman) is
	begin
		if Arbre.all.Parent = Null then
			raise Erreur_Parent_Inexistant;
		end if;

		Arbre := Arbre.all.Parent;
	end Remonter_Parent;





	procedure Set_Valeur (Arbre : in T_Arbre_Huffman ; Valeur : in Integer_16) is
	begin
		if Valeur < -1 then
			Put_Line("La valeur doit etre superieure ou egale a -1");
			raise Constraint_Error;
		end if;

		Arbre.all.Valeur := Valeur;
	end Set_Valeur;

	function Get_Valeur (Arbre : in T_Arbre_Huffman) return Integer_16 is
	begin
		return Arbre.all.Valeur;
	end Get_Valeur;





	procedure Set_Poids (Arbre : in T_Arbre_Huffman ; Poids : in Unsigned_32) is
	begin
		Arbre.all.Poids := Poids;
	end Set_Poids;

	function Get_Poids (Arbre : in T_Arbre_Huffman) return Unsigned_32 is
	begin
		return Arbre.all.Poids;
	end Get_Poids;





	function Est_Feuille (Arbre : in T_Arbre_Huffman) return Boolean is
	begin
		return Arbre.all.Fils_Gauche = Null and then Arbre.all.Fils_Droit = Null;
	end Est_Feuille;



	function Est_Fils_Gauche_Libre (Arbre : in T_Arbre_Huffman) return Boolean is
	begin
		return Arbre.all.Fils_Gauche = Null;
	end Est_Fils_Gauche_Libre;



	function Est_Fils_Droit_Libre (Arbre : in T_Arbre_Huffman) return Boolean is
	begin
		return Arbre.all.Fils_Droit = Null;
	end Est_Fils_Droit_Libre;





	procedure Afficher (Arbre : in T_Arbre_Huffman ; Afficher_Poids : in Boolean) is
		procedure Afficher_Recursif(Arbre : in T_Arbre_Huffman ; Prefixe : in String ; Afficher_Poids : in Boolean) is
		begin
			if Afficher_Poids then
				Put("(");
				Put(Arbre.all.Poids, 1);
				Put(")");
			end if;
			
			if Est_Feuille(Arbre) then
				if Arbre.all.Valeur = -1 then
					Put(" '\$'");
				else
					Put(" ");
					Afficher_Valeur(Unsigned_8(Arbre.all.Valeur));
				end if;
			else
				if Arbre.all.Fils_Gauche /= Null then
					New_Line;
					
					Put(Prefixe & "\--0--");
					Afficher_Recursif(Arbre.all.Fils_Gauche, Prefixe&"|      ", Afficher_Poids);
				end if;

				if Arbre.all.Fils_Droit /= Null then
					New_Line;
					
					Put(Prefixe & "\--1--");
					Afficher_Recursif(Arbre.all.Fils_Droit, Prefixe&"       ", Afficher_Poids);
				end if;
			end if;

		end Afficher_Recursif;
	begin
		Afficher_Recursif(Arbre, " ", Afficher_Poids);
	end Afficher;
	
end P_Arbre_Huffman;
