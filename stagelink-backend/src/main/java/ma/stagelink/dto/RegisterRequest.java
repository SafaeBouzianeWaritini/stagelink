package ma.stagelink.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import ma.stagelink.enums.Role;

@Data
public class RegisterRequest {

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    private String prenom;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Format d'email invalide")
    private String email;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 6, message = "Le mot de passe doit contenir au moins 6 caractères")
    private String motDePasse;

    @NotNull(message = "Le rôle est obligatoire")
    private Role role; // ROLE_ETUDIANT ou ROLE_ENTREPRISE

    // Champs spécifiques Etudiant
    private String filiere;
    private String niveauEtude;
    private String telephone;

    // Champs spécifiques Entreprise
    private String nomEntreprise;
    private String secteurActivite;
    private String adresse;
    private String siteWeb;
}
