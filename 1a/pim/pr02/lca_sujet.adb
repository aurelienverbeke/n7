with Ada.Text_IO;			use Ada.Text_IO;
with Ada.Integer_Text_IO;		use Ada.Integer_Text_IO;
with LCA;
with Ada.Strings.Unbounded;		use Ada.Strings.Unbounded;
with Ada.Text_IO.Unbounded_IO;		use Ada.Text_IO.Unbounded_IO;



procedure LCA_Sujet is

	package LCA_Str_Int is
		new LCA(T_Cle => Unbounded_String, T_Valeur => Integer);
	use LCA_Str_Int;

	procedure Afficher_Str(Valeur: Unbounded_String) is
	begin
		Put(Valeur);
	end;

	procedure Afficher_Int(Valeur: Integer) is
	begin
		Put(Valeur, 1);
	end;

	procedure Afficher_Debug_Str_Int is
		new LCA_Str_Int.Afficher_Debug(Afficher_Cle => Afficher_Str, Afficher_Donnee => Afficher_Int);

	Liste: T_LCA;

begin

	Initialiser(Liste);
	Enregistrer(Liste, To_Unbounded_String("un"), 1);
	Enregistrer(Liste, To_Unbounded_String("deux"), 2);
	Afficher_Debug_Str_Int(Liste);
	Detruire(Liste);

end LCA_Sujet;
