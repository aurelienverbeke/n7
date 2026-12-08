import javax.swing.*;
import java.awt.FlowLayout;



public class ControleurChat extends JPanel {
	public ControleurChat(String pseudo) {
		super(new FlowLayout());

		JLabel label = new JLabel(pseudo);
		this.add(label);

		JTextField texte = new JTextField(20);
		this.add(texte);

		JButton bouton = new JButton("Send");
		this.add(bouton);


	}
}
