/**
 * CreneauInvalideException indique qu'une date n'est pas valide.
 */
public class CreneauInvalideException extends RuntimeException {
	public CreneauInvalideException() {
		super("Le creneau n'est pas valide. Il doit se situer entre 0 et 366.");
	}
}
