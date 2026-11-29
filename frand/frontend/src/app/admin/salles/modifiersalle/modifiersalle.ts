import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { SalleService, Salle } from '../../services/salle.service';

@Component({
  selector: 'app-modifiersalle',
standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './modifiersalle.html',
  styleUrl: './modifiersalle.css',
})
export class ModifierSalle implements OnInit {

  id!: number;

  salle: Salle = {
    nom: '',
    capacite: null
  };

  constructor(
    private salleService: SalleService,
    private route: ActivatedRoute,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.id = Number(this.route.snapshot.paramMap.get('id'));
    this.chargerSalle();
  }

  // Charger les anciennes valeurs
  chargerSalle(): void {
    this.salleService.chercherSalle(this.id).subscribe({
      next: (data: Salle) => {
        this.salle = { ...data };
        this.cdr.markForCheck();
      },
      error: (erreur: any) => {
        console.error(erreur);
        alert('Erreur lors du chargement de la salle');
      }
    });
  }

  // Enregistrer les modifications
  enregistrerModification(): void {

    if (!this.salle.nom.trim()) {
      alert('Veuillez saisir le nom de la salle');
      return;
    }

    if (!this.salle.capacite || this.salle.capacite <= 0) {
      alert('Veuillez saisir une capacité valide (supérieure à 0)');
      return;
    }

    this.salleService.modifierSalle(this.id, this.salle).subscribe({
      next: () => {
        alert('Salle modifiée avec succès !');
        this.router.navigate(['/admin/salles']);
      },
      error: (erreur: any) => {
        console.error(erreur);
        if (erreur.status === 409) {
          alert('Une salle avec ce nom existe déjà');
        } else {
          alert('Erreur lors de la modification');
        }
      }
    });
  }
}