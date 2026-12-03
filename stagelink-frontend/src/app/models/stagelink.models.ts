export type Role = 'ROLE_ETUDIANT' | 'ROLE_ENTREPRISE' | 'ROLE_ADMIN';
export type TypeStage = 'INITIATION' | 'PERFECTIONNEMENT' | 'PFE';
export type StatutCandidature = 'EN_ATTENTE' | 'ENTRETIEN' | 'ACCEPTEE' | 'REFUSEE';

export interface AuthResponse {
  token: string;
  id: number;
  nom: string;
  prenom: string;
  email: string;
  role: Role;
}

export interface RegisterRequest {
  nom: string;
  prenom: string;
  email: string;
  motDePasse: string;
  role: Role;
  filiere?: string;
  niveauEtude?: string;
  telephone?: string;
  nomEntreprise?: string;
  secteurActivite?: string;
  adresse?: string;
  siteWeb?: string;
}

export interface Offre {
  id: number;
  titre: string;
  description: string;
  technologies: string;
  ville: string;
  dureeMois: number;
  typeStage: TypeStage;
  dateExpiration: string;
  active: boolean;
  datePublication: string;
  entreprise: {
    id: number;
    nomEntreprise: string;
    secteurActivite: string;
    ville?: string;
    adresse?: string;
    siteWeb?: string;
  };
}

export interface OffreRequest {
  titre: string;
  description: string;
  technologies: string;
  ville: string;
  dureeMois: number;
  typeStage: TypeStage;
  dateExpiration: string;
}

export interface Soutenance {
  id: number;
  dateSoutenance: string;
  salle: string;
  jury: string;
  noteFinale?: number;
  candidature?: Candidature;
}

export interface Candidature {
  id: number;
  lettreMotivation: string;
  statut: StatutCandidature;
  datePostulation: string;
  etudiant: {
    id: number;
    nom: string;
    prenom: string;
    email: string;
    filiere: string;
    niveauEtude: string;
    telephone?: string;
    cvPath?: string;
  };
  offre: Offre;
  soutenance?: Soutenance;
}

export interface DashboardStats {
  totalOffres: number;
  totalCandidatures: number;
  totalEtudiants: number;
  totalEntreprises: number;
  totalSoutenances: number;
  candidaturesParStatut: { [key: string]: number };
  offresParType: { [key: string]: number };
}