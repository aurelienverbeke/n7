package fr.can7.outil.exceptions;

public class BddOuverteException extends RuntimeException {

	public BddOuverteException () {
		super("La base de donnees est deja ouverte.");
	}
	
}
