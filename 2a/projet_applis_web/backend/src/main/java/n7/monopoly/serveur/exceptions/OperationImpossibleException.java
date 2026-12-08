package n7.monopoly.serveur.exceptions;
import java.lang.RuntimeException;

public class OperationImpossibleException extends RuntimeException {

    public OperationImpossibleException() {
        super();
    }

    public OperationImpossibleException(String message) {
        super(message);
    }
}