package fr.can7.outil.ui;

import fr.can7.outil.catalogue.Catalogue;
import fr.can7.outil.catalogue.Equipement;
import fr.can7.outil.BaseDonnees;
import fr.can7.outil.exceptions.CategorieInexistanteException;
import fr.can7.outil.exceptions.FormeEquipementIncoherenteException;
import fr.can7.outil.exceptions.IdExistantException;
import fr.can7.outil.exceptions.IdInexistantException;
import javafx.application.Application;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.stage.Stage;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

import java.io.IOException;

import java.util.List;
import java.util.Map;
import java.util.Iterator;

import javax.json.Json;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.JsonSerializable.Base;
import com.fasterxml.jackson.databind.node.ObjectNode;

public class ApplicationFenetre extends Application {

	private TabPane onglets;
	private Tab ongletDessin;
	private Tab ongletPlans;
	private Tab ongletDonnees;

	private Catalogue catalogue;

	// Équipement sélectionné dans le catalogue dynamique
	ObjectProperty<Equipement> equipementSelectionne = new SimpleObjectProperty<>();
	// Bouton source pour relier les composants
	private ToggleButton sourceEquipement;
	// Image affichée lors du survol de la souris
	private ImageView imageAffichee;

	@Override
		public void start(Stage fenetrePrincipale) {
			fenetrePrincipale.setTitle("Presta7");

			// Barres de menus
			MenuBar barreMenus = new MenuBar();

			MenuItem quitter = new MenuItem("Quitter");
			quitter.setOnAction(event -> {
				fenetrePrincipale.close();
			});

			Menu menuFichier = new Menu("Fichier");
			menuFichier.getItems().addAll(
					new MenuItem("Nouveau"),
					new MenuItem("Sauvegarder"),
					new MenuItem("Exporter"),
					new SeparatorMenuItem(),
					quitter
					);

			Menu menuAide = new Menu("Aide");
			MenuItem apropos = new MenuItem("À propos");
			apropos.setOnAction(event -> {
				try {
					Runtime.getRuntime().exec("evince livrables/manuel-utilisateur3.pdf");
				} catch (IOException e) {
					e.printStackTrace();
				}
			});
			menuAide.getItems().add(apropos);

			Menu menuFenetre = new Menu("Fenêtre");
			CheckMenuItem toggleDessin = new CheckMenuItem("Dessin");
			CheckMenuItem togglePlans = new CheckMenuItem("Plans");
			CheckMenuItem toggleDonnees = new CheckMenuItem("Données techniques");

			toggleDessin.setSelected(true);
			togglePlans.setSelected(true);
			toggleDonnees.setSelected(true);

			toggleDessin.setOnAction(e -> basculerOnglet(toggleDessin, ongletDessin));
			togglePlans.setOnAction(e -> basculerOnglet(togglePlans, ongletPlans));
			toggleDonnees.setOnAction(e -> basculerOnglet(toggleDonnees, ongletDonnees));
			menuFenetre.getItems().addAll(toggleDessin, togglePlans, toggleDonnees);

			barreMenus.getMenus().addAll(menuFichier, menuFenetre, menuAide);

			// Onglets
			onglets = new TabPane();
			onglets.setTabDragPolicy(TabPane.TabDragPolicy.REORDER);

			// Initialisation du catalogue
			catalogue = new Catalogue();

			ongletDessin = creerOngletDessin();
			ongletPlans = creerOngletSimple("Plans", "Contenu des Plans", "Afficher Plans");
			ongletDonnees = creerOngletSimple("Données techniques", "Contenu des Données techniques", "Afficher Données");

			onglets.getTabs().addAll(ongletDessin, ongletPlans, ongletDonnees);

			BorderPane racine = new BorderPane();
			racine.setTop(barreMenus);
			racine.setCenter(onglets);

			Scene scene = new Scene(racine, 1280, 720);
			scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
			fenetrePrincipale.setScene(scene);
			fenetrePrincipale.show();
		}

	private Tab creerOngletDessin() {
		Tab onglet = new Tab("Dessin");


		// Créer un ScrollPane pour le dessin
		ScrollPane panneauGauche = new ScrollPane();
		panneauGauche.setMinWidth(0);
		panneauGauche.setPannable(true);
		VBox panneauCatalogue = new VBox(10);
		panneauCatalogue.setPadding(new Insets(10));
		panneauCatalogue.setPrefWidth(320); // 1/4 de 1280
		

		// boutons d'interaction avec le catalogue
		Button boutonAjouter = creerBoutonImage("ajouter.png", "Ajouter");
		Button boutonModifier = creerBoutonImage("modifier.png", "Modifier");
		Button boutonSupprimer = creerBoutonImage("supprimer.png", "Supprimer");

		boutonAjouter.setOnAction(e -> {
			formulaireAjouterEquipement(null, null);
			// Vérifier la Maj
			System.out.println(catalogue);
		});
		boutonModifier.setOnAction(e -> {
			System.out.println("Modifier un équipement...");
			if (equipementSelectionne.get() == null) {
				// Afficher une fenêtre d'erreur
				Alert alert = new Alert(Alert.AlertType.ERROR);
				alert.setTitle("Erreur");
				alert.setHeaderText("Aucun équipement sélectionné");
				alert.setContentText("Veuillez sélectionner un équipement à modifier.");
				alert.showAndWait();
			} else {
				formulaireAjouterEquipement(equipementSelectionne.get(), equipementSelectionne.get().getCategorie());
			}
		});
		boutonSupprimer.setOnAction(e -> {
			System.out.println("Supprimer un équipement...");
			supprimerEquipement(equipementSelectionne.get());
		});
		
		// barre d'outils du catalogue
		ToolBar barreCatalogue = new ToolBar(
				boutonAjouter,
				boutonModifier,
				boutonSupprimer
				);
		barreCatalogue.setOrientation(Orientation.HORIZONTAL);

		// onglets déroulants de chaque équipement
		System.out.println("Contenu du catalogue :");
		System.out.println(catalogue);
		
		Accordion accordéon = new Accordion();

		for (Map.Entry<String, ObservableList<Equipement>> entry : catalogue.getEquipements().entrySet()) {
			String nomCategorie = entry.getKey();
			ObservableList<Equipement> listeEquipements = entry.getValue();

			// Utilisation d'un ListView lié dynamiquement à la liste observable
			ListView<Equipement> listView = new ListView<>(listeEquipements);

			// Affichage personnalisé des équipements (affiche le nom dans la liste)
			listView.setCellFactory(param -> new ListCell<Equipement>() {
				@Override
				protected void updateItem(Equipement item, boolean empty) {
					super.updateItem(item, empty);
					setText(empty || item == null ? "" : item.getNom());
				}
			});

			// Lorsqu’un élément est sélectionné dans cette liste
			listView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
				equipementSelectionne.set(newVal);
			});

			TitledPane volet = new TitledPane(nomCategorie, listView);
			// Observer si le panneau est ouvert
			volet.expandedProperty().addListener((obs, wasExpanded, isNowExpanded) -> {
				if (wasExpanded) {
					equipementSelectionne.set(null);
					listView.getSelectionModel().clearSelection();
				} 
			});
			volet.setExpanded(false);
			accordéon.getPanes().add(volet);
		}

		VBox.setVgrow(accordéon, Priority.ALWAYS);

		panneauCatalogue.getChildren().addAll(barreCatalogue, accordéon);

		// Ajouter un panneau de dessin au panneau gauche
		Pane panneauDessin = creerPanneauDessin();
		
		panneauGauche.setContent(panneauDessin);

		// Ajouter le panneau de dessin et le catalogue à un SplitPane
		SplitPane splitPane = new SplitPane();
		splitPane.getItems().addAll(panneauGauche, panneauCatalogue);
		splitPane.setDividerPositions(0.75); // 3/4 - 1/4
		onglet.setContent(splitPane);

		return onglet;
	}

	/** 
	 * Creer un formulaire pour ajouter un équipement
	 * Ajoute l'équipement au catalogue 
	 * @param equipementAModifier l'équipement à modifier, null si on veut en ajouter un nouveau
	 * @param categorieModif la catégorie de l'équipement à modifier, null si on veut en ajouter un nouveau
	 */
	private void formulaireAjouterEquipement(Equipement equipementAModifier, String categorieModif) {

		boolean estModifie = equipementAModifier == null ? false : true;
		String categorieChoisie = null;
		if (!estModifie) {
			// Demander la catégorie de l'équipement
			ChoiceDialog<String> dialog = new ChoiceDialog<>(catalogue.getEquipements().keySet().iterator().next(), catalogue.getEquipements().keySet());
			dialog.setTitle("Ajouter un équipement");
			dialog.setHeaderText("Sélectionnez la catégorie de l'équipement à ajouter");
			dialog.setContentText("Catégorie :");
			dialog.setOnCloseRequest(event -> {
				if (dialog.getResult() != null) {
					final String categorie = dialog.getResult();
				}
			});
			dialog.showAndWait(); // Attendre la sélection de l'utilisateur
			categorieChoisie = dialog.getResult();
		} else {
			categorieChoisie = categorieModif;
		}

		// Récupérer dans la BDD les caractéristiques de l'équipement
		ObjectNode caracteristiques = (ObjectNode) BaseDonnees.getForme().get(categorieChoisie);

		// Creer un ObjectNode pour l'équipement si equipementAModifier est null
		ObjectNode equipementAAjouter ;
		if (!estModifie) {
			equipementAAjouter = com.fasterxml.jackson.databind.node.JsonNodeFactory.instance.objectNode();;
		} else {
			equipementAAjouter = equipementAModifier.getCaracteristiques();
		}
		

		// Lire les champs
		JsonNode champs = caracteristiques.get("champs");
		Iterator<String> nomsChamps = champs.fieldNames();
		ObjectNode champsCommuns = (ObjectNode) BaseDonnees.getForme().get("champs_communs");
		Iterator<String> nomsChampsCommuns = champsCommuns.fieldNames();

		// Faire un formulaire pour chaque champ commun
		while (nomsChampsCommuns.hasNext()) {
			String nomChampCommun = nomsChampsCommuns.next();
			TextInputDialog dialogChampCommun = new TextInputDialog(!estModifie ? "" : equipementAAjouter.get(nomChampCommun).asText());
			dialogChampCommun.setTitle("Ajouter un équipement");
			dialogChampCommun.setHeaderText(equipementAAjouter + "\nSaisissez la valeur pour : " + nomChampCommun);
			dialogChampCommun.setContentText(champsCommuns.get(nomChampCommun).get(0) + "(" + champsCommuns.get(nomChampCommun).get(2) + ") :");
			dialogChampCommun.setOnCloseRequest(event -> {
				if (dialogChampCommun.getResult() != null) {
					final String valeurChampCommun = dialogChampCommun.getResult();
				}
			});
			dialogChampCommun.showAndWait(); // Attendre la saisie de l'utilisateur
			String valeurChampCommun = dialogChampCommun.getResult();
			equipementAAjouter.put(nomChampCommun, valeurChampCommun);
		}

		// Faire un formulaire pour chaque champ
		while (nomsChamps.hasNext()) {
			String nomChamp = nomsChamps.next();
			TextInputDialog dialogChamp;
			if (!estModifie || equipementAAjouter.get(nomChamp) == null) {
				dialogChamp = new TextInputDialog();
			} else {
				dialogChamp = new TextInputDialog(equipementAAjouter.get(nomChamp).asText());
			}
			dialogChamp.setTitle("Ajouter un équipement");
			dialogChamp.setHeaderText(equipementAAjouter + "\nSaisissez la valeur pour : " + nomChamp);
			dialogChamp.setContentText(champs.get(nomChamp).get(0) + "(" + champs.get(nomChamp).get(2) + ") :");
			dialogChamp.setOnCloseRequest(event -> {
				if (dialogChamp.getResult() != null) {
					final String valeurChamp = dialogChamp.getResult();
				}
			});
			dialogChamp.showAndWait(); // Attendre la saisie de l'utilisateur
			String valeurChamp = dialogChamp.getResult();
			if (champs.get(nomChamp).get(2).asText().equals("booleen")) {
				equipementAAjouter.put(nomChamp, Boolean.valueOf(valeurChamp));
			} else if (champs.get(nomChamp).get(2).asText().equals("nombre")) {
				equipementAAjouter.put(nomChamp, Integer.valueOf(valeurChamp));
			} else {
				equipementAAjouter.put(nomChamp, valeurChamp);
			}
			
		}
		
		// Ajouter ou Modifier l'équipement au catalogue
		try {
			if (!estModifie) {
				Equipement nouvelEquipement = new Equipement(equipementAAjouter, categorieChoisie);
				catalogue.ajouter(nouvelEquipement);
			} else {
				catalogue.modifier(equipementAModifier, equipementAAjouter);
			}
		} catch (CategorieInexistanteException exe) {
			System.out.println(exe.getMessage());
		} catch (FormeEquipementIncoherenteException exe) {
			System.out.println(exe.getMessage());
		} catch (IdExistantException exe) {
			System.out.println(exe.getMessage());
		} catch (IdInexistantException exe) {
			System.out.println(exe.getMessage());
		}
	}

	/**
	 * Supprime un équipement du catalogue
	 * @param equipementASupprimer l'équipement à supprimer
	 */
	private void supprimerEquipement(Equipement equipementASupprimer) {
		if (equipementASupprimer != null) {
			try{
				catalogue.supprimer(equipementASupprimer);
			} catch (IdInexistantException exe) {
				System.out.println(exe.getMessage());
			}
		} else {
			// Afficher une fenêtre d'erreur
			Alert alert = new Alert(Alert.AlertType.ERROR);
			alert.setTitle("Erreur");
			alert.setHeaderText("Aucun équipement sélectionné");
			alert.setContentText("Veuillez sélectionner un équipement à supprimer.");
			alert.showAndWait();
		}
	}

	/**
	 * Créer le panneau de dessin
	 * @return le panneau de dessin
	 */
	private Pane creerPanneauDessin() {
		Pane panneauDessin = new Pane();
		panneauDessin.setPrefSize(3000, 3000);
		// Déposer l'équipement lorque la souris est relachée
		panneauDessin.setOnMouseReleased(event -> {
			if (equipementSelectionne.get() != null) {
				// Ajouter le nom d'un équipement au panneau de dessin à la position de la souris
				ToggleButton imageAffichee = creerImageEquiement(event, equipementSelectionne, panneauDessin);
				panneauDessin.getChildren().add(imageAffichee);
			}
		});
		// Creer une image lorque la souris entre dans le panneau de dessin
		panneauDessin.setOnMouseEntered(event -> {
			if (equipementSelectionne.get() != null) {
				// Afficher l'image de l'équipement sélectionné
				imageAffichee = new ImageView(new Image(getClass().getResourceAsStream("/images/" + equipementSelectionne.get().getCaracteristiques().get("image").asText())));
				imageAffichee.setLayoutX(event.getX()); 
				imageAffichee.setLayoutY(event.getY()); 
				imageAffichee.setFitHeight(100);
				imageAffichee.setPreserveRatio(true);
				panneauDessin.getChildren().add(imageAffichee);
			}
		});
		// Déplacer une image lorque la souris est déplacée
		panneauDessin.setOnMouseMoved(event -> {
			if (equipementSelectionne.get() != null) {
				// Mettre à jour la position de l'image
				if (imageAffichee != null) {
					imageAffichee.setLayoutX(event.getX()); 
					imageAffichee.setLayoutY(event.getY()); 
				}

			}
		});
		// Supprimer une image lorque la souris sort du panneau de dessin
		panneauDessin.setOnMouseExited(event -> {
			if (imageAffichee != null) {
				panneauDessin.getChildren().remove(imageAffichee);
				imageAffichee = null;
			}
		});
		return panneauDessin;
	}

	/**
	 * Crée une image d'équipement à la position de la souris
	 * @param event l'événement de la souris
	 * @param equipementSelectionne l'équipement sélectionné
	 * @param contentPane le panneau de contenu
	 * @return l'image créée
	 */
	private ToggleButton creerImageEquiement(MouseEvent event, ObjectProperty<Equipement> equipementSelectionne, Pane contentPane) {
		String cheminImage = equipementSelectionne.get().getCaracteristiques().get("image").asText();
		Image image = new Image(getClass().getResourceAsStream("/images/" + cheminImage));
		ImageView imageAffichee = new ImageView(image);
		imageAffichee.setFitHeight(100);
		imageAffichee.setPreserveRatio(true);
		ToggleButton imageBouton = new ToggleButton();
		imageBouton.setLayoutX(event.getX());
		imageBouton.setLayoutY(event.getY());
		imageBouton.setGraphic(imageAffichee);

		// Suppression de la zone de texte au click de la touche "Suppr"
		imageBouton.addEventFilter(KeyEvent.KEY_PRESSED, event1 -> {
			if (event1.getCode().toString().equals("DELETE")) {
				imageBouton.setVisible(false);
				sourceEquipement = null;
			}
		});
		imageBouton.setOnMouseClicked(event2 -> {
			if (sourceEquipement != null && sourceEquipement != imageBouton) {
				// Relier les deux zones de texte
                ToggleButton cibleButton = (ToggleButton) imageBouton;
                relierComposants(sourceEquipement, cibleButton, contentPane);
                sourceEquipement = null;
            } else {
				// Modifier la source
				sourceEquipement = imageBouton;
			}
		});

		return imageBouton;
	}

	/**
	 * Crée un fil visuel entre deux composants donnés.
	 * @param source le composant source
	 * @param cible le composant cible
	 * @param root le conteneur racine
	 */
	private void relierComposants(ToggleButton source, ToggleButton cible, Pane root){
		// Etape 1 : Calcul des positions dans la scene
		double sourceX = source.getLayoutX() + source.getBoundsInLocal().getWidth() / 2;
		double sourceY = source.getLayoutY() + source.getBoundsInLocal().getHeight() / 2;
		double cibleX = cible.getLayoutX() + cible.getBoundsInLocal().getWidth() / 2;
		double cibleY = cible.getLayoutY() + cible.getBoundsInLocal().getHeight() / 2;
		if ((cibleY - sourceY)*(cibleY - sourceY) < (cibleX - sourceX)*(cibleX - sourceX)) {
			if (sourceX < cibleX) {
				sourceX += (source.getWidth())/2;
				cibleX -= (cible.getWidth())/2;
			} else {
				sourceX -= (source.getWidth())/2;
				cibleX += (cible.getWidth())/2;
			}
		} else {
			if (sourceY < cibleY) {
				sourceY += (source.getHeight())/2;
				cibleY -= (cible.getHeight())/2;
			} else {
				sourceY -= (source.getHeight())/2;
				cibleY += (cible.getHeight())/2;
			}
		}
		// Etape 2 : Création du fil
		Line fil = new Line(sourceX, sourceY, cibleX, cibleY);
		fil.setStroke(Color.RED);
		fil.setStrokeWidth(5);
		// Etape 3 : Ajout du fil au conteneur
		root.getChildren().add(fil);
		// Etape 4 : Suppression du fil si on clique dessus
		fil.setOnMouseClicked(event -> {
			if (event.getButton() == MouseButton.PRIMARY) {
				root.getChildren().remove(fil);
			}
		});
	}

	private Button creerBoutonImage(String nomFichier, String tooltipTexte) {
		Image image = new Image(getClass().getResourceAsStream("/images/" + nomFichier));
		ImageView imageView = new ImageView(image);
		imageView.setFitWidth(20);
		imageView.setFitHeight(20);
		Button bouton = new Button();
		bouton.setGraphic(imageView);
		bouton.setTooltip(new Tooltip(tooltipTexte));
		return bouton;
	}

	private Tab creerOngletSimple(String titre, String texte, String boutonTexte) {
		Tab onglet = new Tab(titre);
		VBox contenu = new VBox(10);
		contenu.setStyle("-fx-padding: 20;");
		contenu.getChildren().addAll(new Label(texte), new Button(boutonTexte));
		onglet.setContent(contenu);
		return onglet;
	}

	private void basculerOnglet(CheckMenuItem bouton, Tab onglet) {
		if (bouton.isSelected()) {
			if (!onglets.getTabs().contains(onglet)) {
				onglets.getTabs().add(onglet);
			}
		} else {
			onglets.getTabs().remove(onglet);
		}
	}

	public static void main(String[] args) {
		System.out.println("Chemin vers la BDD existe: " + new java.io.File("./bdd.json").exists());
		BaseDonnees.ouvrir("./bdd.json");
		launch(args);
		BaseDonnees.fermer();
	}
}

