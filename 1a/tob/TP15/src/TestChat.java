import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.BoxLayout;
import java.awt.ComponentOrientation;



public class TestChat {
	public static void main(String[] args) {
		Chat chat = new Chat();
		UtilisateurChat utilisateur = new UtilisateurChat(chat);
		VueChat vue = new VueChat(chat);
		ControleurChat controleur = new ControleurChat("Aurelien");

		SwingUtilities.invokeLater(new Runnable() {
			@Override
			public void run() {
				JFrame fenetre = new JFrame();
				fenetre.getContentPane().setLayout(new BoxLayout(fenetre.getContentPane(), BoxLayout.Y_AXIS));
				fenetre.getContentPane().add(vue);
				fenetre.getContentPane().add(controleur);
				fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
				fenetre.setSize(500, 500);
				fenetre.setVisible(true);
			}
		});
		
		chat.ajouter(new MessageTexte("Aurelien", "coucou Garance"));
		chat.ajouter(new MessageTexte("Garance", "coucou Aurelien"));
		chat.ajouter(new MessageTexte("Prune", "coucou Garance"));
	}
}
