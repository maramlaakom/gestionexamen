
import { Component, computed, inject, signal } from '@angular/core';
import { SalleService, Salle } from '../../services/salle.service';

@Component({
  selector: 'app-gestion-salles',
  standalone: true,
  templateUrl: './gestionsalles.html'
})
export class GestionSalles {

  private salleService = inject(SalleService);

  salles = signal<Salle[]>([]);
  recherche = signal('');

  filtrees = computed(() => {
    const terme = this.recherche().toLowerCase();

    return this.salles().filter(s =>
      s.nom.toLowerCase().includes(terme)
    );
  });

  constructor() {
    this.salleService.afficherSalles().subscribe({
      next: (data) => {
        this.salles.set(data);
      },
      error: (err) => {
        console.error('Erreur chargement salles', err);
      }
    });
  }
}
