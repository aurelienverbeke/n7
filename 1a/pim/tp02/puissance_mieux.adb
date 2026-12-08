with Ada.Text_IO;          use Ada.Text_IO;
with Ada.Float_Text_IO;	   use Ada.Float_Text_IO;
with Ada.Integer_Text_IO;	use Ada.Integer_Text_IO;

procedure Puissance_Mieux is

	Puissance: Integer; -- Puissance a appliquer au nombre
	Nombre: Float; -- Nombre dont il faudra calculer la puissance
	Nombre_Carre: Float; -- Nombre dont il faudra calculer la puissance, mis au carre
	Resultat: Float := 1.0;

begin
	-- Lecture du nombre dont on doit calculer la puissance
	Put ("Nombre : ");
	Get (Nombre);
	Skip_Line;

	-- Lecture de la puissance a appliquer au nombre
	Put ("Puissance positive : ");
	Get (Puissance);
	Skip_Line;



	-- Calcul de la puissance du nombre
	-- Si Puissance=0, on ne fait rien et on aura bien Resultat=1
	if Puissance = 1 then
		-- Un nombre a la puissance 1 est le nombre lui-meme
		Resultat := Nombre;
	elsif Puissance >= 2 then
		-- On applique la methode enoncee
		Nombre_Carre := Nombre*Nombre;
		for I in 1..(Puissance/2) loop
			Resultat := Resultat*Nombre_Carre;
		end loop;
		-- Dans le cas d'une puissance impaire, il manque une multiplication
		if (Puissance mod 2) /= 0 then
			Resultat := Resultat*Nombre;
		end if;
	end if;



	-- Affichage du resultat
	Put(Nombre);
	Put("^");
	Put(Puissance, 2);
	Put(" = ");
	Put(Resultat);
	New_Line;

end Puissance_Mieux;
