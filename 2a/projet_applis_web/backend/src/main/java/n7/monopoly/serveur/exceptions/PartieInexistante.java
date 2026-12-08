package n7.monopoly.serveur.exceptions;

public class PartieInexistante extends Exception {
    public PartieInexistante() {
        super("La partie demandée n'existe pas.");
    }
}