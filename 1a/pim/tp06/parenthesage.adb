with Piles;
with Ada.Text_IO; use Ada.Text_IO;
with Ada.Integer_Text_IO; use Ada.Integer_Text_IO;


procedure Parenthesage is


	-- L'indice dans la chaîne Meule de l'élément Aiguille.
	-- Si l'Aiguille n'est pas dans la Meule, on retourne Meule'Last + 1.
	Function Index (Meule : in String; Aiguille: Character) return Integer with
		Post => Meule'First <= Index'Result and then Index'Result <= Meule'Last + 1
			and then (Index'Result > Meule'Last or else Meule (Index'Result) = Aiguille)
	is
		Indice: Integer := Meule'First;
	begin
		while Indice <= Meule'Last and then Meule(Indice) /= Aiguille loop
			Indice := Indice + 1;
		end loop;

		return Indice;
	end Index;


	-- Programme de test de Index.
	procedure Tester_Index is
		ABCDEF : constant String := "abcdef";
	begin
		pragma Assert (1 = Index (ABCDEF, 'a'));
		pragma Assert (3 = Index (ABCDEF, 'c'));
		pragma Assert (6 = Index (ABCDEF, 'f'));
		pragma Assert (7 = Index (ABCDEF, 'z'));
		pragma Assert (4 = Index (ABCDEF (1..3), 'z'));
		pragma Assert (3 = Index (ABCDEF (3..5), 'c'));
		pragma Assert (5 = Index (ABCDEF (3..5), 'e'));
		pragma Assert (6 = Index (ABCDEF (3..5), 'a'));
		pragma Assert (6 = Index (ABCDEF (3..5), 'g'));
	end;


	-- Vérifier les bon parenthésage d'une Chaîne (D).  Le sous-programme
	-- indique si le parenthésage est bon ou non (Correct : R) et dans le cas
	-- où il n'est pas correct, l'indice (Indice_Erreur : R) du symbole qui
	-- n'est pas appairé (symbole ouvrant ou fermant).
	--
	-- Exemples
	--   "[({})]"  -> Correct
	--   "]"	   -> Non Correct et Indice_Erreur = 1
	--   "((()"	-> Non Correct et Indice_Erreur = 2
	--
	procedure Verifier_Parenthesage (Chaine: in String ; Correct : out Boolean ; Indice_Erreur : out Integer) is
		Ouvrants : Constant String := "([{";
		Fermants : Constant String := ")]}";

		package Pile_Entiers is new Piles(Capacite => Chaine'Length, T_Element => Integer);
		use Pile_Entiers;
		package Pile_Caracteres is new Piles(Capacite => Chaine'Length, T_Element => Character);
		use Pile_Caracteres;

		Pile_Ouvrants: Pile_Caracteres.T_Pile;
		Pile_Indices: Pile_Entiers.T_Pile;

		Indice: Integer := Chaine'First;
		Indice_Dans_Fermants: Integer;

		Erreur: Boolean := false;
	begin
		Initialiser(Pile_Ouvrants);
		Initialiser(Pile_Indices);
		
		loop
			if Index(Ouvrants, Chaine(Indice)) /= Ouvrants'Last+1 then
				-- On a un caractere ouvrant
				Empiler(Pile_Ouvrants, Chaine(Indice));
				Empiler(Pile_Indices, Indice);
			
			else
				Indice_Dans_Fermants := Index(Fermants, Chaine(Indice));
				
				if Indice_Dans_Fermants /= Fermants'Last+1 then
					-- On a un caractere fermant
					if not Est_Vide(Pile_Ouvrants) and then Sommet(Pile_Ouvrants) = Ouvrants(Indice_Dans_Fermants - Fermants'First + Ouvrants'First) then
						-- Le caractere fermant correspond a un caractere ouvrant
						Depiler(Pile_Ouvrants);
						Depiler(Pile_Indices);
					else
						-- Le caractere fermant ne correspond pas a un caractere ouvrant
						Erreur := true;
						Indice_Erreur := Indice;
					end if;
				
				end if;

			end if;

			Indice := Indice + 1;
		exit when Erreur or Indice = Chaine'Last+1;
		end loop;

		if not Est_Vide(Pile_Ouvrants) and Indice = Chaine'Last+1 then
			Erreur := true;
			Indice_Erreur := Sommet(Pile_Indices);
		end if;

		if Erreur then
			Correct := false;
		else
			Correct := true;
		end if;


	end Verifier_Parenthesage;


	-- Programme de test de Verifier_Parenthesage
	procedure Tester_Verifier_Parenthesage is
		Exemple1 : constant String(1..2) :=  "{}";
		Exemple2 : constant String(11..18) :=  "]{[(X)]}";

		Indice : Integer;   -- Résultat de ... XXX
		Correct : Boolean;
	begin
		Verifier_Parenthesage ("(a < b)", Correct, Indice);
		pragma Assert (Correct);

		Verifier_Parenthesage ("([{a}])", Correct, Indice);
		pragma Assert (Correct);

		Verifier_Parenthesage ("(][{a}])", Correct, Indice);
		pragma Assert (not Correct);
		pragma Assert (Indice = 2);

		Verifier_Parenthesage ("]([{a}])", Correct, Indice);
		pragma Assert (not Correct);
		pragma Assert (Indice = 1);

		Verifier_Parenthesage ("([{}])}", Correct, Indice);
		pragma Assert (not Correct);
		pragma Assert (Indice = 7);

		Verifier_Parenthesage ("([{", Correct, Indice);
		pragma Assert (not Correct);
		pragma Assert (Indice = 3);

		Verifier_Parenthesage ("([{}]", Correct, Indice);
		pragma Assert (not Correct);
		pragma Assert (Indice = 1);

		Verifier_Parenthesage ("", Correct, Indice);
		pragma Assert (Correct);

		Verifier_Parenthesage (Exemple1, Correct, Indice);
		pragma Assert (Correct);

		Verifier_Parenthesage (Exemple2, Correct, Indice);
		pragma Assert (not Correct);
		pragma Assert (Indice = 11);

		Verifier_Parenthesage (Exemple2(12..18), Correct, Indice);
		pragma Assert (Correct);

		Verifier_Parenthesage (Exemple2(12..15), Correct, Indice);
		pragma Assert (not Correct);
		pragma Assert (Indice = 14);
	end Tester_Verifier_Parenthesage;

begin
	Tester_Index;
	Tester_Verifier_Parenthesage;
end Parenthesage;
