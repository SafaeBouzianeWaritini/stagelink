import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  Candidature,
  DashboardStats,
  Offre,
  OffreRequest,
  Soutenance,
  StatutCandidature,
  TypeStage
} from '../../models/stagelink.models';

@Injectable({
  providedIn: 'root'
})
export class ApiService {
  private readonly BASE_URL = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  // ================= OFFRES =================
  getOffres(keyword?: string, ville?: string, typeStage?: TypeStage | ''): Observable<Offre[]> {
    let params = new HttpParams();
    if (keyword) params = params.set('keyword', keyword);
    if (ville) params = params.set('ville', ville);
    if (typeStage) params = params.set('typeStage', typeStage);
    return this.http.get<Offre[]>(`${this.BASE_URL}/offres`, { params });
  }

  getOffreById(id: number): Observable<Offre> {
    return this.http.get<Offre>(`${this.BASE_URL}/offres/${id}`);
  }

  getMesOffres(): Observable<Offre[]> {
    return this.http.get<Offre[]>(`${this.BASE_URL}/offres/mes-offres`);
  }

  createOffre(data: OffreRequest): Observable<Offre> {
    return this.http.post<Offre>(`${this.BASE_URL}/offres`, data);
  }

  toggleOffreStatut(id: number): Observable<Offre> {
    return this.http.patch<Offre>(`${this.BASE_URL}/offres/${id}/toggle-statut`, {});
  }

  deleteOffre(id: number): Observable<void> {
    return this.http.delete<void>(`${this.BASE_URL}/offres/${id}`);
  }

  // ================= CANDIDATURES =================
  postuler(offreId: number, lettreMotivation: string, cvFile: File | null): Observable<Candidature> {
    const formData = new FormData();
    formData.append('offreId', offreId.toString());
    formData.append('lettreMotivation', lettreMotivation);
    if (cvFile) {
      formData.append('cv', cvFile);
    }
    return this.http.post<Candidature>(`${this.BASE_URL}/candidatures`, formData);
  }

  getMesCandidatures(): Observable<Candidature[]> {
    return this.http.get<Candidature[]>(`${this.BASE_URL}/candidatures/mes-candidatures`);
  }

  getCandidaturesRecues(): Observable<Candidature[]> {
    return this.http.get<Candidature[]>(`${this.BASE_URL}/candidatures/recues`);
  }

  updateStatutCandidature(id: number, statut: StatutCandidature): Observable<Candidature> {
    const params = new HttpParams().set('statut', statut);
    return this.http.patch<Candidature>(`${this.BASE_URL}/candidatures/${id}/statut`, {}, { params });
  }

  downloadCv(fileName: string): Observable<Blob> {
    return this.http.get(`${this.BASE_URL}/candidatures/cv/${fileName}`, { responseType: 'blob' });
  }

  // ================= ADMIN & SOUTENANCES =================
  getAdminStats(): Observable<DashboardStats> {
    return this.http.get<DashboardStats>(`${this.BASE_URL}/admin/stats`);
  }

  getCandidaturesAcceptees(): Observable<Candidature[]> {
    return this.http.get<Candidature[]>(`${this.BASE_URL}/admin/candidatures-acceptees`);
  }

  getSoutenances(): Observable<Soutenance[]> {
    return this.http.get<Soutenance[]>(`${this.BASE_URL}/admin/soutenances`);
  }

  planifierSoutenance(data: { candidatureId: number; dateSoutenance: string; salle: string; jury: string }): Observable<Soutenance> {
    return this.http.post<Soutenance>(`${this.BASE_URL}/admin/soutenances`, data);
  }

  attribuerNote(soutenanceId: number, note: number): Observable<Soutenance> {
    const params = new HttpParams().set('note', note.toString());
    return this.http.patch<Soutenance>(`${this.BASE_URL}/admin/soutenances/${soutenanceId}/note`, {}, { params });
  }
}