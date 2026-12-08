import java.util.Observer;
import java.util.Observable;



public class UtilisateurChat implements Observer {

	public UtilisateurChat(Observable chat) {
		chat.addObserver(this);
	}

	public void update(Observable observable, Object message) {
		System.out.println((Message) message);
	}

}
