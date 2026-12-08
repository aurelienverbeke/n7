package fr.can7.outil.exceptions;



public class IdExistantException extends Exception {
	
	public IdExistantException() {
		super("L'id existe deja.");
	}

}
