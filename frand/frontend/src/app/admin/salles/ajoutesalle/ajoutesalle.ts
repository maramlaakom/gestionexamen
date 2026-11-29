import { Component } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { SalleService, Salle } from '../../services/salle.service';
@Component({
  selector: 'app-ajoutesalle',
 imports: [FormsModule, RouterLink],
   templateUrl: './ajoutesalle.html',
  styleUrl: './ajoutesalle.css',
})


export class AjouterSalle {

  salle: Salle = {
    nom: '',
    capacite: null
  };

  constructor(
    private salleService: SalleService,
    private router: Router
  ) {}

  enregistrerSalle(): void {

    if (!this.salle.nom.trim()) {
      alert('Veuillez saisir le nom de la salle');
      return;
    }

    if (!this.salle.capacite || this.salle.capacite <= 0) {
      alert('Veuillez saisir une capacité valide (supérieure à 0)');
      return;
    }

    this.salleService.ajouterSalle(this.salle).subscribe({

      next: () => {
        alert('Salle ajoutée avec succès !');
        this.router.navigate(['/admin/salles']);
      },

      error: (erreur) => {
        console.error('Erreur:', erreur);
        if (erreur.status === 409) {
          alert('Une salle avec ce nom existe déjà');
        } else {
          alert("Erreur lors de l'ajout de la salle");
        }
      }

    });
  }
}