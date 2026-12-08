with Ada.Text_IO;		use Ada.Text_IO;
with Ada.Strings.Unbounded;	use Ada.Strings.Unbounded;
with Utils;			use Utils;

procedure Test_Utils_Lancements_Multiples is

	-- Test de Lire_Arguments
	procedure Test_Lire_Arguments is
		Mode : T_Mode_Affichage;
		Nom_Fichier : Unbounded_String;
	begin
		Lire_Arguments(Mode, Nom_Fichier);
		Put(T_Mode_Affichage'Image(Mode));
		Put(" ");
		Put(To_String(Nom_Fichier));
	exception
		when Erreur_Arguments_Manquants => Put("Arguments manquants");
	end Test_Lire_Arguments;

begin
	
	-- Appeler les procédures de test
	Test_Lire_Arguments;

end Test_Utils_Lancements_Multiples;
