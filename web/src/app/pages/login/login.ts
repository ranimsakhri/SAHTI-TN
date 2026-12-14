import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService, errMsg } from '../../services/auth';
import { AuthShell } from '../../shared/auth-shell';

@Component({
  selector: 'app-login',
  imports: [FormsModule, RouterLink, AuthShell],
  template: `
    <app-auth-shell>
      <h1 class="titre">Connexion</h1>
      <p class="sous">Heureux de vous revoir sur SA7TI.</p>

      <form (ngSubmit)="submit()" #f="ngForm">
        <label class="field"><span>Email</span>
          <div class="email-input">
            <input name="email" [type]="email.includes('@') ? 'email' : 'text'" [(ngModel)]="email"
              required autocomplete="username" placeholder="votre.adresse" aria-label="Adresse e-mail">
            @if (!email.includes('@')) { <span>@gmail.com</span> }
          </div>
        </label>
        <label class="field"><span>Mot de passe</span>
          <input name="password" type="password" [(ngModel)]="password" required placeholder="••••••••">
        </label>

        <div class="centre" style="text-align:right;margin-top:8px">
          <a class="lien" routerLink="/forgot-password">Mot de passe oublié ?</a>
        </div>

        @if (sessionExpired) { <div class="alert alert-err">Votre session a expiré. Reconnectez-vous pour continuer.</div> }
      @if (error()) { <div class="alert alert-err">{{ error() }}</div> }

        <button class="btn btn-primary" type="submit" [disabled]="f.invalid || loading()">
          {{ loading() ? 'Connexion...' : 'Se connecter' }}
        </button>
      </form>

      <div class="centre">Nouveau ? <a class="lien" routerLink="/register">Créer un compte client</a></div>
      <div class="centre" style="margin-top:6px">
        Nutritionniste ou coach ? <a class="lien" routerLink="/pro/register">Espace professionnels</a>
      </div>
    </app-auth-shell>
  `,
})
export class Login {
  private auth = inject(AuthService);
  private router = inject(Router);
  readonly sessionExpired = inject(ActivatedRoute).snapshot.queryParamMap.has('session-expired');

  email = '';
  password = '';
  error = signal('');
  loading = signal(false);

  submit() {
    this.error.set('');
    this.loading.set(true);
    const email = this.email.trim();
    this.auth.login({ email: email.includes('@') ? email : `${email}@gmail.com`, password: this.password }).subscribe({
        next: (user) => this.router.navigate([user.role === 'ADMIN' ? '/admin' : user.role === 'NUTRITIONNISTE' ? '/professional/nutrition' : user.role === 'COACH' ? '/professional' : '/dashboard']),
      error: (e) => {
        this.loading.set(false);
        this.error.set(e?.status === 401 ? 'E-mail ou mot de passe incorrect.' : errMsg(e, 'Connexion impossible'));
      },
    });
  }
}
