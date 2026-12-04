import { Component, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { ouvrirSession } from '../../core/auth';

@Component({
  selector: 'app-admin-login',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './admin-login.html',
  styleUrl: './admin-login.css',
})
export class AdminLogin {

  email: string = '';
  motDePasse: string = '';
  erreur = signal('');
  chargement = signal(false);
  voirMotDePasse = false;

  constructor(
    private http: HttpClient,
    private router: Router
  ) {}

  seConnecter(): void {
    this.erreur.set('');

    if (!this.email.trim() || !this.motDePasse) {
      this.erreur.set('Saisissez votre email et votre mot de passe.');
      return;
    }

    const admin = {
      email: this.email.trim(),
      motDePasse: this.motDePasse
    };

    this.chargement.set(true);

    this.http.post<any>('http://gestionexamenbackend.onrender.com/api/auth/login/admin', admin).subscribe({
      next: (response) => {
        this.chargement.set(false);
        if (response.role === 'ADMIN') {
          ouvrirSession(response.token, 'ADMIN');
          this.router.navigate(['/admin/dashboard']);
        } else {
          this.erreur.set("Vous n'êtes pas un administrateur !");
        }
      },
      error: (error) => {
        this.chargement.set(false);
        console.error('Erreur login:', error);
        this.erreur.set(
          error?.status === 0
            ? 'Connexion impossible. Vérifiez que le serveur est démarré.'
            : 'Email ou mot de passe incorrect !'
        );
      }
    });
  }
}
