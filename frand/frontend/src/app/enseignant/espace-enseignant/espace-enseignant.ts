import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { Router } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { EnseignantAuthService } from '../service/enseignant-auth';
import { Surveillance } from '../../espace.service';
import { API, dateFr, heure, messageErreur } from '../../core/auth';

@Component({
  selector: 'app-espace-enseignant',
  standalone: true,
  templateUrl: './espace-enseignant.html'
})
export class EspaceEnseignant implements OnInit {
  private auth = inject(EnseignantAuthService);
  private http = inject(HttpClient);
  private router = inject(Router);

  enseignant = this.auth.session();
  private base = `${API}/espace/enseignant/${this.enseignant?.id}`;
  onglets = ['Surveillances', 'Mes classes', 'Envoyer un devoir', 'Publier des notes', "Contacter l'administration"];
  onglet = signal(0);

  surveillances = signal<Surveillance[]>([]);
  classes = signal<any[]>([]);
  devoirs = signal<any[]>([]);
  demandes = signal<any[]>([]);
  feuille = signal<any[]>([]);

  classeId = signal(0);
  matiereId = signal(0);
  type = signal('DS');
  typeMessage = signal('INDISPONIBILITE');
  classe = computed(() => this.classes().find(c => c.id === this.classeId()));
  fichier: File | null = null;

  erreur = signal('');
  succes = signal('');
  envoi = signal(false);
  aujourdhui = new Date().toLocaleDateString('en-CA');
  dateFr = dateFr;
  heure = heure;

  ngOnInit(): void {
    if (!this.enseignant) { this.router.navigate(['/enseignant-login']); return; }
    this.lire<Surveillance[]>('surveillances', l => this.surveillances.set(l));
    this.lire<any[]>('classes', l => this.classes.set(l));
    this.lire<any[]>('devoirs', l => this.devoirs.set(l));
    this.lire<any[]>('demandes', l => this.demandes.set(l));
  }

  private lire<T>(chemin: string, suite: (v: T) => void): void {
    this.http.get<T>(`${this.base}/${chemin}`).subscribe({ next: suite, error: e => this.erreur.set(messageErreur(e)) });
  }

  ouvrir(i: number): void {
    this.onglet.set(i);
    this.erreur.set(''); this.succes.set('');
    this.fichier = null; this.feuille.set([]);
    this.classeId.set(0); this.matiereId.set(0); this.typeMessage.set('INDISPONIBILITE');
  }

  choisirClasse(v: string): void { this.classeId.set(Number(v)); this.matiereId.set(0); this.feuille.set([]); }
  choisirMatiere(v: string): void { this.matiereId.set(Number(v)); this.chargerFeuille(); }
  choisirType(v: string): void { this.type.set(v); this.chargerFeuille(); }

  chargerFeuille(): void {
    this.feuille.set([]); this.succes.set(''); this.erreur.set('');
    if (this.onglet() !== 3 || !this.classeId() || !this.matiereId()) return;
    this.lire<any[]>(`notes?classeId=${this.classeId()}&matiereId=${this.matiereId()}&type=${this.type()}`, l => this.feuille.set(l));
  }

  noter(id: number, v: string): void {
    const valeur = v === '' ? null : Number(v);
    this.feuille.update(l => l.map(x => x.etudiantId === id ? { ...x, valeur } : x));
  }

  publier(): void {
    this.erreur.set(''); this.succes.set('');
    if (!confirm('Publier ces notes ? Les étudiants pourront les consulter.')) return;
    this.http.post<{ message: string }>(`${this.base}/notes`, {
      classeId: this.classeId(), matiereId: this.matiereId(), type: this.type(),
      notes: this.feuille().map(x => ({ etudiantId: x.etudiantId, valeur: x.valeur }))
    }).subscribe({ next: r => this.succes.set(r.message), error: e => this.erreur.set(messageErreur(e)) });
  }

  envoyerDevoir(titre: HTMLInputElement, commentaire: HTMLInputElement, champ: HTMLInputElement): void {
    this.erreur.set(''); this.succes.set('');
    if (!this.classeId() || !this.matiereId() || !titre.value.trim() || !this.fichier) {
      this.erreur.set('Choisissez la classe, la matière, un titre et un fichier PDF.');
      return;
    }
    if (this.fichier.size > 10 * 1024 * 1024) { this.erreur.set('Le PDF ne doit pas dépasser 10 Mo.'); return; }
    const f = new FormData();
    f.append('titre', titre.value); f.append('commentaire', commentaire.value); f.append('type', this.type());
    f.append('classeId', String(this.classeId())); f.append('matiereId', String(this.matiereId()));
    f.append('fichier', this.fichier);
    this.envoi.set(true);
    this.http.post(`${this.base}/devoirs`, f).subscribe({
      next: () => {
        this.envoi.set(false); this.succes.set("Devoir envoyé à l'administration pour impression.");
        titre.value = commentaire.value = champ.value = ''; this.fichier = null;
        this.lire<any[]>('devoirs', l => this.devoirs.set(l));
      },
      error: e => { this.envoi.set(false); this.erreur.set(messageErreur(e)); }
    });
  }

  demander(type: string, date: HTMLInputElement, message: HTMLTextAreaElement): void {
    this.erreur.set(''); this.succes.set('');
    this.http.post(`${this.base}/demandes`, { type, dateConcernee: date.value || null, message: message.value }).subscribe({
      next: () => {
        this.succes.set('Message envoyé.'); date.value = message.value = '';
        this.lire<any[]>('demandes', l => this.demandes.set(l));
      },
      error: e => this.erreur.set(messageErreur(e))
    });
  }

  seDeconnecter(): void { this.auth.seDeconnecter(); this.router.navigate(['/']); }
}
