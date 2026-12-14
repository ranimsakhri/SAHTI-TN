import { Component, OnInit, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { AdminService } from '../../services/admin';
import { errMsg } from '../../services/auth';

@Component({
  selector: 'app-admin-professionals',
  imports: [RouterLink],
  template: `
    <header class="top">
      <img class="logo" src="/assets/sa7ti-logo-original.png" alt="SA7TI Tunisie, Manger et Bouger" />
      <a routerLink="/dashboard" class="back">← Tableau de bord</a>
    </header>

    <main>
      <h1>Validation des professionnels</h1>

      <div class="tabs">
        @for (t of tabs; track t.key) {
          <button [class.active]="filtre() === t.key" (click)="setFiltre(t.key)">{{ t.label }}</button>
        }
      </div>

      @if (error()) { <div class="err">{{ error() }}</div> }
      @if (items().length === 0) { <p class="vide">Aucun dossier dans cette catégorie.</p> }

      @for (it of items(); track it.id) {
        <article class="dossier">
          <div class="head">
            <div>
              <h3>{{ it.prenom }} {{ it.nom }}</h3>
              <small>{{ it.email }} · {{ it.type === 'COACH' ? 'Coach sportif' : 'Nutritionniste' }}</small>
            </div>
            <span class="st" [class]="'st ' + it.status">{{ statut(it.status) }}</span>
          </div>
          <p><b>Spécialité :</b> {{ it.specialite }}</p>
          @if (it.bio) { <p class="bio">{{ it.bio }}</p> }
          @if (it.motifRefus) { <p class="motif">Motif du refus : {{ it.motifRefus }}</p> }

          <div class="docs">
            <button (click)="open(it, 'cv')">CV</button>
            <button (click)="open(it, 'lettre')">Lettre</button>
            <button (click)="open(it, 'diplome')">Diplôme</button>
          </div>

          @if (it.status === 'EN_ATTENTE') {
            <div class="actions">
              <button class="ok" (click)="approve(it)">Approuver</button>
              <button class="ko" (click)="reject(it)">Refuser</button>
            </div>
          }
        </article>
      }
    </main>
  `,
  styles: [`
    :host { display:block; min-height:100vh; color:var(--encre,#1d2b24); font-family:'Poppins',system-ui,sans-serif; background-color:var(--creme,#faf9f5); background-image:linear-gradient(rgba(250,249,245,.76),rgba(250,249,245,.9)),url('/assets/images/sa7ti-nutrition.png'); background-size:cover; background-position:center; background-attachment:fixed; }
    * { box-sizing:border-box; }
    .top { display:flex; justify-content:space-between; align-items:center; width:min(1080px,calc(100% - 40px)); min-height:82px; margin:0 auto; padding:12px 0; background:transparent; color:var(--vert-nuit,#153528); }
    .logo { display:block; width:118px; height:auto; }
    .back { color:var(--vert-fonce,#214b39); text-decoration:none; font-weight:600; border:1px solid rgba(33,75,57,.2); border-radius:999px; padding:10px 15px; background:rgba(250,249,245,.7); transition:background .18s,transform .18s; }
    .back:hover { background:#fff; transform:translateY(-1px); }
    main { max-width:920px; margin:0 auto; padding:32px 20px 44px; }
    h1 { color:var(--vert-nuit,#153528); font-size:clamp(30px,4vw,40px); line-height:1.2; letter-spacing:-.8px; font-weight:600; margin:8px 0 20px; }
    .top + main::before { content:'ESPACE ADMINISTRATEUR'; display:block; color:var(--vert,#527b63); font-size:11px; font-weight:700; letter-spacing:.14em; }
    .tabs { display:flex; gap:8px; flex-wrap:wrap; margin:18px 0 16px; padding:15px 0; border-top:1px solid var(--line,#dedfd7); border-bottom:1px solid var(--line,#dedfd7); }
    .tabs button { padding:9px 16px; border:1px solid transparent; background:transparent; color:#5f6d63; border-radius:999px; cursor:pointer; font:inherit; font-size:13px; transition:all .18s; }
    .tabs button:hover { border-color:rgba(33,75,57,.15); background:#f8f8f4; }
    .tabs button.active { background:var(--vert-fonce,#214b39); color:#fff; border-color:var(--vert-fonce,#214b39); box-shadow:0 4px 12px rgba(33,75,57,.18); }
    .dossier { background:rgba(255,254,250,.94); border:1px solid #e5e9e1; border-radius:20px; padding:22px; margin-bottom:14px; box-shadow:0 10px 30px rgba(21,53,40,.055); transition:transform .18s,box-shadow .18s; }
    .dossier:hover { transform:translateY(-2px); box-shadow:0 14px 34px rgba(21,53,40,.09); }
    .head { display:flex; justify-content:space-between; gap:10px; align-items:flex-start; }
    .head h3 { margin:0 0 4px; color:var(--vert-nuit,#153528); font-size:18px; font-weight:600; }
    small { color:var(--gris,#68756d); }
    .st { display:inline-flex; align-items:center; gap:7px; padding:6px 12px; border-radius:999px; font-size:11px; font-weight:600; white-space:nowrap; }
    .EN_ATTENTE { background:#fff4d8; color:#80601e; }
    .APPROUVE { background:#e8f3e8; color:#2d6844; }
    .REFUSE { background:#fae9e6; color:#984941; }
    .dossier > p { line-height:1.7; }
    .bio { color:#58665c; font-size:14px; }
    .motif { color:#984941; font-size:13px; }
    .docs, .actions { display:flex; gap:10px; flex-wrap:wrap; margin-top:16px; }
    .docs button { display:flex; align-items:center; gap:8px; padding:9px 15px; border:1px solid #e1e8df; color:var(--vert-fonce,#214b39); background:#f8faf6; border-radius:12px; cursor:pointer; font:inherit; font-size:13px; transition:all .16s; }
    .docs button:hover { border-color:#b8cdb5; background:#eef5ed; }
    .actions { justify-content:flex-end; padding-top:14px; border-top:1px solid #edf0ea; }
    .actions button { padding:10px 18px; border:1px solid transparent; border-radius:11px; color:#fff; cursor:pointer; font:inherit; font-size:13px; font-weight:600; transition:all .16s; }
    .ok { background:var(--vert-fonce,#214b39); } .ok:hover { background:var(--vert-nuit,#153528); }
    .ko { background:#fff; color:#984941!important; border-color:#ead7d3!important; } .ko:hover { background:#fff7f5; }
    .err { display:flex; gap:10px; background:#fff2ef; border:1px solid #efd6d1; color:#914840; padding:12px 15px; border-radius:12px; font-size:13px; }
    .vide { color:var(--gris,#68756d); background:rgba(255,255,255,.8); border:1px dashed #cbd8c9; padding:32px 18px; text-align:center; border-radius:16px; }
    @media(max-width:600px) { .top{width:calc(100% - 28px);min-height:68px}.logo{width:96px}.back{padding:9px 11px;font-size:12px}main{padding:27px 14px 36px}h1{font-size:29px}.dossier{padding:17px 14px}.head h3{font-size:16px}.docs button{flex:1;justify-content:center}.actions button{flex:1} }
  `],
})
export class AdminProfessionals implements OnInit {
  private admin = inject(AdminService);

  tabs = [
    { key: 'EN_ATTENTE', label: 'En attente' },
    { key: 'APPROUVE', label: 'Approuvés' },
    { key: 'REFUSE', label: 'Refusés' },
    { key: 'TOUS', label: 'Tous' },
  ];
  filtre = signal('EN_ATTENTE');
  items = signal<any[]>([]);
  error = signal('');

  ngOnInit() { this.load(); }

  setFiltre(f: string) { this.filtre.set(f); this.load(); }

  load() {
    this.error.set('');
    const status = this.filtre() === 'TOUS' ? undefined : this.filtre();
    this.admin.list(status).subscribe({
      next: (l) => this.items.set(l),
      error: (e) => this.error.set(errMsg(e)),
    });
  }

  statut(s: string) {
    return s === 'EN_ATTENTE' ? 'En attente' : s === 'APPROUVE' ? 'Approuvé' : 'Refusé';
  }

  open(it: any, doc: string) {
    this.admin.document(it.id, doc).subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `${doc}-${it.nom}-${it.prenom}.pdf`;
        a.click();
        URL.revokeObjectURL(url);
      },
      error: (e) => this.error.set(errMsg(e)),
    });
  }

  approve(it: any) {
    this.admin.approve(it.id).subscribe({
      next: () => this.load(),
      error: (e) => this.error.set(errMsg(e)),
    });
  }

  reject(it: any) {
    const motif = window.prompt('Motif du refus (visible par le candidat) :');
    if (motif === null) return;
    this.admin.reject(it.id, motif.trim()).subscribe({
      next: () => this.load(),
      error: (e) => this.error.set(errMsg(e)),
    });
  }
}
