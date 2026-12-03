package ma.stagelink.services;

import lombok.RequiredArgsConstructor;
import ma.stagelink.dto.AuthResponse;
import ma.stagelink.dto.LoginRequest;
import ma.stagelink.dto.RegisterRequest;
import ma.stagelink.entities.Entreprise;
import ma.stagelink.entities.Etudiant;
import ma.stagelink.entities.Utilisateur;
import ma.stagelink.enums.Role;
import ma.stagelink.exceptions.BusinessException;
import ma.stagelink.repositories.EntrepriseRepository;
import ma.stagelink.repositories.EtudiantRepository;
import ma.stagelink.repositories.UtilisateurRepository;
import ma.stagelink.security.CustomUserDetailsService;
import ma.stagelink.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service gérant l'inscription (polymorphique selon le rôle) et l'authentification JWT.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final EtudiantRepository etudiantRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (utilisateurRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Cet email est déjà utilisé par un autre compte.");
        }

        if (request.getRole() == Role.ROLE_ADMIN) {
            throw new BusinessException("La création d'un compte administrateur n'est pas autorisée via l'inscription publique.");
        }

        Utilisateur savedUser;

        if (request.getRole() == Role.ROLE_ETUDIANT) {
            if (request.getFiliere() == null || request.getFiliere().isBlank() ||
                request.getNiveauEtude() == null || request.getNiveauEtude().isBlank()) {
                throw new BusinessException("La filière et le niveau d'étude sont obligatoires pour un étudiant.");
            }
            Etudiant etudiant = Etudiant.builder()
                    .nom(request.getNom())
                    .prenom(request.getPrenom())
                    .email(request.getEmail())
                    .motDePasse(passwordEncoder.encode(request.getMotDePasse()))
                    .role(Role.ROLE_ETUDIANT)
                    .filiere(request.getFiliere())
                    .niveauEtude(request.getNiveauEtude())
                    .telephone(request.getTelephone())
                    .build();
            savedUser = etudiantRepository.save(etudiant);
        } else {
            if (request.getNomEntreprise() == null || request.getNomEntreprise().isBlank() ||
                request.getSecteurActivite() == null || request.getSecteurActivite().isBlank()) {
                throw new BusinessException("Le nom de l'entreprise et le secteur d'activité sont obligatoires.");
            }
            Entreprise entreprise = Entreprise.builder()
                    .nom(request.getNom())
                    .prenom(request.getPrenom())
                    .email(request.getEmail())
                    .motDePasse(passwordEncoder.encode(request.getMotDePasse()))
                    .role(Role.ROLE_ENTREPRISE)
                    .nomEntreprise(request.getNomEntreprise())
                    .secteurActivite(request.getSecteurActivite())
                    .adresse(request.getAdresse())
                    .siteWeb(request.getSiteWeb())
                    .build();
            savedUser = entrepriseRepository.save(entreprise);
        }

        UserDetails userDetails = userDetailsService.loadUserByUsername(savedUser.getEmail());
        String jwtToken = jwtService.generateToken(userDetails, savedUser.getRole().name());

        return AuthResponse.builder()
                .token(jwtToken)
                .id(savedUser.getId())
                .nom(savedUser.getNom())
                .prenom(savedUser.getPrenom())
                .email(savedUser.getEmail())
                .role(savedUser.getRole())
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getMotDePasse())
        );

        Utilisateur user = utilisateurRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BusinessException("Utilisateur introuvable."));

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String jwtToken = jwtService.generateToken(userDetails, user.getRole().name());

        return AuthResponse.builder()
                .token(jwtToken)
                .id(user.getId())
                .nom(user.getNom())
                .prenom(user.getPrenom())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }
}
