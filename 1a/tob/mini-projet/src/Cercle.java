import java.awt.Color;

public class Cercle implements Mesurable2D {
	/*
	 * Variables
	 */

	/** Centre du cercle. */
	private Point centre;

	/** Rayon du cercle. */
	private double rayon;

	/** Couleur du cercle. */
	private Color couleur;

	/** Copie de la constante PI du package Math. */
	public static final double PI = Math.PI;





	/*
	 * Constructeurs
	 */

	/**
	 * Cree un cercle a partir d'un centre et d'un rayon.
	 * Le cercle est de couleur bleue.
	 * @param centre Centre du cercle
	 * @param rayon Rayon du cercle (>0.0)
	 */
	public Cercle(Point centre, double rayon) {
		assert rayon > 0.0;
		assert centre != null;

		//this.centre = new Point(centre.getX(), centre.getY());
		this.centre = new Point(centre.getX(), centre.getY());
		this.rayon = rayon;
		this.couleur = Color.BLUE;
	}



	/**
	 * Cree un cercle a partir de deux points diametralement opposes.
	 * Le cercle est de couleur bleue.
	 * @param p1 Point 1
	 * @param p2 Point 2 oppose a p1
	 */
	public Cercle(Point p1, Point p2) {
		assert p1 != null;
		assert p2 != null;
		assert p1.getX() != p2.getX() || p1.getY() != p2.getY();

		this.centre = new Point((p1.getX() + p2.getX()) / 2.,
					(p1.getY() + p2.getY()) / 2.);
		this.rayon = p1.distance(p2) / 2.;
		this.couleur = Color.BLUE;
	}



	/**
	 * Cree un cercle a partir de deux points diametralement opposes.
	 * @param p1 Point 1
	 * @param p2 Point 2 oppose a p1
	 * @param couleur Couleur du cercle
	 */
	public Cercle(Point p1, Point p2, Color couleur) {
		this(p1, p2);

		assert couleur != null;
		this.couleur = couleur;
	}




	/*
	 * Methodes
	 */

	// Methodes heritees de Mesurable2D

	@Override
	public double perimetre() {
		return 2. * PI * this.rayon;
	}



	@Override
	public double aire() {
		// ne pas utiliser la fonction pow est volontaire
		return PI * this.rayon * this.rayon;
	}



	// Methodes d'instance

	/**
	 * Obtenir le centre du cercle.
	 * @return Centre du cercle
	 */
	public Point getCentre() {
		return new Point(this.centre.getX(), this.centre.getY());
	}



	/**
	 * Obtenir le rayon du cercle.
	 * @return Rayon du cercle
	 */
	public double getRayon() {
		return this.rayon;
	}



	/**
	 * Obtenir le diametre du cercle.
	 * @return Diametre du cercle
	 */
	public double getDiametre() {
		return this.rayon * 2.;
	}



	/**
	 * Obtenir la couleur du cercle.
	 * @return Couleur du cercle
	 */
	public Color getCouleur() {
		return this.couleur;
	}



	/**
	 * Regler le rayon du cercle.
	 * @param rayon Nouveau rayon du cercle (>0.0)
	 */
	public void setRayon(double rayon) {
		assert rayon > 0.0;

		this.rayon = rayon;
	}



	/**
	 * Regler le diametre du cercle.
	 * @param diametre Nouveau diametre du cercle (>0.0)
	 */
	public void setDiametre(double diametre) {
		assert diametre > 0.0;

		this.rayon = diametre / 2.;
	}



	/**
	 * Regler la couleur du cercle.
	 * @param couleur Nouvelle couleur du cercle
	 */
	public void setCouleur(Color couleur) {
		assert couleur != null;

		this.couleur = couleur;
	}



	/**
	 * Translater le cercle sur l'axe horizontal et/ou vertical.
	 * @param dx Deplacement horizontal
	 * @param dy Deplacement vertical
	 */
	public void translater(double dx, double dy) {
		this.centre.translater(dx, dy);
	}



	/**
	 * Determiner si un point est a l'interieur du cercle (ou dessus).
	 * @param pt Point sur lequel determiner s'il est a l'interieur du cercle
	 * @return Le point est a l'interieur du cercle
	 */
	public boolean contient(Point pt) {
		assert pt != null;

		return this.centre.distance(pt) <= this.rayon;
	}



	/**
	 * Renvoie une chaine de caracteres decrivant le cercle sous la forme Cr@(a, b).
	 * Avec r le rayon, et a l'abscisse et b l'ordonnée du centre du cercle
	 * @return Caracteristiques du cercle sous la forme Cr@(a, b)
	 */
	public String toString() {
		return "C" + this.rayon + "@" + this.centre;
	}



	// Methodes statiques

	/**
	 * Genere un cercle a partir du centre et d'un point sur son contour.
	 * @param centre Point correspondant au centre du cercle a creer
	 * @param ptContour Point positionne sur le contour du cercle a creer
	 * @return Un cercle de centre centre et dont ptContour est sur le contour
	 */
	public static Cercle creerCercle(Point centre, Point ptContour) {
		assert centre != null;
		assert ptContour != null;

		return new Cercle(centre, centre.distance(ptContour));
	}
}
