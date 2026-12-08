package n7.monopoly.serveur.entites;

public enum TypeCase {
    PROPRIETE(0),
    CHANCE(1),
    COMMUNAUTE(2),
    TAXE(3),
    DEPART(4),
    PRISON(5),
    ALLER_PRISON(6),
    PARC_GRATUIT(7),
    GARE(8),
    COMPAGNIE(9);

    public final int value;

    TypeCase(int value) {
        this.value = value;
    }
}