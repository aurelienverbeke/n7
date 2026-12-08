with Ada.Text_IO;          use Ada.Text_IO;
with Ada.Float_Text_IO;	   use Ada.Float_Text_IO;

procedure Newton is

	Precision: Float; -- Precision de l'approximation
	Nombre: Float; -- Nombre dont il faudra trouver la racine carree
	Terme: Float := 1.0; -- a_k+1
	Terme_Precedent: Float; -- a_k

begin
	-- Lecture du nombre dont on doit trouver la racine
	Put ("Nombre : ");
	Get (Nombre);
	Skip_Line;

	-- Lecture de la precision de determination de la racine
	Put ("Precision : ");
	Get (Precision);
	Skip_Line;



	-- Calcul de la racine carree
	loop
		Terme_Precedent := Terme;
		Terme := (Terme_Precedent + Nombre/Terme_Precedent) / 2.0;
	-- exit when abs(Terme - Terme_Precedent) <= Precision;
	exit when abs(Terme*Terme - Nombre) <= Precision;
	end loop;



	-- Affichage du resultat
	Put("Racine de ");
	Put(Nombre);
	Put(" = ");
	Put(Terme);
	New_Line;
	

end Newton;
