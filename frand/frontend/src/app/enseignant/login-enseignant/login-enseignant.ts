import { Component, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { EnseignantAuthService } from '../service/enseignant-auth';

@Component({
  selector: 'app-login-enseignant',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './login-enseignant.html',
  styleUrl: '../../auth/auth-pages.css',
})
export class LoginEnseignant {

  email = '';
  motDePasse = '';
  erreur = signal('');
  chargement = signal(false);
  voirMotDePasse = false;

  constructor(
    private auth: EnseignantAuthService,
    private router: Router
  ) {}

  seConnecter(): void {
    this.erreur.set('');

    if (!this.email.trim() || !this.motDePasse) {
      this.erreur.set('Saisissez votre email et votre mot de passe.');
      return;
    }

    this.chargement.set(true);

    this.auth.seConnecter(this.email.trim(), this.motDePasse).subscribe({
      next: () => {
        this.chargement.set(false);
        this.router.navigate(['/enseignant/espace']);
      },
      error: (e: any) => {
        this.chargement.set(false);
        this.erreur.set(
          e?.error?.message || 'Connexion impossible. Vérifiez que le serveur est démarré.'
        );
      }
    });
  }
}
