with Ada.Text_IO;          use Ada.Text_IO;
with Ada.Integer_Text_IO;  use Ada.Integer_Text_IO;

-- Afficher le nombre de jours d'un mois pour une année donnée.
procedure Nb_Jours_Mois is

    -- Calcule le nombre de jours d'un mois
    -- Parametres :
    --     Mois : in Entier -- numero du mois (1..12)
    -- Retour : Entier -- nombre de jours dans le mois Mois
    -- Necessite : 1 <= Mois <= 12
    -- Assure :
    --     Calculer_Jours_Dans_Mois'Result dans (28 30 31)
    --     Retourne le bon nombre de jours
    -- Exemples :
    --     Calculer_Jours_Dans_Mois(1) = 31
    --     Calculer_Jours_Dans_Mois(2) = 28
    --     Calculer_Jours_Dans_Mois(8) = 31
    --     Calculer_Jours_Dans_Mois(11) = 30
    function Calculer_Jours_Dans_Mois (Mois: in Integer) return Integer with
            Pre => 1<=Mois and Mois<=12
    is
    begin
        case Mois is
            when 1|3|5|7|8|10|12 => return 31;
            when 4|6|9|11 => return 30;
            when 2 => return 28;
            when others => return 0;
        end case;
    end Calculer_Jours_Dans_Mois;

    -- Augmente la date d'un jour
    -- Parametres :
    --     Jour: in Entier -- numero du jour dans le mois (1..31)
    --     Mois: in Entier -- numero du mois (1..12)
    --     Annee: in Entier
    -- Necessite :
    --     1 <= Mois <= 12
    --     Jour <= Calculer_Jours_Dans_Mois(Mois)
    --     Annee /= 0

begin
    pragma Assert(31=Calculer_Jours_Dans_Mois(1));
    pragma Assert(28=Calculer_Jours_Dans_Mois(2));
    pragma Assert(31=Calculer_Jours_Dans_Mois(8));
    pragma Assert(30=Calculer_Jours_Dans_Mois(11));
end Nb_Jours_Mois;
