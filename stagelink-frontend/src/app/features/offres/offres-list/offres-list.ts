import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService } from '../../../core/services/api.service';
import { AuthService } from '../../../core/services/auth.service';
import { Candidature, Offre, TypeStage } from '../../../models/stagelink.models';

@Component({
  selector: 'app-offres-list',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule],
  templateUrl: './offres-list.html'
})
export class OffresListComponent implements OnInit {
  private apiService = inject(ApiService);
  private fb = inject(FormBuilder);
  private router = inject(Router);
  private cdr = inject(ChangeDetectorRef);
  authService = inject(AuthService);

  offres: Offre[] = [];
  mesCandidatures: Candidature[] = [];
  activeTab: 'CATALOGUE' | 'MES_CANDIDATURES' = 'CATALOGUE';

  // Filtres de recherche
  keyword = '';
  ville = '';
  typeStage: TypeStage | '' = '';

  // Modal de candidature
  selectedOffre: Offre | null = null;
  selectedCvFile: File | null = null;
  isSubmitting = false;
  feedbackMessage = '';
  feedbackType: 'success' | 'error' = 'success';

  candidatureForm = this.fb.group({
    lettreMotivation: ['', [Validators.required, Validators.minLength(20)]]
  });

  ngOnInit(): void {
    this.loadOffres();
    const role = this.authService.userRole();
    if (role === 'ROLE_ETUDIANT') {
      this.loadMesCandidatures();
    }
  }

  loadOffres(): void {
    this.apiService.getOffres(this.keyword, this.ville, this.typeStage).subscribe({
      next: (data) => {
        this.offres = data;
        this.cdr.detectChanges();
      },
      error: (err) => console.error('Erreur chargement offres', err)
    });
  }

  loadMesCandidatures(): void {
    this.apiService.getMesCandidatures().subscribe({
      next: (data) => {
        this.mesCandidatures = data;
        this.cdr.detectChanges();
      },
      error: (err) => console.error('Erreur chargement candidatures', err)
    });
  }

  resetFilters(): void {
    this.keyword = '';
    this.ville = '';
    this.typeStage = '';
    this.loadOffres();
  }

  openPostulerModal(offre: Offre): void {
    if (!this.authService.isAuthenticated()) {
      this.router.navigate(['/login']);
      return;
    }
    this.selectedOffre = offre;
    this.selectedCvFile = null;
    this.feedbackMessage = '';
    this.candidatureForm.reset();
    this.cdr.detectChanges();
  }

  closeModal(): void {
    this.selectedOffre = null;
    this.cdr.detectChanges();
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length > 0) {
      this.selectedCvFile = input.files[0];
    }
  }

  submitCandidature(): void {
    if (!this.selectedOffre || this.candidatureForm.invalid) return;
    this.isSubmitting = true;
    this.feedbackMessage = '';

    const lettre = this.candidatureForm.value.lettreMotivation!;
    this.apiService.postuler(this.selectedOffre.id, lettre, this.selectedCvFile).subscribe({
      next: () => {
        this.isSubmitting = false;
        this.feedbackType = 'success';
        this.feedbackMessage = 'Votre candidature a été transmise avec succès !';
        this.loadMesCandidatures();
        this.cdr.detectChanges();
        setTimeout(() => this.closeModal(), 1500);
      },
      error: (err) => {
        this.isSubmitting = false;
        this.feedbackType = 'error';
        this.feedbackMessage = err.error?.message || 'Impossible de soumettre la candidature.';
        this.cdr.detectChanges();
      }
    });
  }

  getTechList(techs: string): string[] {
    return techs ? techs.split(',').map((t) => t.trim()) : [];
  }
}
