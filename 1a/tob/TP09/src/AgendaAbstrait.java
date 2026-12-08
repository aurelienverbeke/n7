/**
 * AgendaAbstrait factorise la définition du nom et de l'accesseur associé.
 */
public abstract class AgendaAbstrait extends ObjetNomme implements Agenda {

	/**
	 * Initialiser le nom de l'agenda.
	 *
	 * @param nom le nom de l'agenda
	 * @throws IllegalArgumentException si nom n'a pas au moins un caractère
	 */
	public AgendaAbstrait(String nom) {
		super(nom);
	}

	

	/**
	 * Verifier si le numero de creneau est valide (1 <= [numero creneau] <= 366)
	 *
	 * @param creneau Numero de creneau a tester
	 * @throws CreneauInvalideException Si le numero de creneau est invalide
	 */
	public void verifierCreneauValide(int creneau) {
		if (!(1 <= creneau && creneau <= 366)) {
			throw new CreneauInvalideException();
		}
		return;
	}
}
