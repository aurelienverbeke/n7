package fr.can7.outil.exceptions;

public class ChampInexistantException extends Exception {

	public ChampInexistantException () {
		super("Le champ a modifier n'existe pas.");
	}
	
}
