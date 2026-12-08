with Ada.Text_IO;          use Ada.Text_IO;
with Ada.Float_Text_IO;	   use Ada.Float_Text_IO;
with Ada.Integer_Text_IO;	use Ada.Integer_Text_IO;

procedure Puissance is

	Puissance: Integer; -- Puissance a appliquer au nombre
	Nombre: Float; -- Nombre dont il faudra calculer la puissance
	Resultat: Float := 1.0;

begin
	-- Lecture du nombre dont on doit calculer la puissance
	Put ("Nombre : ");
	Get (Nombre);
	Skip_Line;

	-- Lecture de la puissance a appliquer au nombre
	-- On ne doit pas pouvoir prendre une puissance negative de 0
	-- On fixe 0^0=1
	loop
		Put ("Puissance : ");
		Get (Puissance);
		Skip_Line;
	exit when Nombre/=0.0 or (Nombre=0.0 and Puissance>=0);
	end loop;



	-- Calcul de la puissance du nombre
	
	-- La puissance est positive
	-- On multiple Puissance fois 1 par le nombre
	-- Si Puissance=0, la boucle ne sera pas lancee et on aura bien Resultat=1
	if Puissance >= 0 then
		for I in 1..Puissance loop
			Resultat := Resultat*Nombre;
		end loop;
	
	-- La puissance est negative
	-- On divise (-Puissance) fois 1 par le nombre
	-- Si Puissance=0, la boucle ne sera pas lancee et on aura bien Resultat=1
	else
		for I in Puissance..-1 loop
			Resultat := Resultat/Nombre;
		end loop;
	end if;



	-- Affichage du resultat
	Put(Nombre);
	Put("^");
	Put(Puissance, 2);
	Put(" = ");
	Put(Resultat);
	New_Line;
	

end Puissance;
