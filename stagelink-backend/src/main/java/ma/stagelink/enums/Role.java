package ma.stagelink.enums;

/**
 * Définit les rôles des utilisateurs dans l'application StageLink.
 * Utilisé par Spring Security pour le contrôle d'accès basé sur les rôles (RBAC).
 */
public enum Role {
    ROLE_ETUDIANT,
    ROLE_ENTREPRISE,
    ROLE_ADMIN
}
