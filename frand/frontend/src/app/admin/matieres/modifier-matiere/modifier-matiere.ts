
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ChangeDetectorRef } from '@angular/core';
import { MatiereService, Matiere } from '../../services/matiere.service';

@Component({
  selector: 'app-modifier-matiere',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './modifier-matiere.html',
  styleUrl: './modifier-matiere.css'
})
export class ModifierMatiere implements OnInit {

  id!: number;

  matiere: Matiere = {
    nom: '',
    semestre: '',
    cofficient: 1
  };

  constructor(
    private matiereService: MatiereService,
    private route: ActivatedRoute,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {

    this.id = Number(this.route.snapshot.paramMap.get('id'));

    this.matiereService.afficherMatieres().subscribe({

      next: (data) => {

        const matiereTrouvee = data.find(m => m.id === this.id);

        if (matiereTrouvee) {

          this.matiere = { ...matiereTrouvee };

          this.cdr.markForCheck();

        } else {

          alert('Matière introuvable');

          this.router.navigate(['/admin/matieres']);
        }
      },

      error: (erreur) => {

        console.error(erreur);

        alert('Erreur lors du chargement de la matière');
      }
    });
  }

  modifierMatiere(): void {

    this.matiereService.modifierMatiere(this.id, this.matiere).subscribe({

      next: () => {

        alert('Matière modifiée avec succès !');

        this.router.navigate(['/admin/matieres']);
      },

      error: (erreur) => {

        console.error(erreur);

        alert('Erreur lors de la modification');
      }
    });
  }
}
