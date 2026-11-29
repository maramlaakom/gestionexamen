
import { Component, OnInit, signal, viewChild, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { AdminTabs } from '../admin-tabs/admin-tabs';

import { gerercomptes, Etudiant } from '../../services/compte.service';

@Component({
  selector: 'app-gereretudiants',
  standalone: true,
  imports: [CommonModule, RouterLink, AdminTabs],
  templateUrl: './gereretudiant.html',
  styleUrl: './gereretudiant.css'
})
export class Gereretudiants implements OnInit {

  etudiants = signal<Etudiant[]>([]);
  tabs = viewChild(AdminTabs);

  // Recherche
  searchTerm = signal('');

  // IDs des étudiants sélectionnés
  selectedIds = signal<number[]>([]);

  // Filtrer les étudiants selon la recherche
  etudiantsFiltres = computed(() => {
    const recherche = this.searchTerm().toLowerCase().trim();

    if (!recherche) {
      return this.etudiants();
    }

    return this.etudiants().filter(etu =>
      etu.nom?.toLowerCase().includes(recherche) ||
      etu.prenom?.toLowerCase().includes(recherche) ||
      etu.email?.toLowerCase().includes(recherche) ||
      String(etu.numeroInscription ?? '').toLowerCase().includes(recherche) ||
      etu.classe?.nom?.toLowerCase().includes(recherche)
    );
  });

  // Vérifier si tous les étudiants affichés sont sélectionnés
  tousSelectionnes = computed(() => {
    const liste = this.etudiantsFiltres();

    return liste.length > 0 &&
      liste.every(etu => this.selectedIds().includes(etu.id!));
  });

  constructor(private compteService: gerercomptes) {}

  ngOnInit(): void {
    this.afficherEtudiants();
  }

  // Afficher les étudiants
  afficherEtudiants(): void {
    this.compteService.afficherEtudiants().subscribe({
      next: (data: Etudiant[]) => {
        this.etudiants.set(data);

        // Enlever de la sélection les étudiants qui n'existent plus
        const idsExistants = data.map(etu => etu.id!);

        this.selectedIds.update(ids =>
          ids.filter(id => idsExistants.includes(id))
        );
      },
      error: (erreur: any) => {
        console.error('Erreur:', erreur);
        alert('Erreur lors du chargement des étudiants');
      }
    });
  }

  // Vérifier si un étudiant est sélectionné
  estSelectionne(id: number): boolean {
    return this.selectedIds().includes(id);
  }

  // Sélectionner ou désélectionner un étudiant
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

  // Sélectionner tous les étudiants affichés
  selectionnerTous(checked: boolean): void {
    const idsVisibles = this.etudiantsFiltres().map(etu => etu.id!);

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

  // Supprimer un seul étudiant
  supprimerEtudiant(id: number): void {
    if (confirm('Voulez-vous vraiment supprimer cet étudiant ?')) {
      this.compteService.supprimerEtudiant(id).subscribe({
        next: () => {
          alert('Étudiant supprimé avec succès !');

          this.selectedIds.update(ids =>
            ids.filter(x => x !== id)
          );

          this.afficherEtudiants();
          this.tabs()?.charger();
        },
        error: (erreur: any) => {
          console.error(erreur);
          alert('Erreur lors de la suppression de cet étudiant');
        }
      });
    }
  }

  // Supprimer plusieurs étudiants sélectionnés
  supprimerEtudiantsSelectionnes(): void {
    const ids = this.selectedIds();

    if (ids.length === 0) {
      return;
    }

    if (!confirm(`Voulez-vous vraiment supprimer les ${ids.length} étudiants sélectionnés ?`)) {
      return;
    }

    const suppressions = ids.map(id =>
      this.compteService.supprimerEtudiant(id)
    );

    forkJoin(suppressions).subscribe({
      next: () => {
        alert('Les étudiants sélectionnés ont été supprimés avec succès !');

        this.selectedIds.set([]);

        this.afficherEtudiants();
        this.tabs()?.charger();
      },
      error: (erreur: any) => {
        console.error('Erreur:', erreur);
        alert('Erreur pendant la suppression des étudiants.');

        this.afficherEtudiants();
        this.tabs()?.charger();
      }
    });
  }
}
