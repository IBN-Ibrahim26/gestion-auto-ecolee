package autoecole.exceptions;

/** Notre exception : on l'utilise quand une règle n'est pas respectée. */
public class AutoEcoleException extends Exception {

    public AutoEcoleException(String message) {
        super(message);
    }
}
