
import { Component, OnInit, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ExamenService, Examen } from '../../services/examen.service';

@Component({
  selector: 'app-gestion-examens',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './gestion-examenes.html',
  styleUrl: './gestion-examenes.css'
})
export class GestionExamenes implements OnInit {

  examens = signal<Examen[]>([]);

  // Recherche
  searchTerm = signal('');

  // IDs des examens sélectionnés
  selectedIds = signal<number[]>([]);

  // Filtrer les examens
  examensFiltres = computed(() => {
    const recherche = this.searchTerm().toLowerCase().trim();

    if (!recherche) {
      return this.examens();
    }

    return this.examens().filter(e =>
      e.nom?.toLowerCase().includes(recherche) ||
      e.matiereNom?.toLowerCase().includes(recherche) ||
      e.dateExamen?.toString().toLowerCase().includes(recherche) ||
      e.classes?.some(c =>
        c.nom?.toLowerCase().includes(recherche)
      ) ||
      e.groupes?.some(g =>
        g.classeNom?.toLowerCase().includes(recherche) ||
        g.salleNom?.toLowerCase().includes(recherche) ||
        g.enseignantNom?.toLowerCase().includes(recherche) ||
        String(g.numero).includes(recherche)
      )
    );
  });

  // Vérifier si tous les examens affichés sont sélectionnés
  tousSelectionnes = computed(() => {
    const liste = this.examensFiltres();

    return liste.length > 0 &&
      liste.every(e => this.selectedIds().includes(e.id!));
  });

  constructor(private examenService: ExamenService) {}

  ngOnInit(): void {
    this.afficherExamens();
  }

  // Afficher les examens
  afficherExamens(): void {
    this.examenService.afficherExamens().subscribe({
      next: (data: Examen[]) => {
        console.log('Données reçues:', data);
        this.examens.set(data);

        const idsExistants = data.map(e => e.id!);

        this.selectedIds.update(ids =>
          ids.filter(id => idsExistants.includes(id))
        );
      },
      error: (erreur: any) => {
        console.error('Erreur:', erreur);
        alert('Erreur lors du chargement des examens');
      }
    });
  }

  // Vérifier si un examen est sélectionné
  estSelectionne(id: number): boolean {
    return this.selectedIds().includes(id);
  }

  // Sélectionner ou désélectionner un examen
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

  // Sélectionner tous les examens affichés
  selectionnerTous(checked: boolean): void {
    const idsVisibles = this.examensFiltres().map(e => e.id!);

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

  // Supprimer un seul examen
  supprimerExamen(id: number): void {
    if (confirm('Voulez-vous vraiment supprimer cet examen ?')) {
      this.examenService.supprimerExamen(id).subscribe({
        next: () => {
          alert('Examen supprimé avec succès !');

          this.selectedIds.update(ids =>
            ids.filter(x => x !== id)
          );

          this.afficherExamens();
        },
        error: (erreur: any) => {
          console.error(erreur);
          alert('Erreur lors de la suppression');
        }
      });
    }
  }

  // Supprimer plusieurs examens sélectionnés
  supprimerExamensSelectionnes(): void {
    const ids = this.selectedIds();

    if (ids.length === 0) {
      return;
    }

    if (!confirm(`Voulez-vous vraiment supprimer les ${ids.length} examens sélectionnés ?`)) {
      return;
    }

    const suppressions = ids.map(id =>
      this.examenService.supprimerExamen(id)
    );

    forkJoin(suppressions).subscribe({
      next: () => {
        alert('Les examens sélectionnés ont été supprimés avec succès !');

        this.selectedIds.set([]);
        this.afficherExamens();
      },
      error: (erreur: any) => {
        console.error('Erreur:', erreur);
        alert('Erreur pendant la suppression des examens.');

        this.afficherExamens();
      }
    });
  }

}
