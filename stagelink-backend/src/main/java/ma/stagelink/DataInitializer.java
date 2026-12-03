package ma.stagelink;

import lombok.RequiredArgsConstructor;
import ma.stagelink.entities.*;
import ma.stagelink.enums.Role;
import ma.stagelink.enums.TypeStage;
import ma.stagelink.repositories.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Initialise automatiquement un jeu de données réaliste au démarrage
 * si la base de données est vide (Admin, Entreprises, Étudiant et Offres de stage).
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UtilisateurRepository utilisateurRepository;
    private final AdminRepository adminRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final EtudiantRepository etudiantRepository;
    private final OffreRepository offreRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (utilisateurRepository.count() > 0) {
            return; // Données déjà initialisées
        }

        // 1. Création de l'Administrateur pédagogique
        Admin admin = Admin.builder()
                .nom("Bennani")
                .prenom("Karim")
                .email("admin@stagelink.ma")
                .motDePasse(passwordEncoder.encode("admin123"))
                .role(Role.ROLE_ADMIN)
                .departement("Génie Informatique & IA")
                .build();
        adminRepository.save(admin);

        // 2. Création de deux Entreprises partenaires
        Entreprise capgemini = Entreprise.builder()
                .nom("Alami")
                .prenom("Sara")
                .email("rh@techcorp.ma")
                .motDePasse(passwordEncoder.encode("entreprise123"))
                .role(Role.ROLE_ENTREPRISE)
                .nomEntreprise("TechCorp Maroc")
                .secteurActivite("Ingénierie Logicielle & Cloud")
                .adresse("Fès Shore, Fès")
                .siteWeb("https://techcorp.ma")
                .build();
        entrepriseRepository.save(capgemini);

        Entreprise dataPulse = Entreprise.builder()
                .nom("Tazi")
                .prenom("Youssef")
                .email("contact@datapulse.ma")
                .motDePasse(passwordEncoder.encode("entreprise123"))
                .role(Role.ROLE_ENTREPRISE)
                .nomEntreprise("DataPulse AI")
                .secteurActivite("Intelligence Artificielle & Big Data")
                .adresse("Technopark, Rabat")
                .siteWeb("https://datapulse.ma")
                .build();
        entrepriseRepository.save(dataPulse);

        // 3. Création d'un Étudiant de démonstration
        Etudiant etudiant = Etudiant.builder()
                .nom("El Idrissi")
                .prenom("Salma")
                .email("etudiant@stagelink.ma")
                .motDePasse(passwordEncoder.encode("etudiant123"))
                .role(Role.ROLE_ETUDIANT)
                .filiere("Ingénierie Logicielle & Intelligence Artificielle")
                .niveauEtude("5ème année (Cycle Ingénieur)")
                .telephone("0612345678")
                .build();
        etudiantRepository.save(etudiant);

        // 4. Création d'offres de stage réalistes
        offreRepository.save(Offre.builder()
                .titre("Développeur Full-Stack Spring Boot / Angular (PFE)")
                .description("Conception et développement d'une plateforme SaaS de gestion des ressources humaines avec architecture microservices et tableaux de bord temps réel.")
                .technologies("Java 21, Spring Boot, Angular, MySQL, Docker")
                .ville("Fès")
                .dureeMois(6)
                .typeStage(TypeStage.PFE)
                .dateExpiration(LocalDate.now().plusMonths(2))
                .active(true)
                .entreprise(capgemini)
                .build());

        offreRepository.save(Offre.builder()
                .titre("Data Scientist / Ingénieur NLP & Machine Learning")
                .description("Développement d'un moteur d'analyse de sentiments multilingue et déploiement d'APIs prédictives.")
                .technologies("Python, FastAPI, Scikit-learn, LangChain")
                .ville("Rabat")
                .dureeMois(4)
                .typeStage(TypeStage.PFE)
                .dateExpiration(LocalDate.now().plusMonths(3))
                .active(true)
                .entreprise(dataPulse)
                .build());

        offreRepository.save(Offre.builder()
                .titre("Stage d'Initiation en Développement Web")
                .description("Participation à la refonte du portail client et intégration d'APIs REST.")
                .technologies("HTML, CSS, TypeScript, Angular")
                .ville("Fès")
                .dureeMois(2)
                .typeStage(TypeStage.INITIATION)
                .dateExpiration(LocalDate.now().plusMonths(1))
                .active(true)
                .entreprise(capgemini)
                .build());

        System.out.println("✅ Données initiales StageLink insérées avec succès !");
    }
}
