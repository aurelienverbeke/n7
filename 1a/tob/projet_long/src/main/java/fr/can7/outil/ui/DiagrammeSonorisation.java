/* En attendant de tester */
/*
package fr.can7.outil.ui;

import fr.can7.outil.BaseDonnees;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.stage.Stage;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.util.*;

public class DiagrammeSonorisation extends Application {

    private BorderPane root;
    private Pane workspacePane;
    private VBox cataloguePane;
    private ToolBar toolbar;
    private Map<String, EquipementView> equipementsPlaces = new HashMap<>();
    private List<Connection> connections = new ArrayList<>();
    private EquipementPort startPort = null;

    // Formats pour le serialization/désérialisation JSON
    private static final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void start(Stage primaryStage) {
        // Initialisation de la base de données
        BaseDonnees.ouvrir("equipements.json");

        // Création des composants principaux
        root = new BorderPane();
        workspacePane = new Pane();
        cataloguePane = new VBox(10);
        
        // Configuration de l'espace de travail
        workspacePane.setStyle("-fx-background-color: white;");
        
        // Création de la barre d'onglets supérieure
        TabPane tabPane = createTabPane();
        
        // Configuration du catalogue d'équipements
        ScrollPane catalogueScroll = new ScrollPane(cataloguePane);
        catalogueScroll.setFitToWidth(true);
        catalogueScroll.setPrefWidth(220);
        
        // Chargement des équipements depuis la base de données
        loadEquipements(cataloguePane);
        
        // Configuration de l'espace de travail pour accepter le drag & drop
        setupWorkspaceDragAndDrop();
        
        // Création de la barre d'outils
        toolbar = createToolbar();
        
        // Assemblage de l'interface
        BorderPane mainContent = new BorderPane();
        mainContent.setCenter(workspacePane);
        mainContent.setRight(catalogueScroll);
        
        root.setTop(tabPane);
        root.setCenter(mainContent);
        
        Scene scene = new Scene(root, 1200, 800);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        
        primaryStage.setTitle("Diagramme de Sonorisation");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private TabPane createTabPane() {
        TabPane tabPane = new TabPane();
        
        Tab dessinTab = new Tab("Dessin");
        dessinTab.setClosable(false);
        
        Tab plansTab = new Tab("Plans");
        plansTab.setClosable(false);
        
        Tab donneesTechniquesTab = new Tab("Données techniques");
        donneesTechniquesTab.setClosable(false);
        
        tabPane.getTabs().addAll(dessinTab, plansTab, donneesTechniquesTab);
        
        return tabPane;
    }
    
    private ToolBar createToolbar() {
        ToolBar toolbar = new ToolBar();
        
        Button saveButton = new Button("Sauvegarder");
        Button loadButton = new Button("Charger");
        Button deleteButton = new Button("Supprimer");
        
        toolbar.getItems().addAll(saveButton, loadButton, deleteButton);
        
        return toolbar;
    }
    
    private void loadEquipements(VBox cataloguePane) {
        try {
            // Récupération des catégories
            String[][] categories = BaseDonnees.getCategories();
            ObjectNode equipements = BaseDonnees.getEquipements();
            
            // Pour chaque catégorie
            for (String[] categorie : categories) {
                String nomInterne = categorie[BaseDonnees.NOM_INTERNE];
                String nomAffichage = categorie[BaseDonnees.NOM_AFFICHAGE];
                
                // Création d'une section de catégorie
                TitledPane categoriePane = new TitledPane();
                categoriePane.setText(nomAffichage);
                
                VBox equipementsBox = new VBox(5);
                equipementsBox.setPadding(new Insets(5));
                
                // Récupération des équipements de cette catégorie
                if (equipements.has(nomInterne)) {
                    ArrayNode equipementsList = (ArrayNode) equipements.get(nomInterne);
                    
                    // Pour chaque équipement
                    for (JsonNode eq : equipementsList) {
                        String id = eq.get("id").asText();
                        String nom = eq.get("nom").asText();
                        String imageUrl = eq.get("image").asText();
                        
                        // Création d'une vignette d'équipement
                        VBox equipementBox = createEquipementVignette(id, nom, imageUrl, eq.toString(), nomInterne);
                        equipementsBox.getChildren().add(equipementBox);
                    }
                }
                
                categoriePane.setContent(equipementsBox);
                cataloguePane.getChildren().add(categoriePane);
            }
        } catch (Exception e) {
            showError("Erreur lors du chargement des équipements", e.getMessage());
        }
    }
    
    private VBox createEquipementVignette(String id, String nom, String imageUrl, String jsonData, String categorie) {
        VBox box = new VBox(5);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(5));
        box.getStyleClass().add("equipement-vignette");
        
        // Création de l'image
        ImageView imageView = new ImageView();
        try {
            Image image = new Image(imageUrl);
            imageView.setImage(image);
            imageView.setFitHeight(60);
            imageView.setFitWidth(80);
            imageView.setPreserveRatio(true);
        } catch (Exception e) {
            // Image de remplacement si l'image n'est pas trouvée
            Rectangle placeholder = new Rectangle(80, 60, Color.LIGHTGRAY);
            box.getChildren().add(placeholder);
        }
        
        Label nomLabel = new Label(nom);
        nomLabel.setWrapText(true);
        nomLabel.setAlignment(Pos.CENTER);
        
        box.getChildren().addAll(imageView, nomLabel);
        
        // Configuration du drag & drop
        box.setOnDragDetected(event -> {
            Dragboard db = box.startDragAndDrop(TransferMode.COPY);
            ClipboardContent content = new ClipboardContent();
            
            // On stocke l'ID, le JSON complet et la catégorie
            content.putString(jsonData);
            Map<DataFormat, Object> contentMap = new HashMap<>();
            contentMap.put(DataFormat.PLAIN_TEXT, jsonData);
            contentMap.put(new DataFormat("application/x-equipment-category"), categorie);
            contentMap.put(new DataFormat("application/x-equipment-id"), id);
            
            db.setContent(content);
            
            // Image pour l'effet visuel lors du drag
            db.setDragView(imageView.snapshot(null, null));
            
            event.consume();
        });
        
        return box;
    }
    
    private void setupWorkspaceDragAndDrop() {
        workspacePane.setOnDragOver(event -> {
            if (event.getGestureSource() != workspacePane && 
                    event.getDragboard().hasString()) {
                event.acceptTransferModes(TransferMode.COPY);
            }
            event.consume();
        });
        
        workspacePane.setOnDragDropped(event -> {
            Dragboard db = event.getDragboard();
            boolean success = false;
            
            if (db.hasString()) {
                try {
                    // Parsing du JSON de l'équipement
                    String jsonStr = db.getString();
                    JsonNode equipementJson = mapper.readTree(jsonStr);
                    
                    // Création de la vue de l'équipement
                    EquipementView equipementView = new EquipementView(
                            equipementJson, 
                            event.getX() - 40, 
                            event.getY() - 30
                    );
                    
                    // Ajout de l'équipement au workspace
                    workspacePane.getChildren().add(equipementView);
                    
                    // Enregistrement pour les connexions
                    String id = equipementJson.get("id").asText();
                    equipementsPlaces.put(id, equipementView);
                    
                    success = true;
                } catch (IOException e) {
                    showError("Erreur lors de la création de l'équipement", e.getMessage());
                }
            }
            
            event.setDropCompleted(success);
            event.consume();
        });
    }
    
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    // Classe représentant un port d'équipement (entrée ou sortie)
    private class EquipementPort extends StackPane {
        private String portName;
        private boolean isInput;
        private EquipementView parent;
        
        public EquipementPort(String name, boolean isInput, EquipementView parent) {
            this.portName = name;
            this.isInput = isInput;
            this.parent = parent;
            
            setPrefSize(15, 15);
            setStyle("-fx-background-color: " + (isInput ? "blue" : "red") + 
                     "; -fx-border-color: black; -fx-border-width: 1;");
            
            // Label du port
            Label label = new Label(name);
            label.setFont(Font.font("Arial", 10));
            getChildren().add(label);
            
            // Positionnement du label
            if (isInput) {
                label.setTranslateX(20);
            } else {
                label.setTranslateX(-45);
            }
            
            // Configuration des événements pour les connexions
            setOnMouseClicked(event -> {
                if (startPort == null) {
                    startPort = this;
                } else {
                    if (startPort != this && startPort.isInput != isInput) {
                        // Création d'une connexion
                        EquipementPort source = isInput ? startPort : this;
                        EquipementPort target = isInput ? this : startPort;
                        
                        Connection connection = new Connection(source, target);
                        connections.add(connection);
                        workspacePane.getChildren().add(connection.getLine());
                        
                        // Mise à jour des positions
                        connection.update();
                    }
                    startPort = null;
                }
            });
        }
        
        public double getCenterX() {
            return getLayoutX() + getWidth() / 2 + parent.getLayoutX();
        }
        
        public double getCenterY() {
            return getLayoutY() + getHeight() / 2 + parent.getLayoutY();
        }
        
        public EquipementView getParent() {
            return parent;
        }
        
        public String getPortName() {
            return portName;
        }
        
        public boolean isInput() {
            return isInput;
        }
    }
    
    // Classe représentant une connexion entre deux ports
    private class Connection {
        private Line line;
        private EquipementPort source;
        private EquipementPort target;
        
        public Connection(EquipementPort source, EquipementPort target) {
            this.source = source;
            this.target = target;
            
            line = new Line();
            line.setStrokeWidth(2);
            line.setStroke(Color.BLUE);
            
            update();
        }
        
        public void update() {
            line.setStartX(source.getCenterX());
            line.setStartY(source.getCenterY());
            line.setEndX(target.getCenterX());
            line.setEndY(target.getCenterY());
        }
        
        public Line getLine() {
            return line;
        }
    }
    
    // Classe représentant un équipement dans l'espace de travail
    private class EquipementView extends VBox {
        private JsonNode equipementData;
        private double mouseX, mouseY;
        private List<EquipementPort> ports = new ArrayList<>();
        
        public EquipementView(JsonNode data, double x, double y) {
            this.equipementData = data;
            
            setLayoutX(x);
            setLayoutY(y);
            setStyle("-fx-background-color: white; -fx-border-color: black; -fx-padding: 5;");
            setPrefWidth(150);
            setSpacing(5);
            
            // Titre de l'équipement
            Text title = new Text(data.get("nom").asText());
            title.setFont(Font.font("Arial", FontWeight.BOLD, 12));
            
            // Image de l'équipement
            ImageView imageView = new ImageView();
            try {
                Image image = new Image(data.get("image").asText());
                imageView.setImage(image);
                imageView.setFitHeight(80);
                imageView.setFitWidth(120);
                imageView.setPreserveRatio(true);
            } catch (Exception e) {
                // Image par défaut si problème
                Rectangle placeholder = new Rectangle(120, 80, Color.LIGHTGRAY);
                getChildren().add(placeholder);
            }
            
            // Conteneur pour les ports
            HBox portsContainer = new HBox(10);
            portsContainer.setAlignment(Pos.CENTER);
            
            // Création des ports d'entrée (côté gauche)
            VBox inputPorts = new VBox(5);
            inputPorts.setAlignment(Pos.CENTER_LEFT);
            
            EquipementPort inPort = new EquipementPort("In (XLR)", true, this);
            ports.add(inPort);
            inputPorts.getChildren().add(inPort);
            
            // Création des ports de sortie (côté droit)
            VBox outputPorts = new VBox(5);
            outputPorts.setAlignment(Pos.CENTER_RIGHT);
            
            EquipementPort outPort = new EquipementPort("Out (XLR)", false, this);
            ports.add(outPort);
            outputPorts.getChildren().add(outPort);
            
            portsContainer.getChildren().addAll(inputPorts, outputPorts);
            
            // Assembly de l'équipement
            getChildren().addAll(title, imageView, portsContainer);
            
            // Configuration du drag pour déplacer l'équipement
            setOnMousePressed(event -> {
                mouseX = event.getSceneX() - getLayoutX();
                mouseY = event.getSceneY() - getLayoutY();
                event.consume();
            });
            
            setOnMouseDragged(event -> {
                setLayoutX(event.getSceneX() - mouseX);
                setLayoutY(event.getSceneY() - mouseY);
                
                // Mise à jour des connexions
                for (Connection connection : connections) {
                    connection.update();
                }
                
                event.consume();
            });
            
            // Menu contextuel pour les options
            ContextMenu contextMenu = new ContextMenu();
            MenuItem deleteItem = new MenuItem("Supprimer");
            deleteItem.setOnAction(e -> {
                // Suppression des connexions liées
                Iterator<Connection> it = connections.iterator();
                while (it.hasNext()) {
                    Connection conn = it.next();
                    if (conn.source.getParent() == this || conn.target.getParent() == this) {
                        workspacePane.getChildren().remove(conn.getLine());
                        it.remove();
                    }
                }
                
                // Suppression de l'équipement
                workspacePane.getChildren().remove(this);
                equipementsPlaces.remove(data.get("id").asText());
            });
            
            contextMenu.getItems().add(deleteItem);
            setOnContextMenuRequested(e -> contextMenu.show(this, e.getScreenX(), e.getScreenY()));
        }
        
        public List<EquipementPort> getPorts() {
            return ports;
        }
    }
    
    // Point d'entrée de l'application
    public static void main(String[] args) {
        launch(args);
    }
}
*/