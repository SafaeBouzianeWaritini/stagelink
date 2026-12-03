import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { Chart, registerables } from 'chart.js';
import { ApiService } from '../../../core/services/api.service';
import { Candidature, DashboardStats, Soutenance } from '../../../models/stagelink.models';

Chart.register(...registerables);

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FormsModule],
  templateUrl: './admin-dashboard.html'
})
export class AdminDashboardComponent implements OnInit {
  private apiService = inject(ApiService);
  private fb = inject(FormBuilder);
  private cdr = inject(ChangeDetectorRef);

  stats: DashboardStats | null = null;
  candidaturesAcceptees: Candidature[] = [];
  soutenances: Soutenance[] = [];
  feedbackMsg = '';

  soutenanceForm = this.fb.group({
    candidatureId: ['', Validators.required],
    dateSoutenance: ['', Validators.required],
    salle: ['Amphi A / Salle B12', Validators.required],
    jury: ['Pr. Alami, Pr. Bennani', Validators.required]
  });

  ngOnInit(): void {
    this.loadAll();
  }

  loadAll(): void {
    this.apiService.getAdminStats().subscribe((data) => {
      this.stats = data;
      this.cdr.detectChanges();
      setTimeout(() => this.renderCharts(data), 100);
    });
    this.apiService.getCandidaturesAcceptees().subscribe((data) => {
      this.candidaturesAcceptees = data;
      this.cdr.detectChanges();
    });
    this.apiService.getSoutenances().subscribe((data) => {
      this.soutenances = data;
      this.cdr.detectChanges();
    });
  }

  planifier(): void {
    if (this.soutenanceForm.invalid) return;
    const raw = this.soutenanceForm.value;
    this.apiService
      .planifierSoutenance({
        candidatureId: Number(raw.candidatureId),
        dateSoutenance: raw.dateSoutenance!,
        salle: raw.salle!,
        jury: raw.jury!
      })
      .subscribe({
        next: () => {
          this.feedbackMsg = 'Soutenance planifiée avec succès !';
          this.soutenanceForm.reset({ salle: 'Amphi A / Salle B12', jury: 'Pr. Alami, Pr. Bennani' });
          this.loadAll();
          this.cdr.detectChanges();
          setTimeout(() => {
            this.feedbackMsg = '';
            this.cdr.detectChanges();
          }, 3000);
        },
        error: (err) => alert(err.error?.message || 'Erreur lors de la planification.')
      });
  }

  noter(soutenanceId: number, noteStr: string): void {
    const note = parseFloat(noteStr);
    if (isNaN(note) || note < 0 || note > 20) {
      alert('Veuillez saisir une note valide entre 0 et 20.');
      return;
    }
    this.apiService.attribuerNote(soutenanceId, note).subscribe({
      next: () => {
        this.feedbackMsg = 'Note enregistrée avec succès !';
        this.loadAll();
        this.cdr.detectChanges();
        setTimeout(() => {
          this.feedbackMsg = '';
          this.cdr.detectChanges();
        }, 3000);
      },
      error: (err) => alert(err.error?.message || "Erreur lors de l'attribution de la note.")
    });
  }

  private renderCharts(stats: DashboardStats): void {
    const statutCanvas = document.getElementById('statutChart') as HTMLCanvasElement;
    if (statutCanvas) {
      Chart.getChart(statutCanvas)?.destroy();
      new Chart(statutCanvas, {
        type: 'doughnut',
        data: {
          labels: Object.keys(stats.candidaturesParStatut),
          datasets: [
            {
              data: Object.values(stats.candidaturesParStatut),
              backgroundColor: ['#f59e0b', '#3b82f6', '#10b981', '#ef4444']
            }
          ]
        },
        options: { responsive: true, plugins: { legend: { position: 'bottom' } } }
      });
    }

    const typeCanvas = document.getElementById('typeChart') as HTMLCanvasElement;
    if (typeCanvas) {
      Chart.getChart(typeCanvas)?.destroy();
      new Chart(typeCanvas, {
        type: 'bar',
        data: {
          labels: Object.keys(stats.offresParType),
          datasets: [
            {
              label: "Nombre d'offres",
              data: Object.values(stats.offresParType),
              backgroundColor: '#4f46e5',
              borderRadius: 6
            }
          ]
        },
        options: { responsive: true, plugins: { legend: { display: false } } }
      });
    }
  }
}
