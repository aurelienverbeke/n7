import javax.swing.JTextArea;
import java.util.Observer;
import java.util.Observable;



public class VueChat extends JTextArea implements Observer {

	public VueChat(Observable chat) {
		super();
		chat.addObserver(this);
	}

	public void update(Observable observable, Object message) {
		this.append(((Message)message).toString() + "\n");
	}

}
