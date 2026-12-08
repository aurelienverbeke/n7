package fr.can7.outil.catalogue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Collections;
import java.util.Map;
import java.util.List;


import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TitledPane;
import javafx.scene.control.Accordion;


import fr.can7.outil.exceptions.CategorieInexistanteException;
import fr.can7.outil.exceptions.FormeEquipementIncoherenteException;
import fr.can7.outil.exceptions.IdExistantException; 
import fr.can7.outil.exceptions.IdInexistantException;
import fr.can7.outil.BaseDonnees;



/**
 * Catalogue et gestion du parc equipements
 */
public class Catalogue {

	private Map<String, ObservableList<Equipement>> equipements; // equipements tries par categorie
	private Map<String, List<Equipement>> equipementsNonModifiables; // par securite




	
	/**
	 * Constructeur
	 *
	 * @param equipements Objet JSON descriptif de la forme des champs pour chaque categorie
	 */
	public Catalogue() {
		int i;
		LinkedList<Equipement> listeEquipementsCategorie;
		ObjectNode jsonEquipements = BaseDonnees.getEquipements();
		
		// Initialiser la table d'equipements
		this.equipements = new HashMap<String, ObservableList<Equipement>>(jsonEquipements.size());
		this.equipementsNonModifiables = new HashMap<String, List<Equipement>>(jsonEquipements.size());

		// Parcourir toutes les categories d'equipement dans la BDD
		for (final Map.Entry<String, JsonNode> categorie : jsonEquipements.properties()) {
			listeEquipementsCategorie = new LinkedList<Equipement>();
			
			for (i=0 ; i<jsonEquipements.get(categorie.getKey()).size() ; i++) {
				try {
					listeEquipementsCategorie.add(new Equipement((ObjectNode) jsonEquipements.get(categorie.getKey()).get(i), categorie.getKey()));
					
				} catch (CategorieInexistanteException e) {
					// Ne peut pas arriver
				}
			}
			
			this.equipements.put(categorie.getKey(), FXCollections.observableList(listeEquipementsCategorie));
			this.equipementsNonModifiables.put(categorie.getKey(), Collections.unmodifiableList(listeEquipementsCategorie));
		}

		this.equipementsNonModifiables = Collections.unmodifiableMap(equipementsNonModifiables);
	}





	
	/**
	 * Ajouter un equipement au catalogue
	 * Ne sera pas ajoute si existe deja (id unique)
	 *
	 * @param equipementAAjouter Equipement a ajouter
	 *
	 * @throws IdExistantException
	 */
	public void ajouter(Equipement equipementAAjouter) throws IdExistantException, FormeEquipementIncoherenteException, CategorieInexistanteException {
		String categorie = equipementAAjouter.getCategorie();

		// Arrêter si on trouve 
		for (Equipement equipement : this.equipements.get(categorie)) {
			if (equipement.getCaracteristiques().get("id").asText()
					== equipementAAjouter.getCaracteristiques().get("id").asText()) {
				throw new IdExistantException();
			}
		}
		
		BaseDonnees.ajouterEquipement(equipementAAjouter.getCaracteristiques(), equipementAAjouter.getCategorie());
		this.equipements.get(categorie).add(equipementAAjouter);
	}



	/**
	 * Modifier les caracteristiques d'un equipement
	 *
	 * @param equipementAModifier Equipement a modifier
	 * @param nouvellesValeurs Nouvelles caracteristiques
	 *
	 * @throws IdInexistantException
	 */
	public void modifier(Equipement equipementAModifier, ObjectNode nouvellesValeurs) throws IdInexistantException, FormeEquipementIncoherenteException {
		// On compile les caracteristiques
		ObjectNode caracteristiquesCompilees = equipementAModifier.getCaracteristiques().deepCopy();

		for (Map.Entry<String, JsonNode> champ : caracteristiquesCompilees.properties()) {
			if (nouvellesValeurs.has(champ.getKey())) {
				// Modifier la valeur
				caracteristiquesCompilees.set(champ.getKey(), nouvellesValeurs.get(champ.getKey()));
			}
		}

		BaseDonnees.modifierEquipement(caracteristiquesCompilees);
		equipementAModifier.modifier(nouvellesValeurs);
	}



	/**
	 * Supprimer un equipement
	 *
	 * @param equipementASupprimer Equipement a supprimer
	 *
	 * @throws IdInexistantException
	 */
	public void supprimer(Equipement equipementASupprimer) throws IdInexistantException {
		BaseDonnees.supprimerEquipement(equipementASupprimer.getCaracteristiques().get("id").asText());
		this.equipements.get(equipementASupprimer.getCategorie()).remove(equipementASupprimer);
	}



	/**
	 * Recuperer la liste des equipements tries par categorie
	 */
	public Map<String, ObservableList<Equipement>> getEquipements() {
		return this.equipements;
	}



	/**
	 * Retourner une vue textuelle du catalogue
	 *
	 * @return Vue textuelle du catalogue
	 */
	public String toString() {
		String chaine = "~~~~~~~~~~\nCatalogue\n~~~~~~~~~~\n\n";

		for (String[] categorie : BaseDonnees.getCategories()) {
			chaine += "**********\n"
				+ categorie[BaseDonnees.NOM_AFFICHAGE]
				+ "\n**********\n\n";
			
			for (Equipement equipement : this.equipements.get(categorie[BaseDonnees.NOM_INTERNE])) {
				chaine += equipement.toString();
				chaine += "\n\n";
			}
		}

		return chaine;
	}
}
