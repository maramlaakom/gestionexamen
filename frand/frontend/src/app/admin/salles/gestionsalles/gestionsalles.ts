
import { Component, OnInit, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';

import { SalleService, Salle } from '../../services/salle.service';

@Component({
  selector: 'app-gestionsalles',
  imports: [CommonModule, RouterLink],
  templateUrl: './gestionsalles.html',
  styleUrl: './gestionsalles.css',
})
export class GestionSalles implements OnInit {

  salles = signal<Salle[]>([]);

  searchTerm = signal('');

  selectedIds = signal<number[]>([]);

  // Recherche des salles
  sallesFiltrees = computed(() => {

    const recherche = this.searchTerm().toLowerCase().trim();

    if (!recherche) {
      return this.salles();
    }

    return this.salles().filter(s =>
      s.nom?.toLowerCase().includes(recherche) ||
      s.capacite?.toString().includes(recherche) ||
      s.id?.toString().includes(recherche)
    );
  });

  // Vérifier si toutes les salles affichées sont sélectionnées
  toutesSelectionnees = computed(() => {

    const liste = this.sallesFiltrees();

    return liste.length > 0 &&
      liste.every(s => this.selectedIds().includes(s.id!));
  });

  constructor(private salleService: SalleService) {}

  ngOnInit(): void {
    this.afficherSalles();
  }

  // Afficher les salles
  afficherSalles(): void {

    this.salleService.afficherSalles().subscribe({

      next: (data: Salle[]) => {

        this.salles.set(data);

        // Garder uniquement les IDs qui existent encore
        const idsExistants = data.map(s => s.id!);

        this.selectedIds.update(ids =>
          ids.filter(id => idsExistants.includes(id))
        );
      },

      error: (erreur: any) => {
        console.error('Erreur:', erreur);
        alert('Erreur lors du chargement des salles');
      }
    });
  }

  // Vérifier si une salle est sélectionnée
  estSelectionnee(id: number): boolean {
    return this.selectedIds().includes(id);
  }

  // Sélectionner ou désélectionner une salle
  toggleSelection(id: number, checked: boolean): void {

    if (checked) {

      if (!this.selectedIds().includes(id)) {
        this.selectedIds.update(ids => [...ids, id]);
      }

    } else {

      this.selectedIds.update(ids =>
        ids.filter(x => x !== id)
      );

    }
  }

  // Sélectionner toutes les salles affichées
  selectionnerToutes(checked: boolean): void {

    const idsVisibles = this.sallesFiltrees().map(s => s.id!);

    if (checked) {

      this.selectedIds.update(ids =>
        [...new Set([...ids, ...idsVisibles])]
      );

    } else {

      this.selectedIds.update(ids =>
        ids.filter(id => !idsVisibles.includes(id))
      );

    }
  }

  // Supprimer une seule salle
  supprimerSalle(id: number): void {

    if (confirm('Voulez-vous vraiment supprimer cette salle ?')) {

      this.salleService.supprimerSalle(id).subscribe({

        next: () => {

          alert('Salle supprimée avec succès !');

          this.selectedIds.update(ids =>
            ids.filter(x => x !== id)
          );

          this.afficherSalles();
        },

        error: (erreur: any) => {

          console.error(erreur);

          if (erreur.status === 409) {
            alert('Impossible de supprimer : cette salle est utilisée dans un examen');
          } else {
            alert('Erreur lors de la suppression de la salle');
          }
        }
      });
    }
  }

  // Supprimer plusieurs salles
  supprimerSallesSelectionnees(): void {

    const ids = this.selectedIds();

    if (ids.length === 0) {
      return;
    }

    if (!confirm(`Voulez-vous vraiment supprimer les ${ids.length} salles sélectionnées ?`)) {
      return;
    }

    const suppressions = ids.map(id =>
      this.salleService.supprimerSalle(id)
    );

    forkJoin(suppressions).subscribe({

      next: () => {

        alert('Les salles sélectionnées ont été supprimées avec succès !');

        this.selectedIds.set([]);

        this.afficherSalles();
      },

      error: (erreur: any) => {

        console.error('Erreur:', erreur);

        if (erreur.status === 409) {
          alert('Certaines salles ne peuvent pas être supprimées car elles sont utilisées dans un examen.');
        } else {
          alert('Erreur pendant la suppression des salles.');
        }

        this.afficherSalles();
      }
    });
  }
}
