
import { Component } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { gerercomptes, Enseignant } from '../../services/compte.service';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-ajouterenseignant',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './ajouterenseignant.html',
  styleUrl: './ajouterenseignant.css',
})
export class Ajouterenseignant {

  enseignant: Enseignant = {
    nom: '',
    prenom: '',
    email: '',
    motDePasse: '',
    codeEnseignant: ''
  };

  afficherMotDePasse = false;

  constructor(
    private com: gerercomptes,
    private router: Router
  ) {}

  enregistrerEnseignant(): void {

    if (!this.enseignant.nom.trim()) {
      alert("Veuillez saisir le nom de l'enseignant");
      return;
    }

    if (!this.enseignant.prenom.trim()) {
      alert("Veuillez saisir le prénom de l'enseignant");
      return;
    }

    if (!this.enseignant.email.trim()) {
      alert("Veuillez saisir l'email de l'enseignant");
      return;
    }

    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(this.enseignant.email.trim())) {
      alert("Veuillez saisir un email valide");
      return;
    }

    if (!this.enseignant.motDePasse?.trim()) {
      alert("Veuillez saisir le mot de passe");
      return;
    }

    if (!this.enseignant.codeEnseignant.trim()) {
      alert("Veuillez saisir le code d'accès de l'enseignant");
      return;
    }

    this.com.ajouterEnseignant(this.enseignant).subscribe({

      next: (resultat) => {
        alert('Enseignant ajouté avec succès !');
        this.router.navigate(['/admin/comptes']);
      },

      error: (erreur) => {
        console.error('Erreur:', erreur);
        alert("Erreur lors de l'ajout de l'enseignant");
      }

    });
  }
}
