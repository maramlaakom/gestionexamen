import { Component, OnInit, signal } from '@angular/core';
import { Router } from '@angular/router';
import { EnseignantAuthService, EnseignantSession } from '../service/enseignant-auth';
import { EspaceService, Surveillance } from '../../espace.service';

@Component({
  selector: 'app-espace-enseignant',
  standalone: true,
  imports: [],
  templateUrl: './espace-enseignant.html',
  styleUrl: './espace-enseignant.css',
})
export class EspaceEnseignant implements OnInit {

  enseignant: EnseignantSession | null = null;

  surveillances = signal<Surveillance[]>([]);
  chargement = signal(true);
  erreur = signal('');

  constructor(
    private auth: EnseignantAuthService,
    private espace: EspaceService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.enseignant = this.auth.session();

    if (!this.enseignant) {
      this.router.navigate(['/enseignant-login']);
      return;
    }

    this.espace.surveillancesEnseignant(this.enseignant.id).subscribe({
      next: (liste) => {
        this.surveillances.set(liste);
        this.chargement.set(false);
      },
      error: () => {
        this.chargement.set(false);
        this.erreur.set('Impossible de charger votre planning. Vérifiez que le serveur est démarré.');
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
    this.router.navigate(['/enseignant-login']);
  }
}
