
import { Component, OnInit, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { AdminTabs } from '../admin-tabs/admin-tabs';

import { gerercomptes, Enseignant } from '../../services/compte.service';

@Component({
  selector: 'app-gestion-comptes',
  standalone: true,
  imports: [CommonModule, RouterLink, AdminTabs],
  templateUrl: './gerercomptes.html',
  styleUrl: './gerercomptes.css'
})
export class Gerercomptes implements OnInit {

  enseignants = signal<Enseignant[]>([]);

  // Recherche
  searchTerm = signal('');

  // Sélection multiple
  selectedIds = signal<number[]>([]);

  // Filtrage des enseignants
  enseignantsFiltres = computed(() => {

    const recherche = this.searchTerm().toLowerCase().trim();

    if (!recherche) {
      return this.enseignants();
    }

    return this.enseignants().filter(ens => {

      return (
        ens.nom?.toLowerCase().includes(recherche) ||
        ens.prenom?.toLowerCase().includes(recherche) ||
        ens.email?.toLowerCase().includes(recherche) ||
        ens.codeEnseignant?.toLowerCase().includes(recherche)
      );

    });

  });

  // Vérifier si tous les enseignants affichés sont sélectionnés
  tousSelectionnes = computed(() => {

    const liste = this.enseignantsFiltres();

    return liste.length > 0 &&
      liste.every(ens => this.selectedIds().includes(ens.id!));

  });

  constructor(
    private enseignantService: gerercomptes
  ) {}

  ngOnInit(): void {
    this.afficherEnseignants();
  }

  // Afficher les enseignants
  afficherEnseignants(): void {

    this.enseignantService.afficherEnseignants().subscribe({

      next: (data: Enseignant[]) => {
        console.log('Enseignants reçus:', data);
        this.enseignants.set(data);
      },

      error: (erreur: any) => {
        console.error('Erreur:', erreur);
        alert('Erreur lors du chargement des enseignants');
      }

    });

  }

  // Vérifier si un enseignant est sélectionné
  estSelectionne(id: number): boolean {
    return this.selectedIds().includes(id);
  }

  // Sélectionner ou désélectionner un enseignant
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

  // Sélectionner tous les enseignants filtrés
  selectionnerTous(checked: boolean): void {

    const idsVisibles = this.enseignantsFiltres()
      .map(ens => ens.id!);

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

  // Supprimer un seul enseignant
  supprimerEnseignant(id: number): void {

    if (confirm('Voulez-vous vraiment supprimer cet enseignant ?')) {

      this.enseignantService.supprimerEnseignant(id).subscribe({

        next: () => {

          alert('Enseignant supprimé avec succès !');

          this.selectedIds.update(ids =>
            ids.filter(x => x !== id)
          );

          this.afficherEnseignants();

        },

        error: (erreur: any) => {
          console.error(erreur);
          alert('Erreur lors de la suppression de cet enseignant');
        }

      });

    }

  }

  // Supprimer plusieurs enseignants
  supprimerEnseignantsSelectionnes(): void {

    const ids = this.selectedIds();

    if (ids.length === 0) {
      return;
    }

    if (!confirm(
      `Voulez-vous vraiment supprimer les ${ids.length} enseignants sélectionnés ?`
    )) {
      return;
    }

    const suppressions = ids.map(id =>
      this.enseignantService.supprimerEnseignant(id)
    );

    forkJoin(suppressions).subscribe({

      next: () => {

        alert('Les enseignants sélectionnés ont été supprimés avec succès !');

        this.selectedIds.set([]);

        this.afficherEnseignants();

      },

      error: (erreur: any) => {

        console.error('Erreur:', erreur);

        alert('Erreur pendant la suppression des enseignants.');

        this.afficherEnseignants();

      }

    });

  }

  // ========== GESTION ETUDIANTS ==========
  /*
  afficherEtudiants(): void {
    // Ton ancien code reste disponible
  }
  */

}
