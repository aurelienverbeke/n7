with Ada.Text_IO;		use Ada.Text_IO;
with Ada.Integer_Text_IO;	use Ada.Integer_Text_IO;

-- Auteur: 
-- Gérer un stock de matériel informatique.
--
package body Stocks_Materiel is

	-- Donner l'indice du materiel correspondant au numero de serie fourni
        --
        -- Paramètres
        --      Stock : le stock dans lequel chercher
        --      Numero_Serie : le numero de serie a chercher
        --
        -- Retour
        --      L'indice du numero de serie s'il existe
        --      -1 sinon
	function Indice_Numero_Serie (Stock: in T_Stock ; Numero_Serie: in Integer) return Integer is
		Indice: Integer := 1;
	begin
		while Stock.Materiels(Indice).Numero_Serie /= Numero_Serie and Indice <= Nb_Materiels(Stock) loop
			Indice := Indice + 1;
		end loop;
		-- Indice contient l'indice du materiel correspondant a Numero_Serie dans Stock
		-- Si Indice > Nb_Materiels(Stock), le materiel n'existe donc pas

		if Indice <= Nb_Materiels(Stock) then
			return Indice; -- On a trouve le materiel
		else
			return -1; -- On n'a pas trouve le materiel
		end if;
	end;
	
procedure Creer (Stock : out T_Stock) is
	begin
		Stock.Nombre_Materiels := 0;
	end Creer;



	function Nb_Materiels (Stock: in T_Stock) return Integer is
	begin
		return Stock.Nombre_Materiels;
	end;



	procedure Enregistrer (
			Stock: in out T_Stock;
			Numero_Serie: in Integer;
			Nature: in T_Nature;
			Annee_Achat: in	Integer
		) is
	begin
		-- Ajouter le nouveau materiel
		Stock.Materiels(Stock.Nombre_Materiels+1).Numero_Serie := Numero_Serie;
		Stock.Materiels(Stock.Nombre_Materiels+1).Nature := Nature;
		Stock.Materiels(Stock.Nombre_Materiels+1).Annee_Achat := Annee_Achat;
		Stock.Materiels(Stock.Nombre_Materiels+1).Fonctionne := true;
		
		-- Incrementer le nombre d'elements de 1
		Stock.Nombre_Materiels := Stock.Nombre_Materiels + 1;
	end;



	function Numero_Serie_Existe (Stock: in T_Stock ; Numero_Serie: in Integer) return Boolean is
	begin
		return Indice_Numero_Serie(Stock, Numero_Serie) >= 1;
	end;



	procedure MAJ_Etat (Stock: in out T_Stock ; Numero_Serie: in Integer ; Fonctionne: in Boolean) is
	begin
		Stock.Materiels(Indice_Numero_Serie(Stock, Numero_Serie)).Fonctionne := Fonctionne;
	end;

end Stocks_Materiel;
