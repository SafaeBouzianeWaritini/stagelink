import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule],
  templateUrl: './login.html'
})
export class LoginComponent {
  private fb = inject(FormBuilder);
  private authService = inject(AuthService);
  private router = inject(Router);

  errorMessage = '';
  isLoading = false;

  loginForm = this.fb.group({
    email: ['', [Validators.required, Validators.email]],
    motDePasse: ['', [Validators.required, Validators.minLength(6)]]
  });

  onSubmit(): void {
    if (this.loginForm.invalid) return;
    this.isLoading = true;
    this.errorMessage = '';

    const { email, motDePasse } = this.loginForm.value;
    this.authService.login({ email: email!, motDePasse: motDePasse! }).subscribe({
      next: (res) => {
        this.isLoading = false;
        if (res.role === 'ROLE_ENTREPRISE') this.router.navigate(['/entreprise']);
        else if (res.role === 'ROLE_ADMIN') this.router.navigate(['/admin']);
        else this.router.navigate(['/offres']);
      },
      error: (err) => {
        this.isLoading = false;
        this.errorMessage = err.error?.message || 'Identifiants invalides.';
      }
    });
  }

  // Remplissage rapide pour la démonstration devant le prof
  fillDemo(email: string, pass: string): void {
    this.loginForm.patchValue({ email, motDePasse: pass });
  }
}
