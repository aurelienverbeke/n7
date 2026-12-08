package fr.can7.outil;

import fr.can7.outil.catalogue.Equipement;
import fr.can7.outil.exceptions.CategorieInexistanteException;
import fr.can7.outil.exceptions.FormeEquipementIncoherenteException;

import org.junit.*;
import static org.junit.Assert.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;



public class EquipementTest {

	private Equipement lumiere;
	private Equipement enceintePassive;
	private Equipement enceinteActive;
	private Equipement ampli;



	@Before
	public void setUp () throws IOException, CategorieInexistanteException {
		Files.copy(EquipementTest.class.getResourceAsStream("/bdd.json"), Paths.get("bdd_test.json"), StandardCopyOption.REPLACE_EXISTING);
		BaseDonnees.ouvrir("bdd_test.json");

		// Creer un équipement
		lumiere = new Equipement((ObjectNode) BaseDonnees.getEquipements().get("lumieres").get(0), "lumieres");
		enceintePassive = new Equipement((ObjectNode) BaseDonnees.getEquipements().get("enceintes").get(0), "enceintes");
		enceinteActive = new Equipement((ObjectNode) BaseDonnees.getEquipements().get("enceintes").get(1), "enceintes");
		ampli = new Equipement((ObjectNode) BaseDonnees.getEquipements().get("amplis").get(0), "amplis");
	}



	@Test
	public void testGetCategorie () {
		assertTrue(lumiere.getCategorie().equals("lumieres"));
		assertTrue(enceintePassive.getCategorie().equals("enceintes"));
		assertTrue(enceinteActive.getCategorie().equals("enceintes"));
		assertTrue(ampli.getCategorie().equals("amplis"));
	}

	@Test
	public void testGetCaracteristiques () {
		assertTrue(lumiere.getCaracteristiques().equals((ObjectNode) BaseDonnees.getEquipements().get("lumieres").get(0)));
		assertTrue(enceintePassive.getCaracteristiques().equals((ObjectNode) BaseDonnees.getEquipements().get("enceintes").get(0)));
		assertTrue(enceinteActive.getCaracteristiques().equals((ObjectNode) BaseDonnees.getEquipements().get("enceintes").get(1)));
		assertTrue(ampli.getCaracteristiques().equals((ObjectNode) BaseDonnees.getEquipements().get("amplis").get(0)));
	}



	@Test
	public void testModifier () throws IOException, FormeEquipementIncoherenteException {
		ObjectNode modifsLumiere = (ObjectNode) new ObjectMapper().readTree("{\"in3\": false, \"nom\": \"GrosTrucQuiBouge\", \"id\": \"idlumiere\"}");
		lumiere.modifier(modifsLumiere);
		assertTrue(lumiere.getCaracteristiques().get("in3").asBoolean() == false);
		assertTrue(lumiere.getCaracteristiques().get("nom").asText().equals("GrosTrucQuiBouge"));
		assertTrue(lumiere.getCaracteristiques().get("id").asText().equals("beam200"));
		assertTrue(lumiere.getCaracteristiques().get("out5").asBoolean() == false);
		assertTrue(lumiere.getCaracteristiques().get("puissance").asInt() == 300);
	}



	@After
	public void fermerBdd () throws IOException {
		BaseDonnees.fermer();
		Files.delete(Paths.get("bdd_test.json"));
	}
}