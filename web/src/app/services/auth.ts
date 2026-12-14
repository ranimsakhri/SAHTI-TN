import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { tap } from 'rxjs';

const API = 'http://localhost:8081/api/auth';

export function errMsg(e: any, fallback = 'Une erreur est survenue'): string {
  if (e?.status === 0) return 'Backend injoignable. Verifiez que le serveur tourne sur le port 8081.';
  const detail = e?.error?.message || e?.error?.detail || (typeof e?.error === 'string' ? e.error : '');
  if (detail) return detail;
  if (e?.status === 401) return 'Votre session a expire. Reconnectez-vous.';
  if (e?.status === 403) return 'Acces refuse. Verifiez le role et les autorisations de ce compte.';
  if (e?.status === 409) return 'Cette demande ne peut pas etre traitee dans son etat actuel. Actualisez la page et verifiez vos disponibilites.';
  if (e?.status >= 500) return `Erreur interne du backend (HTTP ${e.status}). Consultez le terminal du backend pour la cause.`;
  if (e?.status) return `La requete a echoue (HTTP ${e.status}). ${fallback}`;
  return fallback;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);

  register(data: any) {
    return this.http.post<any>(`${API}/register`, data).pipe(tap(r => this.save(r)));
  }
  registerPro(formData: FormData) {
    return this.http.post<{ message: string }>(`${API}/register-pro`, formData);
  }
  login(data: any) {
    return this.http.post<any>(`${API}/login`, data).pipe(tap(r => this.save(r)));
  }
  forgot(email: string) {
    return this.http.post<any>(`${API}/forgot-password`, { email });
  }
  reset(token: string, newPassword: string) {
    return this.http.post<any>(`${API}/reset-password`, { token, newPassword });
  }

  private save(r: any) {
    localStorage.setItem('token', r.token);
    localStorage.setItem('user', JSON.stringify(r));
  }
  get token(): string | null { return localStorage.getItem('token'); }
  get user(): any { return JSON.parse(localStorage.getItem('user') || 'null'); }
  isLoggedIn(): boolean { return !!this.token; }
  logout() { localStorage.removeItem('token'); localStorage.removeItem('user'); }
}
