import java.util.ArrayList;



public class GroupeAgenda extends AgendaAbstrait {
	private ArrayList<Agenda> agendas;



	public GroupeAgenda(String nom) {
		super(nom);

		agendas = new ArrayList<Agenda>();
	}



	public void ajouter(Agenda agenda) {
		if (agenda != null && !agendas.contains(agenda)) {
			agendas.add(agenda);
		}
	}



	@Override
	public void enregistrer(int creneau, String rdv) throws OccupeException{
		String rdvExistant;

		// on verifie que tous les creneaux sont libres
		// si un creneau est occupe, il doit deja contenir le rdv
		for (final Agenda agenda : agendas) {
			try {
				rdvExistant = agenda.getRendezVous(creneau);
			} catch (LibreException e) {
				rdvExistant = rdv;
			}

			if (!rdvExistant.equals(rdv)) {
				throw new OccupeException();
			}
		}

		// on ajoute le rdv dans tous les agendas
		for (final Agenda agenda : agendas) {
			// on peut recuperer l'erreur de rendez-vous deja present, puisque c'est deja le bon
			try {
				agenda.enregistrer(creneau, rdv);
			} catch (OccupeException e) {}
		}
	}



	@Override
	public boolean annuler(int creneau) {
		boolean creneauAnnule = false;

		for (final Agenda agenda : agendas) {
			boolean creneauAnnuleTemp = agenda.annuler(creneau);

			if (creneauAnnuleTemp) {
				creneauAnnule = true;
			}
		}

		return creneauAnnule;
	}



	@Override
	public String getRendezVous(int creneau) throws LibreException {
		ArrayList<String> rdvs = new ArrayList<String>();

		for (final Agenda agenda : agendas) {
			try {
				rdvs.add(agenda.getRendezVous(creneau));
			} catch (LibreException e) {}
		}

		if (rdvs.size() <= 0) {
			throw new LibreException();
		}

		for (final String rdv : rdvs) {
			if (!rdv.equals(rdvs.get(0))) {
				return null;
			}
		}

		return rdvs.get(0);
	}
}
