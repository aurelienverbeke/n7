package fr.can7.outil.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class PageAccueil {

    public static void main(String[] args) {
        // Créer la fenêtre d'accueil
        JFrame accueilFrame = new JFrame("Page d'Accueil");
        accueilFrame.setSize(500, 400);
        accueilFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Définir le layout de la fenêtre
        accueilFrame.setLayout(new BorderLayout());

        // Charger l'image du logo et redimensionner
        ImageIcon originalLogo = new ImageIcon("image_1.png");
        Image logoImage = originalLogo.getImage().getScaledInstance(461, 296, Image.SCALE_SMOOTH);
        ImageIcon resizedLogo = new ImageIcon(logoImage);
        
        // Créer un JLabel pour le logo avec l'image redimensionnée
        JLabel logoLabel = new JLabel(resizedLogo);
        logoLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // Ajouter le logo en haut (NORTH) de la fenêtre
        accueilFrame.add(logoLabel, BorderLayout.NORTH);

        // Créer un panneau pour les boutons
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(2, 1, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        // Ajouter le bouton "Connexion OSC"
        JButton connexionButton = new JButton("Connexion OSC");
        connexionButton.setBackground(Color.BLACK);
        connexionButton.setForeground(Color.WHITE);
        connexionButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                // Action à réaliser lors du clic sur "Connexion OSC"
                JOptionPane.showMessageDialog(accueilFrame, "Connexion OSC");
            }
        });

        // Ajouter le bouton "Préparation Prestation"
        JButton prestationButton = new JButton("Préparation Prestation");
        prestationButton.setBackground(Color.BLACK);
        prestationButton.setForeground(Color.WHITE);
        prestationButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                // Action à réaliser lors du clic sur "Préparation Prestation"
                JOptionPane.showMessageDialog(accueilFrame, "Préparation de prestation en cours...");
            }
        });

        // Ajouter les boutons au panneau
        buttonPanel.add(connexionButton);
        buttonPanel.add(prestationButton);

        // Ajouter le panneau de boutons au centre (CENTER) de la fenêtre
        accueilFrame.add(buttonPanel, BorderLayout.CENTER);

        // Afficher la fenêtre d'accueil
        accueilFrame.setVisible(true);
    }
}
