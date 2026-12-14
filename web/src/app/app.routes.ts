import { Routes } from '@angular/router';
import { Welcome } from './pages/welcome/welcome';
import { Login } from './pages/login/login';
import { Register } from './pages/register/register';
import { ProRegister } from './pages/pro-register/pro-register';
import { ProPending } from './pages/pro-pending/pro-pending';
import { ForgotPassword } from './pages/forgot-password/forgot-password';
import { Dashboard } from './pages/dashboard/dashboard';
import { authGuard, roleGuard } from './services/auth.guard';

export const routes: Routes = [
  { path: '', component: Welcome, pathMatch: 'full' },
  { path: 'login', component: Login },
  { path: 'register', component: Register },
  { path: 'pro/register', component: ProRegister },
  { path: 'pro/pending', component: ProPending },
  { path: 'forgot-password', component: ForgotPassword },
  { path: 'dashboard', component: Dashboard, canActivate: [authGuard] },
  { path: 'professional', loadComponent: () => import('./pages/professional-workspace/professional-workspace').then((module) => module.ProfessionalWorkspace), canActivate: [authGuard, roleGuard('COACH')] },
  { path: 'professional/nutrition', loadComponent: () => import('./pages/professional-workspace/professional-workspace').then((module) => module.ProfessionalWorkspace), canActivate: [authGuard, roleGuard('NUTRITIONNISTE')] },
  { path: 'journal', loadComponent: () => import('./pages/journal/journal').then((module) => module.Journal), canActivate: [authGuard, roleGuard('CLIENT')] },
  { path: 'client/care', loadComponent: () => import('./pages/client-care/client-care').then((module) => module.ClientCare), canActivate: [authGuard, roleGuard('CLIENT')] },
  { path: 'client/payment', loadComponent: () => import('./pages/client-payment/client-payment').then((module) => module.ClientPayment), canActivate: [authGuard, roleGuard('CLIENT')] },
  { path: 'admin/professionals', redirectTo: '/admin', pathMatch: 'full' },
  { path: 'admin', loadComponent: () => import('./pages/admin-console/admin-console').then((module) => module.AdminConsole), canActivate: [authGuard, roleGuard('ADMIN')] },
  { path: '**', redirectTo: '' },
];
