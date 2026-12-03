package ma.stagelink.exceptions;

/**
 * Exception levée lorsqu'une entité (Offre, Candidature, Utilisateur...) est introuvable en base.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
