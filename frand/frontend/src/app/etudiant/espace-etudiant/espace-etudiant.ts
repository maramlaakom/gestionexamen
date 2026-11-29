import { Component, OnInit, signal } from '@angular/core';
import { Router } from '@angular/router';
import { EtudiantAuthService, EtudiantSession } from '../Service/etudiant_auth';
import { EspaceService, ExamenEtudiant } from '../../espace.service';

@Component({
  selector: 'app-espace-etudiant',
  standalone: true,
  imports: [],
  templateUrl: './espace-etudiant.html',
  styleUrl: './espace-etudiant.css',
})
export class EspaceEtudiant implements OnInit {

  etudiant: EtudiantSession | null = null;

  examens = signal<ExamenEtudiant[]>([]);
  chargement = signal(true);
  erreur = signal('');

  constructor(
    private auth: EtudiantAuthService,
    private espace: EspaceService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.etudiant = this.auth.session();

    if (!this.etudiant) {
      this.router.navigate(['/etudiant-login']);
      return;
    }

    // Le serveur renvoie uniquement MA salle et MA place pour chaque examen
    this.espace.examensEtudiant(this.etudiant.id).subscribe({
      next: (liste) => {
        this.examens.set(liste);
        this.chargement.set(false);
      },
      error: (erreur) => {
        console.error(erreur);
        this.chargement.set(false);
        this.erreur.set(
          'Impossible de charger vos examens. Vérifiez que le serveur est démarré.'
        );
      }
    });
  }

  formaterDate(date: string): string {
    return new Date(date + 'T00:00:00').toLocaleDateString('fr-FR', {
      weekday: 'long',
      day: 'numeric',
      month: 'long',
      year: 'numeric'
    });
  }

  heure(h: string): string {
    return (h ?? '').substring(0, 5);
  }

  seDeconnecter(): void {
    this.auth.seDeconnecter();
    this.router.navigate(['/etudiant-login']);
  }
}
