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
  selector: 'app-mot-de-passe-oublie',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './mot-de-passe-oublie.html',
  styleUrl: '../auth-pages.css',
})
export class MotDePasseOublie {

  role: RoleEspace;
  loginUrl: string;

  email = '';
  erreur = signal('');
  message = signal('');
  chargement = signal(false);

  constructor(
    private service: RecuperationService,
    route: ActivatedRoute
  ) {
    this.role = roleValide(route.snapshot.queryParamMap.get('role'));
    this.loginUrl = LOGIN_PAR_ROLE[this.role];
  }

  get espace(): string {
    return { admin: 'administrateur', etudiant: 'étudiant', enseignant: 'enseignant' }[this.role];
  }

  envoyer(): void {
    this.erreur.set('');
    this.message.set('');

    const email = this.email.trim();

    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
      this.erreur.set('Saisissez une adresse email valide.');
      return;
    }

    this.chargement.set(true);

    this.service.demander(email, this.role).subscribe({
      next: (r) => {
        this.chargement.set(false);
        this.message.set(r.message);
      },
      error: (e: any) => {
        this.chargement.set(false);
        this.erreur.set(
          e?.error?.message || "Impossible d'envoyer la demande. Vérifiez que le serveur est démarré."
        );
      }
    });
  }
}
