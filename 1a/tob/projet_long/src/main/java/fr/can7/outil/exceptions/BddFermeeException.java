package fr.can7.outil.exceptions;

public class BddFermeeException extends RuntimeException {

	public BddFermeeException () {
		super("La base de donnees n'a pas ete ouverte.");
	}
	
}
