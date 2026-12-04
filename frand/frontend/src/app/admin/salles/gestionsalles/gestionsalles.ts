import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { SalleService, Salle } from '../../services/salle.service';

@Component({
  selector: 'app-gestionsalles',
  standalone: true,
  templateUrl: './gestionsalles.html'
})
export class GestionSalles implements OnInit {
  private service = inject(SalleService);
  salles = signal<Salle[]>([]);
  recherche = signal('');
  filtrees = computed(() => this.salles().filter(s => (s.nom ?? '').toLowerCase().includes(this.recherche().toLowerCase())));
  ngOnInit(): void { this.service.afficherSalles().subscribe(s => this.salles.set(s)); }
}
