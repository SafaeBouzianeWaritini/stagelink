# StageLink : Plateforme Web de Gestion des Stages et Soutenances

Application web full-stack permettant de centraliser et simplifier la gestion des stages (Initiation, PFA, PFE), le suivi des candidatures et l'organisation des soutenances au sein d'une formation d'ingénieurs.

## Architecture & Technologies

* **Backend :** Spring Boot (Java), API REST (`AuthController`, `OffreController`, `CandidatureController`, `AdminController`), services métier (`@Transactional`) et JPA / Hibernate.
* **Frontend :** Angular (mode Zoneless) / TypeScript, formulaires réactifs, gestion d'état (`ChangeDetectorRef`) et graphiques dynamiques avec **Chart.js**.
* **Base de données & outils :** MySQL (phpMyAdmin / XAMPP), Eclipse IDE, Visual Studio Code et Git.

## Fonctionnalités Principales

* **Authentification & Rôles :** inscription et connexion selon le profil (`Étudiant`, `Entreprise`, `Administrateur`).
* **Espace Étudiant :** consultation et filtrage multicritères des offres (mot-clé, ville, type de stage), dépôt de candidature avec lettre de motivation et CV PDF (contrôle anti-doublon), suivi des statuts (`EN_ATTENTE`, `ENTRETIEN`, `ACCEPTEE`, `REFUSEE`), détails de soutenance et note finale.
* **Espace Entreprise :** publication d'offres, activation/clôture et suppression d'offres, consultation des candidatures reçues et des CV PDF, et mise à jour des statuts candidats.
* **Espace Administrateur :** tableau de bord avec indicateurs clés et graphiques Chart.js, planification des soutenances (date/heure, salle, jury) pour les candidatures acceptées non planifiées et notation sur 20.

## Structure du Dépôt

```text
StageLink/
├── stagelink-backend/   # API REST Spring Boot & entités JPA
├── stagelink-frontend/  # Application web Angular (mode Zoneless)
└── .gitignore
