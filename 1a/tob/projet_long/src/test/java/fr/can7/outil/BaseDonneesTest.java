package fr.can7.outil;

import org.junit.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import fr.can7.outil.exceptions.BddOuverteException;
import fr.can7.outil.exceptions.IdExistantException;
import fr.can7.outil.exceptions.IdInexistantException;

import static org.junit.Assert.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.nio.file.Paths;



public class BaseDonneesTest {

	public static final String jsonVenu = "{\n" + //
					"\t\"nom\": \"DBX Venu360\",\n" + //
					"\t\"description\": \"\",\n" + //
					"\t\"image\": \"\",\n" + //
					"\t\"id\": \"venu360\",\n" + //
					"\t\"nb_canaux_out\": 6,\n" + //
					"\t\"puissance\": 18,\n" + //
					"\t\"gain\": 22\n" + //
					"}";
	
	public static final String jsonF15 = "{\n" + //
					"\t\"nom\": \"Martin F15+\",\n" + //
					"\t\"description\": \"\",\n" + //
					"\t\"image\": \"\",\n" + //
					"\t\"id\": \"f15plus\",\n" + //
					"\t\"type\": \"Passif\",\n" + //
					"\t\"impedance\": 8,\n" + //
					"\t\"puissance\": 400,\n" + //
					"\t\"freq_min\": 55,\n" + //
					"\t\"freq_max\": 18000\n" + //
					"}";

	public static final String jsonBeam = "{\n" + //
					"\t\"nom\": \"Beam 200\",\n" + //
					"\t\"description\": \"\",\n" + //
					"\t\"image\": \"\",\n" + //
					"\t\"id\": \"beam200\",\n" + //
					"\t\"alim\": \"PowerCon\",\n" + //
					"\t\"in3\": true,\n" + //
					"\t\"in5\": false,\n" + //
					"\t\"out3\": true,\n" + //
					"\t\"out5\": false,\n" + //
					"\t\"nb_adresses_dmx\": 20,\n" + //
					"\t\"puissance\": 300\n" + //
					"}";
	
	public static final String jsonBeamModif = "{\n" + //
					"\t\"nom\": \"Beam 200012242\",\n" + //
					"\t\"description\": \"Une lumiere\",\n" + //
					"\t\"image\": \"\",\n" + //
					"\t\"id\": \"beam200\",\n" + //
					"\t\"alim\": \"PowerConTrue1\",\n" + //
					"\t\"in3\": true,\n" + //
					"\t\"in5\": false,\n" + //
					"\t\"out3\": true,\n" + //
					"\t\"out5\": false,\n" + //
					"\t\"nb_adresses_dmx\": 20,\n" + //
					"\t\"puissance\": 300\n" + //
					"}";

	@Before
	public void ouvrirBdd () throws IOException, BddOuverteException {
		Files.copy(BaseDonneesTest.class.getResourceAsStream("/bdd.json"), Paths.get("bdd_test.json"), StandardCopyOption.REPLACE_EXISTING);
		BaseDonnees.ouvrir("bdd_test.json");
	}



	@Test
	public void testAjouterEquipements () throws Exception {
		BaseDonnees.ajouterEquipement((ObjectNode) new ObjectMapper().readTree(jsonVenu), "processeurs");
		BaseDonnees.ajouterEquipement((ObjectNode) new ObjectMapper().readTree(jsonF15), "enceintes");
		assertTrue(BaseDonnees.getEquipements().get("processeurs").get(0).get("id").asText().equals("venu360"));
		assertTrue(BaseDonnees.getEquipements().get("enceintes").get(2).get("id").asText().equals("f15plus"));
	}



	@Test(expected = IdExistantException.class)
	public void testAjouterEquipementsIdExistant () throws Exception {
		BaseDonnees.ajouterEquipement((ObjectNode) new ObjectMapper().readTree(jsonBeam), "lumieres");
	}



	@Test
	public void testModifierEquipement () throws Exception {
		BaseDonnees.modifierEquipement((ObjectNode) new ObjectMapper().readTree(jsonBeamModif));
		assertTrue(BaseDonnees.getEquipements().get("lumieres").get(0).get("alim").asText().equals("PowerConTrue1"));
	}



	@Test(expected = IdInexistantException.class)
	public void testModifierEquipementIdInexistant () throws Exception {
		BaseDonnees.modifierEquipement((ObjectNode) new ObjectMapper().readTree(jsonF15));
	}



	@Test
	public void testSupprimerEquipement () throws IdInexistantException, IOException {
		BaseDonnees.supprimerEquipement("beam200");
		assertTrue(BaseDonnees.getEquipements().get("lumieres").size() == 0);
	}



	@Test(expected = IdInexistantException.class)
	public void testSupprimerEquipementIdInexistant () throws IdInexistantException {
		BaseDonnees.supprimerEquipement("toto");
	}



	@After
	public void fermerBdd () throws IOException {
		BaseDonnees.fermer();
		Files.delete(Paths.get("bdd_test.json"));
	}
}
