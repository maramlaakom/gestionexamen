
import { Component } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MatiereService, Matiere } from '../../services/matiere.service';

@Component({
  selector: 'app-ajouter-matiere',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './ajouter-matiere.html',
  styleUrl: './ajouter-matiere.css'
})
export class AjouterMatiere {

  matiere: Matiere = {
    nom: '',
    semestre: '',
    cofficient: 1
  };

  constructor(
    private matiereService: MatiereService,
    private router: Router
  ) {}

  enregistrerMatiere(): void {
    this.matiereService.ajouterMatiere(this.matiere).subscribe({
      next: () => {
        alert('Matière ajoutée avec succès !');
        this.router.navigate(['/admin/matieres']);
      },
      error: (erreur) => {
        console.error(erreur);
        alert("Erreur lors de l'ajout de la matière");
      }
    });
  }
}
