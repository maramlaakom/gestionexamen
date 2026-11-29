import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ClasseService, Classe } from '../../services/classe.service';

@Component({
  selector: 'app-modifier-classes',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './modifier-classes.html',
  styleUrl: './modifier-classes.css',
})
export class ModifierClasses implements OnInit {

  id!: number;

  classe: Classe = {
    nom: '',
    niveau: '',
    departement: ''
  };

  constructor(
    private classeService: ClasseService,
    private route: ActivatedRoute,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.id = Number(this.route.snapshot.paramMap.get('id'));

    this.chargerClasse();
  }

  // Charger les anciennes valeurs
  chargerClasse(): void {

    this.classeService.chercherClasse(this.id).subscribe({

      next: (data: Classe) => {
        this.classe = { ...data };
        this.cdr.markForCheck();
      },

      error: (erreur: any) => {
        console.error(erreur);
        alert('Erreur lors du chargement de la classe');
      }

    });
  }

  // Enregistrer les modifications
  enregistrerModification(): void {

    if (!this.classe.nom.trim()) {
      alert('Veuillez saisir le nom de la classe');
      return;
    }

    if (!this.classe.departement.trim()) {
      alert('Veuillez saisir le département');
      return;
    }

    if (!this.classe.niveau.trim()) {
      alert('Veuillez saisir le niveau');
      return;
    }

    this.classeService.modifierClasse(this.id, this.classe).subscribe({

      next: () => {
        alert('Classe modifiée avec succès !');
        this.router.navigate(['/admin/classes']);
      },

      error: (erreur: any) => {
        console.error(erreur);
        alert('Erreur lors de la modification');
      }

    });
  }
}