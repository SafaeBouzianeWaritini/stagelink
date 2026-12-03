package ma.stagelink.exceptions;

/**
 * Exception levée lorsqu'une règle métier n'est pas respectée
 * (ex: email déjà utilisé, double candidature à la même offre, fichier non PDF).
 */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}