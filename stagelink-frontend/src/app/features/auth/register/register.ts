import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';
import { Role } from '../../../models/stagelink.models';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule],
  templateUrl: './register.html'
})
export class RegisterComponent {
  private fb = inject(FormBuilder);
  private authService = inject(AuthService);
  private router = inject(Router);

  selectedRole: Role = 'ROLE_ETUDIANT';
  errorMessage = '';
  isLoading = false;

  registerForm = this.fb.group({
    nom: ['', Validators.required],
    prenom: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    motDePasse: ['', [Validators.required, Validators.minLength(6)]],
    // Champs Étudiant
    filiere: ['Ingénierie Logicielle & IA'],
    niveauEtude: ['Cycle Ingénieur'],
    telephone: [''],
    // Champs Entreprise
    nomEntreprise: [''],
    secteurActivite: [''],
    adresse: [''],
    siteWeb: ['']
  });

  setRole(role: Role): void {
    this.selectedRole = role;
  }

  onSubmit(): void {
    if (this.registerForm.invalid) return;
    this.isLoading = true;
    this.errorMessage = '';

    const payload: any = {
      ...this.registerForm.value,
      role: this.selectedRole
    };

    this.authService.register(payload).subscribe({
      next: (res) => {
        this.isLoading = false;
        this.router.navigate([res.role === 'ROLE_ENTREPRISE' ? '/entreprise' : '/offres']);
      },
      error: (err) => {
        this.isLoading = false;
        this.errorMessage = err.error?.message || "Erreur lors de l'inscription.";
      }
    });
  }
}
