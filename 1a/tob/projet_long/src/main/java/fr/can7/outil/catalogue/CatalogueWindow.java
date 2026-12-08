package fr.can7.outil.catalogue;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;
// import main.BaseDonnees;

/**
 * Interface graphique du catalogue utilisant JavaFX.
 * @author Yan Rabefaniraka
 * @version 0.1
 */
public class CatalogueWindow extends Application {
	
	//Classe de données temporaire pour tester l'affichage
	public static class EquipementTmp {
		private final SimpleStringProperty nom;
		private final SimpleStringProperty categorie;

		public EquipementTmp(String nom, String categorie) {
			this.nom = new SimpleStringProperty(nom);
			this.categorie = new SimpleStringProperty(categorie);
		}

		public SimpleStringProperty nomProperty() {
			return this.nom;
		}

		public SimpleStringProperty categorieProperty() {
			return this.categorie;
		}
	}


    // private BaseDonnees bdd;
    // private Catalogue catalog;

    @Override
    public void start(Stage stage) {
        // bdd = new BaseDonnees("../bdd.json");
        // catalog = new Catalogue(bdd);

		ObservableList<EquipementTmp> equipements = FXCollections.observableArrayList(
			new EquipementTmp("Strobe Test", "lumière"),
			new EquipementTmp("Sub", "Son")
		);

        //Définition des colonnes
        TableColumn<EquipementTmp, String> colonneNom = new TableColumn<>("équipement");
        colonneNom.setCellValueFactory(cellData -> cellData.getValue().nomProperty());

		TableColumn<EquipementTmp, String> colonneCategorie = new TableColumn<>("catégorie");
        colonneCategorie.setCellValueFactory(cellData -> cellData.getValue().categorieProperty());

		//Définition du tableau à deux colonnes
		TableView<EquipementTmp> vueTableau = new TableView<>();
		vueTableau.getColumns().addAll(colonneNom, colonneCategorie);
		vueTableau.setItems(equipements);

		//Le container vertical qui va accueillir le tableau
		VBox root = new VBox();
		root.getChildren().addAll(vueTableau);

        //La scène
        Scene scene = new Scene(root, 250,450);

		//Définition du stage / fenêtre
		stage.setTitle("Vue du Catalogue");
		stage.setScene(scene);
		stage.show();
	}

	public static void main(String[] args) {
		launch(args);
	}
}

