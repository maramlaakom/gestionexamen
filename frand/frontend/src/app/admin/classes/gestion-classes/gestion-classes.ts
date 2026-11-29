
import { Component, OnInit, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ClasseService, ClasseEffectifDTO } from '../../services/classe.service';

@Component({
  selector: 'app-gestion-classes',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './gestion-classes.html',
  styleUrl: './gestion-classes.css'
})
export class GestionClasses implements OnInit {

  classes = signal<ClasseEffectifDTO[]>([]);

  // Recherche
  searchTerm = signal('');

  // IDs des classes sélectionnées
  selectedIds = signal<number[]>([]);

  // Filtrage automatique
  filteredClasses = computed(() => {

    const recherche = this.searchTerm().toLowerCase().trim();

    if (!recherche) {
      return this.classes();
    }

    return this.classes().filter(item => {

      const classe = item.classe;

      return (
        classe.nom?.toLowerCase().includes(recherche) ||
        classe.niveau?.toLowerCase().includes(recherche) ||
        classe.departement?.toLowerCase().includes(recherche)
      );

    });
  });

  // Vérifier si toutes les classes affichées sont sélectionnées
  toutesSelectionnees = computed(() => {

    const liste = this.filteredClasses();

    return liste.length > 0 &&
      liste.every(c => this.selectedIds().includes(c.classe.id!));

  });

  constructor(private classeService: ClasseService) {}

  ngOnInit(): void {
    this.afficherClasses();
  }

  // Charger les classes
  afficherClasses(): void {

    this.classeService.afficherClassesAvecEffectif().subscribe({

      next: (data: ClasseEffectifDTO[]) => {
        this.classes.set(data);
      },

      error: (erreur: any) => {
        console.error('Erreur:', erreur);
        alert('Erreur lors du chargement des classes');
      }

    });

  }

  // Vérifier si une classe est sélectionnée
  estSelectionnee(id: number): boolean {
    return this.selectedIds().includes(id);
  }

  // Sélectionner ou désélectionner une classe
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

  // Sélectionner toutes les classes filtrées
  selectionnerToutes(checked: boolean): void {

    const idsVisibles = this.filteredClasses()
      .map(c => c.classe.id!);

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

  // Supprimer une seule classe
  supprimerClasse(id: number): void {

    if (confirm('Voulez-vous vraiment supprimer cette classe ?')) {

      this.classeService.supprimerClasse(id).subscribe({

        next: () => {
          alert('Classe supprimée avec succès !');

          this.selectedIds.update(ids =>
            ids.filter(x => x !== id)
          );

          this.afficherClasses();
        },

        error: (erreur: any) => {
          console.error(erreur);
          alert('Erreur lors de la suppression');
        }

      });

    }

  }

  // Supprimer plusieurs classes
  supprimerClassesSelectionnees(): void {

    const ids = this.selectedIds();

    if (ids.length === 0) {
      return;
    }

    const confirmation = confirm(
      `Voulez-vous vraiment supprimer les ${ids.length} classes sélectionnées ?`
    );

    if (!confirmation) {
      return;
    }

    const suppressions = ids.map(id =>
      this.classeService.supprimerClasse(id)
    );

    forkJoin(suppressions).subscribe({

      next: () => {

        alert('Les classes sélectionnées ont été supprimées avec succès !');

        this.selectedIds.set([]);

        this.afficherClasses();

      },

      error: (erreur: any) => {

        console.error('Erreur:', erreur);

        alert('Erreur pendant la suppression des classes sélectionnées.');

        this.afficherClasses();

      }

    });

  }

}
