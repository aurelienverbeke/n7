with P_Arbre_Huffman; 	use P_Arbre_Huffman;
with Ada.Text_IO;	use Ada.Text_IO;
with Interfaces;	use Interfaces;
with Utils;		use Utils;



procedure Test_Arbre_Huffman is
	
	Arbre : T_Arbre_Huffman;
	Arbre_Bis : T_Arbre_Huffman;

begin
	Initialiser(Arbre);
	
	Creer_Fils_Gauche(Arbre);
	Creer_Fils_Droit(Arbre);
	
	Descendre_Fils_Droit(Arbre);
	
	Set_Valeur(Arbre, 12);
	Set_Poids(Arbre, 13);
	
	pragma assert(Get_Valeur(Arbre)=12);
	pragma assert(Get_Poids(Arbre)=13);
	
	Creer_Fils_Gauche(Arbre);
	Creer_Fils_Droit(Arbre);
	
	Descendre_Fils_Droit(Arbre);
	
	Set_Valeur(Arbre, 36);
	Set_Poids(Arbre, 50);
	
	pragma assert(Get_Valeur(Arbre)=36);
	pragma assert(Get_Poids(Arbre)=50);
	pragma assert(Est_Feuille(Arbre));
	
	Remonter_Parent(Arbre);
	Remonter_Parent(Arbre);
	pragma assert(not Est_Feuille(Arbre));

	Descendre_Fils_Gauche(Arbre);
	pragma assert(Est_Feuille(Arbre));

	Initialiser(Arbre_Bis);
	Set_Valeur(Arbre_Bis, -1);
	Set_Fils_Gauche(Arbre, Arbre_Bis);
	pragma assert(not Est_Feuille(Arbre));
	pragma assert(Est_Fils_Droit_Libre(Arbre));
	pragma assert(not Est_Fils_Gauche_Libre(Arbre));
	
	Remonter_Parent(Arbre);

	Afficher_Caracteres(Arbre, True);

	Arbre_Bis := Get_Fils_Droit(Arbre);

	New_Line;
	Afficher_Caracteres(Arbre_Bis, False);
	
	Detruire(Arbre);

end Test_Arbre_Huffman;
