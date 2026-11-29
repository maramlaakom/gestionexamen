import { Component, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import {
  RecuperationService,
  RoleEspace,
  LOGIN_PAR_ROLE,
  roleValide
} from '../recuperation.service';

@Component({
  selector: 'app-reinitialiser-mot-de-passe',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './reinitialiser-mot-de-passe.html',
  styleUrl: '../auth-pages.css',
})
export class ReinitialiserMotDePasse {

  role: RoleEspace;
  loginUrl: string;
  token: string;

  motDePasse = '';
  confirmation = '';

  erreur = signal('');
  termine = signal(false);
  chargement = signal(false);

  constructor(
    private service: RecuperationService,
    route: ActivatedRoute
  ) {
    const q = route.snapshot.queryParamMap;
    this.token = q.get('token') ?? '';
    this.role = roleValide(q.get('role'));
    this.loginUrl = LOGIN_PAR_ROLE[this.role];

    if (!this.token) {
      this.erreur.set('Lien incomplet. Refaites une demande de réinitialisation.');
    }
  }

  valider(): void {
    this.erreur.set('');

    if (!this.token) {
      this.erreur.set('Lien incomplet. Refaites une demande de réinitialisation.');
      return;
    }

    if (this.motDePasse.length < 6) {
      this.erreur.set('Le mot de passe doit contenir au moins 6 caractères.');
      return;
    }

    if (this.motDePasse !== this.confirmation) {
      this.erreur.set('Les deux mots de passe ne sont pas identiques.');
      return;
    }

    this.chargement.set(true);

    this.service.reinitialiser(this.token, this.motDePasse).subscribe({
      next: (r) => {
        this.chargement.set(false);
        this.loginUrl = LOGIN_PAR_ROLE[roleValide((r.role ?? '').toLowerCase())];
        this.termine.set(true);
      },
      error: (e: any) => {
        this.chargement.set(false);
        this.erreur.set(
          e?.error?.message || 'Impossible de modifier le mot de passe. Vérifiez que le serveur est démarré.'
        );
      }
    });
  }
}
