import { Component, inject, OnInit, signal } from '@angular/core';
import { Router } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { EtudiantAuthService } from '../Service/etudiant_auth';
import { EspaceService, ExamenEtudiant } from '../../espace.service';
import { API, dateFr, heure, messageErreur } from '../../core/auth';

@Component({
  selector: 'app-espace-etudiant',
  standalone: true,
  templateUrl: './espace-etudiant.html'
})
export class EspaceEtudiant implements OnInit {
  private auth = inject(EtudiantAuthService);
  private espace = inject(EspaceService);
  private http = inject(HttpClient);
  private router = inject(Router);

  etudiant = this.auth.session();
  onglet = signal(0);
  examens = signal<ExamenEtudiant[]>([]);
  notes = signal<any[]>([]);
  erreur = signal('');
  dateFr = dateFr;
  heure = heure;

  ngOnInit(): void {
    if (!this.etudiant) { this.router.navigate(['/etudiant-login']); return; }
    const echec = (e: any) => this.erreur.set(messageErreur(e));
    this.espace.examensEtudiant(this.etudiant.id).subscribe({ next: l => this.examens.set(l), error: echec });
    this.http.get<any[]>(`${API}/espace/etudiant/${this.etudiant.id}/notes`).subscribe({ next: l => this.notes.set(l), error: echec });
  }

  imprimer(): void { window.print(); }
  seDeconnecter(): void { this.auth.seDeconnecter(); this.router.navigate(['/']); }
}
