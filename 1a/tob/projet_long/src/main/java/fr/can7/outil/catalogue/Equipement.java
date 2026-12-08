package fr.can7.outil.catalogue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.can7.outil.BaseDonnees;
import fr.can7.outil.exceptions.CategorieInexistanteException;
import fr.can7.outil.exceptions.FormeEquipementIncoherenteException;

import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import java.util.*;



/**
 * Classe abstraite représentant un équipement du catalogue
 * @author Thomas Rodrigues Larcher
 */
public class Equipement {

	/** La catégorie de l'équipement */
	private String categorie;
	/** Ses caractéristiques */
	private ObjectNode caracteristiques;



	/** 
	 * Construire un équipement à partir de ses caractéristiques et la forme générale
	 * @param caracteristiques Les caractéristiques du nouvel équipement
	 * @param forme La structure générale de la BDD
	 * @param categorie La catégorie de l'équipement
	 * @throws CategorieInexistanteException
	 */
	public Equipement(ObjectNode caracteristiques, String categorie) throws CategorieInexistanteException {
		if (!BaseDonnees.getForme().has(categorie)) {
			throw new CategorieInexistanteException();
		}
		this.categorie = categorie;
		this.caracteristiques = caracteristiques;
	}



	/**
	 * Obtenir la categorie de l'équipement
	 * @return La categorie de l'équipement
	 */
	public String getCategorie() {
		return this.categorie;
	}

	/**
	 * Obtenir les caractéristiques de l'équipement
	 * @return Les caractéristiques de l'équipement
	 */
	public ObjectNode getCaracteristiques() {
		return this.caracteristiques;
	}


	
	/**
	 * Obtenir le nom de l'équipement.
	 * @return le nom de l'équipement
	 */
	public String getNom() {
		return caracteristiques.get("nom").asText();
	}



	/**
	 * Exemple :
	 * Nom : Beam 200
	 * Description :
	 * Chemin vers l'image :
	 * Id : "beam200"
	 * Alimentation : PowerCon
	 * Entrées DMX3 : true
	 * Entrées DMX5 : false
	 * Sorties DMX3 : true
	 * Sorties DMX5 : false
	 * Nombre adresses DMX : 20
	 * Puissance : 300
	 */
	public String toString() {
		String resultat = "";
		ObjectNode descriptionChamps;



		// Obtenir les descriptions des champs
		try {
			descriptionChamps = BaseDonnees.formeChampsCategorie(this.categorie);
		} catch (CategorieInexistanteException e) {
			// Ne peut pas arriver, vérifié dans le constructeur
			// Pour ne pas que la variable soit signalée non initialisée
			descriptionChamps = JsonNodeFactory.instance.objectNode();
		}
		
		// Parcourir la liste
		for (Map.Entry<String, JsonNode> champ : this.caracteristiques.properties()) {
			// Ajouter la donnée au résultat
			resultat += descriptionChamps.get(champ.getKey()).get(0).asText() + " : " + champ.getValue().asText() + "\n";
		}
		
		return resultat;
	}



	/**
	 * Modifier les caractéristiques de l'équipement.
	 * Si on essaie de modifier l'id, la fonction ne le fait pas.
	 * 
	 * @param nouvellesCaracteristiques les caractéristiques à modifier avec le clé (clé, nouvelle valeur)
	 */
	public void modifier(ObjectNode nouvellesCaracteristiques) throws FormeEquipementIncoherenteException {
		// Sauvegarde
		ObjectNode sauvegarde = this.caracteristiques.deepCopy();

		// Parcourir la liste
		for (Map.Entry<String, JsonNode> champ : this.caracteristiques.properties()) {
			if (nouvellesCaracteristiques.has(champ.getKey()) && !champ.getKey().equals("id")) {
				// Modifier la valeur
				this.caracteristiques.set(champ.getKey(), nouvellesCaracteristiques.get(champ.getKey()));
			}
		}

		try {
			BaseDonnees.verifierChampsEquipement(this.caracteristiques, this.categorie);
		} catch (FormeEquipementIncoherenteException e) {
			this.caracteristiques = sauvegarde;
			throw e;
		} catch (CategorieInexistanteException e) {
			// Ne peut pas arriver, vérifié dans le constructeur
		}
	}
}
