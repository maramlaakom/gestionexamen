
import { Component } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { ClasseService, Classe } from '../../services/classe.service';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-ajouter-classes',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './ajouter-classes.html',
  styleUrl: './ajouter-classes.css',
})
export class AjouterClasses {

  classe: Classe = {
    nom: '',
    niveau: '',
    departement: ''
  };

  constructor(
    private classeService: ClasseService,
    private router: Router
  ) {}

  enregistrerClasse(): void {

    if (!this.classe.nom.trim()) {
      alert('Veuillez saisir le nom de la classe');
      return;
    }

    if (!this.classe.departement.trim()) {
      alert('Veuillez saisir le département de la classe');
      return;
    }

    if (!this.classe.niveau.trim()) {
      alert('Veuillez saisir le niveau de la classe');
      return;
    }

    this.classeService.ajouterClasse(this.classe).subscribe({

      next: (resultat) => {
        alert('Classe ajoutée avec succès !');
        this.router.navigate(['/admin/classes']);
      },

      error: (erreur) => {
        console.error('Erreur:', erreur);
        alert("Erreur lors de l'ajout de la classe");
      }

    });
  }
}
