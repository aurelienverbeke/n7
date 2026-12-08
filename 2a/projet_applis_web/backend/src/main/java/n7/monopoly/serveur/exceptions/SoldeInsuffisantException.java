package n7.monopoly.serveur.exceptions;
import java.lang.RuntimeException;

public class SoldeInsuffisantException extends RuntimeException {

    private int solde; 
    private int montant;

    public SoldeInsuffisantException() {
        super();
    }

    public SoldeInsuffisantException(int solde, int montant) {
        super(); 
        this.solde = solde;
        this.montant = montant;
    }
}