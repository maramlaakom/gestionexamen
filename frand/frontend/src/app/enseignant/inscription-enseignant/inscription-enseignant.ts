import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { API, messageErreur } from '../../core/auth';

@Component({
  selector: 'app-inscription-enseignant',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './inscription-enseignant.html',
  styleUrl: '../../auth/auth-pages.css'
})
export class InscriptionEnseignant {
  private http = inject(HttpClient);
  d = { nom: '', prenom: '', email: '', motDePasse: '', code: '' };
  erreur = signal('');
  succes = signal('');
  chargement = signal(false);
  voirMotDePasse = false;
 voirConfirmation = false;
confirmationMotDePasse = '';

  creer(): void {
    this.erreur.set('');
    if (Object.values(this.d).some(v => !v.trim())) {
      this.erreur.set('Tous les champs sont obligatoires, y compris le code.');
      return;
    }
    this.chargement.set(true);
    this.http.post<{ message: string }>(`${API}/auth/inscription/enseignant`, this.d).subscribe({
      next: r => { this.chargement.set(false); this.succes.set(r.message); },
      error: e => { this.chargement.set(false); this.erreur.set(messageErreur(e)); }
    });
  }
  
}
