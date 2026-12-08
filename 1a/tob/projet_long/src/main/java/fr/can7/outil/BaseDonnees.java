package fr.can7.outil;

import java.io.*;
import fr.can7.outil.exceptions.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Classe de gestion d'une base de données JSON pour stocker des équipements et leur structure.
 * Les données sont lues et écrites dans un fichier JSON donné.
 */
public class BaseDonnees {
	private static String cheminFichier;
	private static ObjectNode bdd;
	private static boolean bddOuverte = false;
	private static boolean bddEnCoursOuverture = false;

	public static final int FORMAT_BASE = 0;
	public static final int FORMAT_CONDITIONS = 1;
	public static final int FORMAT_LEN_SANS_CONDITIONS = 1;
	public static final int FORMAT_LEN_AVEC_CONDITIONS = 2;

	public static final int NOM_INTERNE = 0;
	public static final int NOM_AFFICHAGE = 1;
	public static final int NB_NOMS_CATEGORIE = 2;



	/**
	 * Indique si la base de données est ouverte.
	 * Ie si l'unique connexion "virtuelle" est en cours.
	 */
	public static boolean estOuverte() {
		return bddOuverte;
	}

	
	
	/**
	 * Initialise la base de données à partir d'un fichier JSON.
	 * Si le fichier n'existe pas, une structure vide est créée.
	 * On ouvre une connexion "virtuelle" qui ne permet qu'une seule connexion.
	 *
	 * @param cheminFichier Le chemin vers le fichier JSON.
	 */
	public static void ouvrir(String cheminFichier) {
		if (bddOuverte) {
			throw new BddOuverteException();
		}

		BaseDonnees.bddEnCoursOuverture = true;

		BaseDonnees.cheminFichier = cheminFichier;

		try {
			BaseDonnees.bdd = (ObjectNode) new ObjectMapper().readTree(new FileInputStream(cheminFichier));
		} catch (IOException eOuvertureNormale) {
			System.err.print("Erreur a l'ouverture du fichier de base de donnees.\nOn utilise un fichier vide.\n");
			try {
				BaseDonnees.bdd = (ObjectNode) new ObjectMapper().readTree(BaseDonnees.class.getResourceAsStream("/schema_bdd.json"));
				sauvegarder();
			} catch (IOException eOuvertureSecours) {
				throw new IOError(eOuvertureSecours);
			}
		}

		verifierForme();
		verifierEquipements();
		
		BaseDonnees.bddOuverte = true;
		BaseDonnees.bddEnCoursOuverture = false;
	}

	

	/**
	 * Fermer la connexion "virtuelle" a la base de donnees.
	 * 
	 * @throws IOException
	 */
	public static void fermer() {
		try {
			sauvegarder();
		} catch (IOException e) {
			throw new IOError(e);
		}

		BaseDonnees.bddOuverte = false;
	}



	/**
	 * Récupère la section "equipements" du fichier JSON.
	 *
	 * @return Un JsonNode contenant les équipements classés par catégories.
	 */
	public static ObjectNode getEquipements() {
		return ((ObjectNode) bdd.get("equipements")).deepCopy();
	}

	/**
	 * Récupère la section "formes" du fichier JSON.
	 *
	 * @return Un JsonNode contenant les données sur les formes.
	 */
	public static ObjectNode getForme() {
		return ((ObjectNode) bdd.get("forme")).deepCopy();
	}



	/**
	 * Ajoute un équipement à une catégorie spécifique dans la base de données.
	 * Si la catégorie n'existe pas encore, elle est créée.
	 *
	 * @param equipement L'objet JSON représentant l'équipement.
	 * @param categorie  La catégorie à laquelle appartient l'équipement.
	 * @throws FormeEquipementIncoherenteException
	 * @throws IdExistantException
	 * @throws CategorieInexistanteException
	 */
	public static void ajouterEquipement(ObjectNode equipement, String categorie) throws FormeEquipementIncoherenteException, IdExistantException, CategorieInexistanteException {
		// Les champs de l'équipement ne respectent pas la forme attendue
		verifierChampsEquipement(equipement, categorie);

		// L'id de l'équipement est deja utilise
		if (BaseDonnees.bdd.get("equipements").findValuesAsText("id").contains(equipement.get("id").asText())) {
			throw new IdExistantException();
		}

		// Il n'y a pour l'instant aucun équipement dans la catégorie du nouvel équipement à ajouter
		// On l'ajoute
		if (!BaseDonnees.bdd.get("equipements").has(categorie)) {
			((ObjectNode) BaseDonnees.bdd.get("equipements")).set(categorie, JsonNodeFactory.instance.arrayNode());
		}
		((ArrayNode) BaseDonnees.bdd.get("equipements").get(categorie)).add(equipement);

		try {
			sauvegarder();
		} catch (IOException e) {
			throw new IOError(e);
		}
	}



	/**
	 * Modifie un équipement existant dans n'importe quelle catégorie.
	 * La recherche se fait par identifiant unique ("id").
	 *
	 * @param equipement Le nouvel objet JSON de l'équipement à remplacer.
	 * @throws IdInexistantException
	 * @throws FormeEquipementIncoherenteException
	 * @throws CategorieInexistanteException
	 */
	public static void modifierEquipement(ObjectNode equipement) throws IdInexistantException, FormeEquipementIncoherenteException {
		for (Map.Entry<String,JsonNode> categorie : BaseDonnees.bdd.get("equipements").properties()) {
			for (int i=0 ; i<BaseDonnees.bdd.get("equipements").get(categorie.getKey()).size() ; i++) {
				if (BaseDonnees.bdd.get("equipements").get(categorie.getKey()).get(i).get("id").asText().equals(equipement.get("id").asText())) {
					// Les champs de l'équipement ne respectent pas la forme attendue
					try {
						verifierChampsEquipement(equipement, categorie.getKey());
					} catch (CategorieInexistanteException e) {
						// Ne peut pas arriver
					}

					((ArrayNode) BaseDonnees.bdd.get("equipements").get(categorie.getKey())).set(i, equipement);
				
					try {
						sauvegarder();
					} catch (IOException e) {
						throw new IOError(e);
					}

					return;
				}
			}
		}

		throw new IdInexistantException();
	}



	/**
	 * Supprime un équipement de la base de données.
	 *
	 * @param id Id de l'équipement à supprimer.
	 * @throws IdInexistantException
	 */
	public static void supprimerEquipement(String id) throws IdInexistantException {
		for (JsonNode categorie : BaseDonnees.bdd.get("equipements")) {
			for (int i=0 ; i<categorie.size() ; i++) {
				if (categorie.get(i).get("id").asText().equals(id)) {
					((ArrayNode) categorie).remove(i);

					try {
						sauvegarder();
					} catch (IOException e) {
						throw new IOError(e);
					}

					return;
				}
			}
		}

		throw new IdInexistantException();
	}



	/**
	 * Sauvegarde la base de données JSON actuelle dans le fichier.
	 * Utilise un format lisible avec indentation.
	 * 
	 * @throws IOException
	 */
	private static void sauvegarder() throws IOException {
		new ObjectMapper().writerWithDefaultPrettyPrinter().writeValue(new FileOutputStream(cheminFichier), bdd);
	}


	
	/**
	 * Vérifie que les champs de l'objet correspondant à un équipement sont dans ce qui est attendu.
	 * 
	 * @param equipement Equipement à vérifier.
	 * @param categorie Catégorie de l'équipement à vérifier.
	 * @throws FormeEquipementIncoherenteException
	 * @throws CategorieInexistanteException
	 */
	public static void verifierChampsEquipement(ObjectNode equipement, String categorie) throws FormeEquipementIncoherenteException, CategorieInexistanteException {
		if (!BaseDonnees.bddOuverte && !BaseDonnees.bddEnCoursOuverture) {
			throw new BddFermeeException();
		}

		String champ;
		String[] formatChamp;
		JsonNode valeurChamp;
		Iterator<String> itChamps;
		ObjectNode champs;
		
		champs = formeChampsCategorie(categorie);

		// Vérifier que chaque champ attendu est dans l'équipement, et que la valeur associée est bonne
		itChamps = champs.fieldNames();
		while (itChamps.hasNext()) {
			champ = itChamps.next();
			formatChamp = champs.get(champ).get(2).asText().split("/");
			valeurChamp = equipement.get(champ);

			// Le champ existe et est rempli ou peut ne pas etre rempli
			if (valeurChamp == null) {
				if (formatChamp.length==BaseDonnees.FORMAT_LEN_SANS_CONDITIONS
					|| (formatChamp.length==BaseDonnees.FORMAT_LEN_AVEC_CONDITIONS
						&& equipement.get(formatChamp[FORMAT_CONDITIONS].split("==")[0]).asText().equals(formatChamp[FORMAT_CONDITIONS].split("==")[1]))) {
					throw new FormeEquipementIncoherenteException("Le champ " + champ + " n'existe pas ou la condition n'est pas respectee.");
				}
			// Les champs elementaires respectent la forme attendue
			} else if (formatChamp[BaseDonnees.FORMAT_BASE].equals("texte")) {
				if (!valeurChamp.isTextual()) {
					throw new FormeEquipementIncoherenteException("Le champ doit etre de type texte.");
				}
			} else if (formatChamp[BaseDonnees.FORMAT_BASE].equals("booleen")) {
				if (!valeurChamp.isBoolean()) {
					throw new FormeEquipementIncoherenteException("Le champ doit etre de type booleen.");
				}
			} else if (formatChamp[BaseDonnees.FORMAT_BASE].equals("nombre")) {
				if (!valeurChamp.isInt()) {
					throw new FormeEquipementIncoherenteException("Le champ doit etre de type nombre.");
				}
			// L'utilisateur peut choisir une ou des valeurs dans une liste textuelle
			} else {
				if (!valeurChamp.isTextual()) {
					throw new FormeEquipementIncoherenteException("Le champ doit etre de type liste.");
				}

				List<String> valeursPossibles;

				if (formatChamp[BaseDonnees.FORMAT_BASE].contains("<-")) {
					// La liste des valeurs possibles dépend des valeurs des id des equipements d'une catégorie
					// Format : <-categorieExterne[id]
					String categorieExterne = formatChamp[BaseDonnees.FORMAT_BASE].split("<-")[1].split("[")[0];
					valeursPossibles = BaseDonnees.bdd.get("equipements").get(categorieExterne).findValuesAsText("id");
				} else {
					// La liste des valeurs possibles est données après le ":"
					valeursPossibles = Arrays.asList(formatChamp[BaseDonnees.FORMAT_BASE].split(":")[1].split("\\|"));
				}

				if (formatChamp[BaseDonnees.FORMAT_BASE].contains("unique")) {
					// On attend une seule valeur
					if (!valeursPossibles.contains(valeurChamp.asText())) {
						throw new FormeEquipementIncoherenteException("La valeur " + valeurChamp.asText() + " du champ " + champ + " ne fait pas partie des valeurs possibles.");
					}
				} else {
					// On peut avoir plusieurs valeurs
					for(String valeur : valeurChamp.asText().split(",")) {
						if (!valeursPossibles.contains(valeur)) {
							// Une des valeurs ne respecte pas le format
							throw new FormeEquipementIncoherenteException("Une des valeurs ne fait pas partie des valeurs possibles pour le champ " + champ +  ".");
						}
					}
				}
			}
		}
	}



	/**
	 * Vérifier que le champ forme de la base de données est cohérent.
	 * 
	 * @return Le champ forme de la base de données est cohérent.
	 */
	private static void verifierForme() {
		Iterator<String> itCategorie;
		List<String> categories = new LinkedList<>();



		if(!BaseDonnees.bdd.has("forme")
		|| !BaseDonnees.bdd.has("equipements")) {
			throw new FormeBddError("Il manque une section parmi forme et equipements.");
		}
		
		if (!BaseDonnees.bdd.get("forme").has("champs_communs")
		|| !BaseDonnees.bdd.get("forme").get("champs_communs").has("nom")
		|| !BaseDonnees.bdd.get("forme").get("champs_communs").has("description")
		|| !BaseDonnees.bdd.get("forme").get("champs_communs").has("image")
		|| !BaseDonnees.bdd.get("forme").get("champs_communs").has("id")) {
			throw new FormeBddError("Il manque un champ commun parmi nom, description, image et id.");
		}

		itCategorie = ((ObjectNode) BaseDonnees.bdd.get("forme")).fieldNames();
		while (itCategorie.hasNext()) {
			categories.add(itCategorie.next());
		}

		for (String categorie : categories) {
			if(categorie.equals("champs_communs")) {
				for (Map.Entry<String, JsonNode> champ : BaseDonnees.bdd.get("forme").get("champs_communs").properties()) {
					if (champ.getValue().size() != 3
					|| !champ.getValue().get(2).asText().equals("texte")) {
						throw new FormeBddError("Erreur de configuration du champ commun " + champ.getKey() + " : il n'y a pas 3 parametres ou le parametre de type n'est pas texte ou le nom d'affichge est vide.");
					}
				}
			} else {
				if (!BaseDonnees.bdd.get("forme").get(categorie).has("categorie")
				|| !BaseDonnees.bdd.get("forme").get(categorie).has("champs")) {
					throw new FormeBddError("Il manque le champ categorie ou champs a la categorie " + categorie + ".");
				}
	
				for (Map.Entry<String, JsonNode> champ : BaseDonnees.bdd.get("forme").get(categorie).get("champs").properties()) {
					if (champ.getValue().size() != 3
					|| champ.getValue().get(0).asText().length() == 0) {
						throw new FormeBddError("Erreur de configuration de la categorie " + categorie + " : il n'y a pas 3 parametres ou le nom d'affichge est vide.");
					}
	
					String[] typeChamp = champ.getValue().get(2).asText().split("/");

					List<String> categoriesSansCommunsEtCourante = new LinkedList<>(categories);
					categoriesSansCommunsEtCourante.remove("champs_communs");
					categoriesSansCommunsEtCourante.remove(categorie);
					
					if (!typeChamp[BaseDonnees.FORMAT_BASE].matches("texte|nombre|booleen|(unique|multi)((\\:[0-9A-Za-zÀ-ÖØ-öø-ÿ]*(\\|[0-9A-Za-zÀ-ÖØ-öø-ÿ]*)*)|(<-(" + String.join("|", categoriesSansCommunsEtCourante) + ")\\[id\\]))")) {
						throw new FormeBddError("Erreur dans la configuration du type du champ "
										+ champ.getKey() + " de la categorie " + categorie + ".\n"
										+ "Le type n'est pas bon et doit etre parmi texte, nombre, booleen, unique ou multi.\n"
										+ "Pour unique et multi :\n"
										+ "- :listeDesPossibilitesSepareesParUn|\n"
										+ "ou\n"
										+ "- <-autreCategorie[id] pour borner les possibilites aux id des equipements dans une autre categorie");
					}
				}
			}
		}
	}



	/**
	 * Vérifier que le champ équipements de la base de données est cohérent.
	 * Chaque équipement doit être cohérent vis-à-vis de la forme.
	 * Toutes les catégories doivent être présentes même si elles ne contiennent aucun équipement.
	 */
	private static void verifierEquipements() {
		Iterator<String> itCategorie = BaseDonnees.bdd.get("forme").fieldNames();
		String categorie;

		while (itCategorie.hasNext()) {
			categorie = itCategorie.next();

			if (categorie.equals("champs_communs")) {
				continue; // oui c'est sale mais pas envie de mettre un if sur toute la fonction
			}

			if (!BaseDonnees.bdd.get("equipements").has(categorie)) {
				throw new FormeBddError("La categorie " + categorie + " n'est pas presente dans les equipements.");
			}

			for (JsonNode equipement : (ArrayNode) BaseDonnees.bdd.get("equipements").get(categorie)) {
				try {
					BaseDonnees.verifierChampsEquipement((ObjectNode) equipement, categorie);
				} catch (CategorieInexistanteException e) {
					// Ne doit pas arriver
				} catch (FormeEquipementIncoherenteException e) {
					throw new FormeBddError("Un equipement n'a pas la bonne forme.\nEquipement :\n" + equipement, e);
				}
			}
		}
	}



	/**
	 * Rassembler les descriptions de champ généraux et inhérents à la catégorie.
	 * @param categorie Catégorie.
	 * @return Description des champs d'un équipement d'une catégorie.
	 * @throws CategorieInexistanteException
	 */
	public static ObjectNode formeChampsCategorie(String categorie) throws CategorieInexistanteException {
		if (!BaseDonnees.bddOuverte && !BaseDonnees.bddEnCoursOuverture) {
			throw new BddFermeeException();
		}

		if (!BaseDonnees.bdd.get("forme").has(categorie)) {
			throw new CategorieInexistanteException();
		}
		
		ObjectNode champs = (ObjectNode) BaseDonnees.getForme().get("champs_communs");
		Iterator<String> itChamps = BaseDonnees.getForme().get(categorie).get("champs").fieldNames();
		String champ;

		while (itChamps.hasNext()) {
			champ = itChamps.next();
			champs.set(champ, BaseDonnees.getForme().get(categorie).get("champs").get(champ));
		}

		return champs;
	}



	public static String[][] getCategories() {
		String[][] categories = new String[bdd.get("equipements").size()][NB_NOMS_CATEGORIE];

		Iterator<String> itCategories = bdd.get("equipements").fieldNames();
		int i = 0;
		while(itCategories.hasNext()) {
			categories[i][NOM_INTERNE] = itCategories.next();
			categories[i][NOM_AFFICHAGE] = bdd.get("forme").get(categories[i][NOM_INTERNE]).get("categorie").asText();
			i++;
		}

		return categories;
	}

}
