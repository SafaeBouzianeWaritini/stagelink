import { Routes } from '@angular/router';
import { LoginComponent } from './features/auth/login/login';
import { RegisterComponent } from './features/auth/register/register';
import { OffresListComponent } from './features/offres/offres-list/offres-list';
import { EntrepriseDashboardComponent } from './features/entreprise/entreprise-dashboard/entreprise-dashboard';
import { AdminDashboardComponent } from './features/admin/admin-dashboard/admin-dashboard';
import { roleGuard } from './core/guards/role.guard';

export const routes: Routes = [
  { path: '', redirectTo: 'offres', pathMatch: 'full' },
  { path: 'offres', component: OffresListComponent },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  {
    path: 'entreprise',
    component: EntrepriseDashboardComponent,
    canActivate: [roleGuard(['ROLE_ENTREPRISE'])]
  },
  {
    path: 'admin',
    component: AdminDashboardComponent,
    canActivate: [roleGuard(['ROLE_ADMIN'])]
  },
  { path: '**', redirectTo: 'offres' }
];
