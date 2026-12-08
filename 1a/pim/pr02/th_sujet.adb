with Ada.Text_IO;			use Ada.Text_IO;
with Ada.Integer_Text_IO;		use Ada.Integer_Text_IO;
with TH;
with Ada.Strings.Unbounded;		use Ada.Strings.Unbounded;
with Ada.Text_IO.Unbounded_IO;		use Ada.Text_IO.Unbounded_IO;



procedure TH_Sujet is

	Nb_Valeurs_Hachage: constant Integer := 11;

	package TH_Str_Int is
		new TH(T_Cle => Unbounded_String, T_Valeur => Integer, Nb_Valeurs_Hachage => Nb_Valeurs_Hachage, Hacher => Length);
	use TH_Str_Int;

	procedure Afficher_Str(Valeur: Unbounded_String) is
	begin
		Put(Valeur);
	end;

	procedure Afficher_Int(Valeur: Integer) is
	begin
		Put(Valeur, 1);
	end;

	procedure Afficher_Debug_Str_Int is
		new TH_Str_Int.Afficher_Debug(Afficher_Cle => Afficher_Str, Afficher_Donnee => Afficher_Int);

	Liste: T_TH;

begin

	Initialiser(Liste);
	Enregistrer(Liste, To_Unbounded_String("un"), 1);
	Enregistrer(Liste, To_Unbounded_String("deux"), 2);
	Enregistrer(Liste, To_Unbounded_String("trois"), 3);
	Enregistrer(Liste, To_Unbounded_String("quatre"), 4);
	Enregistrer(Liste, To_Unbounded_String("cinq"), 5);
	Enregistrer(Liste, To_Unbounded_String("quatre-vingt-dix-neuf"), 99);
	Enregistrer(Liste, To_Unbounded_String("vingt-et-un"), 21);
	Afficher_Debug_Str_Int(Liste);
	Detruire(Liste);

end TH_Sujet;
