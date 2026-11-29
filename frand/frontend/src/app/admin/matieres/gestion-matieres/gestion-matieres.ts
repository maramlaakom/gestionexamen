
import { Component, OnInit, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';

import { MatiereService, Matiere } from '../../services/matiere.service';

@Component({
  selector: 'app-gestion-matieres',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './gestion-matieres.html',
  styleUrl: './gestion-matieres.css'
})
export class GestionMatieres implements OnInit {

  matieres = signal<Matiere[]>([]);

  searchTerm = signal('');

  selectedIds = signal<number[]>([]);

  // Recherche des matières
  matieresFiltrees = computed(() => {

    const recherche = this.searchTerm().toLowerCase().trim();

    if (!recherche) {
      return this.matieres();
    }

    return this.matieres().filter(m =>
      m.nom?.toLowerCase().includes(recherche) ||
      m.semestre?.toString().toLowerCase().includes(recherche) ||
      m.cofficient?.toString().includes(recherche) ||
      m.id?.toString().includes(recherche)
    );

  });

  // Vérifier si toutes les matières affichées sont sélectionnées
  toutesSelectionnees = computed(() => {

    const liste = this.matieresFiltrees();

    return liste.length > 0 &&
      liste.every(m => this.selectedIds().includes(m.id!));

  });

  constructor(private matiereService: MatiereService) {}

  ngOnInit(): void {
    this.afficherMatieres();
  }

  // Afficher les matières
  afficherMatieres(): void {

    this.matiereService.afficherMatieres().subscribe({

      next: (data: Matiere[]) => {

        this.matieres.set(data);

        // Garder uniquement les IDs qui existent encore
        const idsExistants = data.map(m => m.id!);

        this.selectedIds.update(ids =>
          ids.filter(id => idsExistants.includes(id))
        );

      },

      error: (erreur: any) => {

        console.error(erreur);

        alert('Erreur lors du chargement des matières');

      }

    });

  }

  // Vérifier si une matière est sélectionnée
  estSelectionnee(id: number): boolean {

    return this.selectedIds().includes(id);

  }

  // Sélectionner ou désélectionner une matière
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

  // Sélectionner toutes les matières affichées
  selectionnerToutes(checked: boolean): void {

    const idsVisibles = this.matieresFiltrees().map(m => m.id!);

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

  // Supprimer une seule matière
  supprimerMatiere(id: number): void {

    if (confirm('Voulez-vous vraiment supprimer cette matière ?')) {

      this.matiereService.supprimerMatiere(id).subscribe({

        next: () => {

          alert('Matière supprimée avec succès !');

          this.selectedIds.update(ids =>
            ids.filter(x => x !== id)
          );

          this.afficherMatieres();

        },

        error: (erreur: any) => {

          console.error(erreur);

          alert('Erreur lors de la suppression');

        }

      });

    }

  }

  // Supprimer plusieurs matières
  supprimerMatieresSelectionnees(): void {

    const ids = this.selectedIds();

    if (ids.length === 0) {
      return;
    }

    if (!confirm(`Voulez-vous vraiment supprimer les ${ids.length} matières sélectionnées ?`)) {
      return;
    }

    const suppressions = ids.map(id =>
      this.matiereService.supprimerMatiere(id)
    );

    forkJoin(suppressions).subscribe({

      next: () => {

        alert('Les matières sélectionnées ont été supprimées avec succès !');

        this.selectedIds.set([]);

        this.afficherMatieres();

      },

      error: (erreur: any) => {

        console.error('Erreur:', erreur);

        alert('Erreur pendant la suppression des matières.');

        this.afficherMatieres();

      }

    });

  }

}
