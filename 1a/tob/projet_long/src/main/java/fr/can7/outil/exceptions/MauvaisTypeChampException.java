package fr.can7.outil.exceptions;

public class MauvaisTypeChampException extends RuntimeException {

        public MauvaisTypeChampException() {
                super("Le type de champ propose ne fait pas partie des valeurs possibles (nombre, texte, booleen, unique, multi)");
        }

}
