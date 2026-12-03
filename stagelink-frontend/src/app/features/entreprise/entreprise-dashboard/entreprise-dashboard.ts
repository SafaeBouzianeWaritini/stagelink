import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiService } from '../../../core/services/api.service';
import { Candidature, Offre, StatutCandidature } from '../../../models/stagelink.models';

@Component({
  selector: 'app-entreprise-dashboard',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './entreprise-dashboard.html'
})
export class EntrepriseDashboardComponent implements OnInit {
  private apiService = inject(ApiService);
  private fb = inject(FormBuilder);
  private cdr = inject(ChangeDetectorRef);

  mesOffres: Offre[] = [];
  candidaturesRecues: Candidature[] = [];
  activeTab: 'CANDIDATURES' | 'MES_OFFRES' | 'NOUVELLE_OFFRE' = 'CANDIDATURES';
  successMsg = '';

  offreForm = this.fb.group({
    titre: ['', Validators.required],
    description: ['', Validators.required],
    technologies: ['', Validators.required],
    ville: ['Fès', Validators.required],
    dureeMois: [6, [Validators.required, Validators.min(1)]],
    typeStage: ['PFE', Validators.required],
    dateExpiration: ['', Validators.required]
  });

  ngOnInit(): void {
    this.loadData();
  }

  loadData(): void {
    this.apiService.getMesOffres().subscribe((data) => {
      this.mesOffres = data;
      this.cdr.detectChanges();
    });
    this.apiService.getCandidaturesRecues().subscribe((data) => {
      this.candidaturesRecues = data;
      this.cdr.detectChanges();
    });
  }

  createOffre(): void {
    if (this.offreForm.invalid) return;
    this.apiService.createOffre(this.offreForm.value as any).subscribe({
      next: () => {
        this.successMsg = 'Offre publiée avec succès !';
        this.offreForm.reset({ ville: 'Fès', dureeMois: 6, typeStage: 'PFE' });
        this.loadData();
        this.cdr.detectChanges();
        setTimeout(() => {
          this.successMsg = '';
          this.activeTab = 'MES_OFFRES';
          this.cdr.detectChanges();
        }, 1200);
      }
    });
  }

  changerStatut(candidatureId: number, statut: StatutCandidature): void {
    this.apiService.updateStatutCandidature(candidatureId, statut).subscribe(() => {
      this.loadData();
    });
  }

  toggleOffre(offreId: number): void {
    this.apiService.toggleOffreStatut(offreId).subscribe(() => this.loadData());
  }

  deleteOffre(offreId: number): void {
      if (confirm('Voulez-vous vraiment supprimer cette offre ?')) {
        this.apiService.deleteOffre(offreId).subscribe({
          next: () => {
            this.loadData();
            this.cdr.detectChanges();
          },
          error: (err) => {
            alert(err.error?.message || 'Impossible de supprimer cette offre (elle est peut-être liée à des candidatures ou une soutenance).');
            this.cdr.detectChanges();
          }
        });
      }
    }

  voirCv(fileName?: string): void {
    if (!fileName) return;
    this.apiService.downloadCv(fileName).subscribe((blob) => {
      const url = window.URL.createObjectURL(blob);
      window.open(url, '_blank');
    });
  }
}
