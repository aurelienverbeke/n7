public class EnsembleChaine implements Ensemble{
	private Cellule cellules;



	@Override
	public int cardinal() {
		Cellule curseur = cellules;
		int nb = 0;

		while (curseur != null) {
			curseur = curseur.suivant;
			nb++;
		}

		return nb;
	}



	@Override
	public boolean estVide() {
		return cellules == null;
	}



	@Override
	public boolean contient(int x) {
		Cellule curseur = cellules;
		boolean celluleTrouvee = false;

		while (curseur != null && !celluleTrouvee) {
			celluleTrouvee = (curseur.valeur == x);
			curseur = curseur.suivant;
		}

		return celluleTrouvee;
	}



	@Override
	public void ajouter(int x) {
		if (!contient(x)) {
			Cellule celluleTemp = new Cellule();
			celluleTemp.valeur = x;
			celluleTemp.suivant = cellules;

			cellules = celluleTemp;
		}
	}

	@Override
	public void supprimer(int x) {
		Cellule curseur = cellules;
		Cellule precedent = null;

		while (curseur != null && curseur.valeur != x) {
			precedent = curseur;
			curseur = curseur.suivant;
		}

		if (curseur != null) {
			if (precedent == null) {
				cellules = curseur.suivant;
			}
			else {
				precedent.suivant = curseur.suivant;
			}
		}
	}
}





class Cellule {
	public int valeur; // valeur d'une "case" de l'ensemble
	public Cellule suivant; // "case" suivante dans l'ensemble
}
