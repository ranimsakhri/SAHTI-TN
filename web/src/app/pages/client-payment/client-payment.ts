import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { AuthService, errMsg } from '../../services/auth';

@Component({
  selector: 'app-client-payment',
  standalone: true,
  imports: [FormsModule, RouterLink],
  template: `
    <div class="client-app">
      <header class="topbar"><a class="brand" routerLink="/" aria-label="SAHTI, accueil"><span class="brand-logo"><img class="brand-wordmark" src="/assets/sa7ti-logo-original.png" alt="SAHTI"></span></a><div class="topbar-right"><span class="plan-chip"><span></span>Paiement</span><a class="back-link" routerLink="/client/care">Retour aux suivis</a><a class="user-chip" routerLink="/dashboard"><span class="user-initials">{{initials}}</span><span class="user-name">{{displayName}}</span></a></div></header>
      <div class="workspace">
        <aside class="sidebar"><p class="nav-caption">MON ESPACE</p><a class="nav-item" routerLink="/dashboard">Vue d’ensemble</a><a class="nav-item" routerLink="/journal">Journal & activités</a><a class="nav-item active" routerLink="/client/care">Mes suivis professionnels</a><a class="nav-item" routerLink="/dashboard">Recettes healthy</a><div class="sidebar-note"><b>Un paiement simple</b><p>Vérifiez votre formule avant de confirmer la simulation.</p></div><a class="logout-button" routerLink="/client/care">Retour aux suivis</a></aside>
        <main class="main-content">
      @if(done()) {
        <section class="card confirmation"><div class="check">✓</div><p class="eyebrow">CONFIRMATION</p><h1>Abonnement activé</h1><p>La simulation est terminée. Aucun paiement réel n’a été effectué.</p><div class="receipt"><span>Formule</span><b>{{serviceName}}</b><span>Montant simulé</span><b>{{amount}} TND</b><span>Référence</span><b>{{reference}}</b></div><a class="primary-button" routerLink="/client/care">Continuer vers mon suivi</a></section>
      } @else {
          <div class="page-heading"><div><p class="eyebrow">MON ACCOMPAGNEMENT · COMMANDE {{shortReference}}</p><h1>Finaliser votre abonnement</h1><p class="heading-copy">Vérifiez votre formule et choisissez le mode de simulation.</p></div></div>
          <div class="profile-layout">
            <section class="card profile-form">
              <div class="section-title"><span class="step-number">1</span><div><h2>Mode de paiement</h2><p>Choisissez un moyen pour la simulation</p></div></div>
              <div class="methods">
                <button type="button" [class.selected]="method==='card'" (click)="method='card'"><span class="method-icon">▰</span><span><b>Carte bancaire</b><small>Simulation de carte</small></span><i></i></button>
                <button type="button" [class.selected]="method==='edinar'" (click)="method='edinar'"><span class="method-icon">◈</span><span><b>e-Dinar</b><small>Simulation e-Dinar</small></span><i></i></button>
              </div>
              <div class="notice"><b>Mode démonstration</b><span>Cette page ne collecte aucune donnée bancaire et aucun débit réel ne sera effectué. La confirmation active l’abonnement de démonstration.</span></div>
              @if(error()){<div class="error" role="alert">{{error()}}</div>}
              <form (ngSubmit)="confirm()">
                <label class="checkline"><input type="checkbox" [(ngModel)]="accepted" name="accepted" required>J’accepte les conditions de souscription affichées sur la page précédente.</label>
                <button class="pay-button" [disabled]="!accepted || loading()">{{loading() ? 'Confirmation…' : 'Confirmer la simulation'}}</button>
              </form>
              <p class="fineprint">Transaction de démonstration · aucune carte ou information bancaire n’est enregistrée.</p>
            </section>
            <aside class="card payment-summary">
              <div class="summary-title"><span>RÉCAPITULATIF</span><span class="lock">✓</span></div>
              <div class="product"><div class="product-mark">S</div><div><b>{{serviceName}}</b><small>{{periodName}}</small></div></div>
              <div class="line"><span>Abonnement</span><b>{{amount}} TND</b></div>
              <div class="line"><span>Frais</span><b>0 TND</b></div>
              <div class="total"><span>Total simulé</span><b>{{amount}} <small>TND</small></b></div>
              <p class="summary-note">Le montant est affiché à titre de démonstration. Aucun paiement réel n’est demandé.</p>
            </aside>
          </div>
      }
        </main>
      </div>
    </div>
  `,
  styles: [`
    :host{display:block;min-height:100vh;color:#23332a;font:15px/1.5 Inter,system-ui,-apple-system,"Segoe UI",sans-serif}.client-app{min-height:100vh;background:radial-gradient(ellipse at 82% 7%,rgba(232,218,191,.32),transparent 30rem),#f8f7f3}*{box-sizing:border-box}
    .topbar{position:sticky;z-index:5;top:0;display:flex;height:74px;align-items:center;justify-content:space-between;padding:0 clamp(20px,4vw,58px);border-bottom:1px solid rgba(220,222,214,.72);background:rgba(255,254,250,.66);backdrop-filter:blur(18px) saturate(125%)}.brand{display:inline-flex;align-items:center;color:#244733;text-decoration:none}.brand-logo{display:block;width:124px;padding:2px 5px;border-radius:5px;background:#315b41}.brand-wordmark{display:block;width:100%;height:auto}.topbar-right,.user-chip{display:flex;align-items:center}.topbar-right{gap:18px}.plan-chip{display:inline-flex;align-items:center;gap:7px;padding:8px 12px;border:1px solid #e5e9dd;border-radius:999px;color:#637365;background:#fbfcf8;font-size:11px;font-weight:600}.plan-chip>span{width:7px;height:7px;border-radius:50%;background:#d3a640}.back-link{color:#56775c;text-decoration:none;font-size:11px;font-weight:600}.user-chip{gap:9px;padding:4px 0 4px 4px;color:inherit;text-decoration:none}.user-initials{display:grid;width:36px;height:36px;place-items:center;border-radius:50%;color:#315b41;background:#e8f0e2;font-size:11px;font-weight:700}.user-name{font-size:12px;font-weight:600}
    .workspace{display:grid;min-height:calc(100vh - 74px);grid-template-columns:232px minmax(0,1fr)}.sidebar{position:sticky;top:74px;display:flex;height:calc(100vh - 74px);flex-direction:column;padding:34px 16px 20px;border-right:1px solid rgba(220,222,214,.65);background:rgba(255,254,250,.46);backdrop-filter:blur(16px) saturate(120%)}.nav-caption,.eyebrow{margin:0;color:#849084;font-size:9px;font-weight:700;letter-spacing:1.4px}.nav-caption{padding:0 12px 13px}.nav-item{position:relative;display:flex;width:100%;align-items:center;gap:12px;margin:2px 0;padding:12px;border:0;border-radius:10px;color:#667367;background:transparent;text-align:left;text-decoration:none;font-size:12px;font-weight:500;cursor:pointer}.nav-item:hover{color:#244733;background:rgba(244,239,229,.82)}.nav-item.active{color:#244733;background:rgba(239,232,218,.86);font-weight:700}.sidebar-note{margin-top:auto;padding:16px;border:1px solid #e9e2d6;border-radius:14px;background:rgba(249,246,239,.86)}.sidebar-note b{color:#315b41;font-size:11px}.sidebar-note p{margin:6px 0 0;color:#7b877c;font-size:10px;line-height:1.6}.logout-button{display:flex;margin-top:16px;padding:10px 12px;color:#778177;text-decoration:none;font-size:11px}
    .main-content{width:100%;max-width:1440px;min-width:0;margin:0 auto;padding:38px clamp(22px,4.2vw,64px) 40px}.page-heading{display:flex;align-items:center;justify-content:space-between;gap:20px;margin-bottom:26px}.page-heading h1{margin:7px 0;color:#244733;font-size:clamp(24px,2.5vw,34px);font-weight:650;letter-spacing:-1.2px;line-height:1.15}.page-heading .eyebrow{color:#779176}.heading-copy{margin:0;color:#798579;font-size:12px;line-height:1.65}.card{border:1px solid #e8ece3;border-radius:18px;background:#fffefa;box-shadow:0 8px 24px rgba(36,71,51,.035)}.profile-layout{display:grid;grid-template-columns:minmax(0,1.3fr) minmax(270px,.75fr);align-items:start;gap:20px}.profile-form{padding:26px}.section-title{display:flex;align-items:flex-start;gap:12px;margin-bottom:18px}.step-number{display:grid;width:28px;height:28px;flex:0 0 28px;place-items:center;border-radius:9px;color:#315b41;background:#eaf1e4;font-size:9px;font-weight:700}.section-title h2{margin:1px 0 4px;color:#244733;font-size:15px;font-weight:650}.section-title p{margin:0;color:#879187;font-size:10px;line-height:1.5}
    .methods{display:grid;gap:10px;margin:20px 0}.methods button{display:flex;align-items:center;gap:12px;width:100%;padding:13px;border:1px solid #e2e8de;border-radius:10px;color:#34483a;background:#fffefa;text-align:left;cursor:pointer}.methods button.selected{border-color:#66836a;background:#f7f8f3;box-shadow:0 0 0 2px #eaf1e4}.method-icon{display:grid;width:38px;height:38px;place-items:center;border-radius:10px;color:#315b41;background:#eaf1e4;font-size:20px}.methods button>span:nth-child(2){display:grid;flex:1}.methods small{color:#879187;font-size:11px}.methods i{width:17px;height:17px;border:1px solid #b9c7ba;border-radius:50%}.methods .selected i{border:5px solid #315b41}.notice{display:grid;gap:3px;margin:18px 0;padding:14px 16px;border:1px solid #e9e2d6;border-radius:14px;color:#607560;background:rgba(249,246,239,.86);font-size:12px}.notice span{line-height:1.6}.error{padding:11px 13px;border-radius:9px;color:#873b36;background:#fae9e7}.checkline{display:flex;align-items:flex-start;gap:9px;margin:18px 0;color:#58675d;font-size:12px}.checkline input{margin-top:3px;accent-color:#315b41}.primary-button,.pay-button{display:inline-flex;min-height:45px;align-items:center;justify-content:center;width:100%;padding:0 18px;border:0;border-radius:10px;color:#fffefa;background:#315b41;font:inherit;font-size:11px;font-weight:650;text-decoration:none;cursor:pointer}.primary-button:hover,.pay-button:hover:not(:disabled){background:#244733}.pay-button:disabled{opacity:.48;cursor:not-allowed}.fineprint{margin:12px 0 0;color:#899389;font-size:9px;text-align:center}
    .payment-summary{position:sticky;top:96px;padding:22px}.summary-title{display:flex;align-items:center;justify-content:space-between;color:#849084;font-size:9px;font-weight:700;letter-spacing:1.4px}.lock,.product-mark{display:grid;width:38px;height:38px;place-items:center;border-radius:12px;color:#315b41;background:#eaf1e4}.product{display:flex;align-items:center;gap:12px;padding:20px 0;border-bottom:1px solid #edf0e9}.product b,.product small{display:block}.product b{color:#244733;font-size:13px}.product small{color:#879187;font-size:10px}.line,.total{display:flex;justify-content:space-between;padding:13px 0;color:#798579;font-size:11px}.line b{color:#34483a}.total{margin-top:5px;padding-top:15px;border-top:1px solid #e8ece3;color:#244733}.total b{font-size:20px}.total small{font-size:11px}.summary-note{margin:0;color:#899389;font-size:9px;line-height:1.6}.confirmation{max-width:620px;margin:35px auto;padding:30px}.confirmation h1{margin:6px 0;color:#244733;font-size:27px}.confirmation>p:not(.eyebrow){color:#798579;font-size:12px}.check{display:grid;width:44px;height:44px;place-items:center;margin-bottom:14px;border-radius:12px;color:#315b41;background:#eaf1e4;font-size:22px}.receipt{display:grid;grid-template-columns:1fr auto;gap:10px;margin:20px 0;padding:16px;border-radius:14px;background:#f8f7f3;font-size:11px}.receipt span{color:#798579}.receipt b{text-align:right;color:#244733}
    @media(max-width:900px){.workspace{grid-template-columns:205px minmax(0,1fr)}.profile-layout{grid-template-columns:minmax(0,1fr)}.payment-summary{position:static;grid-row:1}}@media(max-width:760px){.topbar{height:64px;padding:0 18px}.brand-logo{width:108px}.topbar-right{gap:9px}.plan-chip{padding:7px 8px;font-size:9px}.user-name{display:none}.workspace{display:flex;min-height:calc(100vh - 64px);flex-direction:column}.sidebar{position:static;display:flex;width:100%;height:auto;flex-direction:row;gap:4px;overflow-x:auto;padding:8px 12px;border-right:0;border-bottom:1px solid rgba(220,222,214,.65)}.sidebar .nav-caption,.sidebar-note,.logout-button{display:none}.nav-item{width:auto;flex:0 0 auto;margin:0;padding:9px 11px;font-size:10px;white-space:nowrap}.main-content{padding:24px 15px 30px}.profile-form,.payment-summary{padding:18px}.page-heading{margin-bottom:18px}}

  `]
})
export class ClientPayment {
  private readonly route = inject(ActivatedRoute);
  private readonly http = inject(HttpClient);
  private readonly auth = inject(AuthService);
  readonly displayName = `${this.auth.user?.prenom || ''} ${this.auth.user?.nom || ''}`.trim();
  readonly initials = `${this.auth.user?.prenom?.[0] || ''}${this.auth.user?.nom?.[0] || ''}`.toUpperCase();
  readonly reference = this.route.snapshot.queryParamMap.get('reference') || '';
  readonly amount = Number(this.route.snapshot.queryParamMap.get('amount') || 0);
  readonly service = this.route.snapshot.queryParamMap.get('service') || '';
  readonly period = this.route.snapshot.queryParamMap.get('period') || '';
  readonly shortReference = this.reference ? this.reference.slice(-8).toUpperCase() : 'INVALIDE';
  readonly serviceName = ({COACH:'Coaching sportif',NUTRITIONNISTE:'Suivi nutritionnel',DUO:'Formule Duo'} as Record<string,string>)[this.service] || 'Abonnement SAHTI';
  readonly periodName = this.period === 'ANNUEL' ? 'Formule annuelle' : 'Formule mensuelle';
  method: 'card' | 'edinar' = 'card';
  accepted = false;
  loading = signal(false);
  done = signal(false);
  error = signal('');

  constructor() {
    if (!this.reference.startsWith('DEMO-') || !this.amount || !this.service) {
      this.error.set('Cette commande est introuvable. Revenez à vos demandes et recommencez.');
    }
  }

  confirm() {
    if (!this.reference || !this.accepted || this.loading()) return;
    this.loading.set(true);
    this.error.set('');
    this.http.post<{status:string}>(`http://localhost:8081/api/payments/${encodeURIComponent(this.reference)}/verify`, {})
      .subscribe({
        next: result => {
          this.loading.set(false);
          if (result.status === 'ACTIF') this.done.set(true);
          else this.error.set('La simulation n’a pas pu être confirmée. Réessayez.');
        },
        error: e => { this.loading.set(false); this.error.set(errMsg(e, 'Impossible de confirmer cette simulation.')); }
      });
  }
}
