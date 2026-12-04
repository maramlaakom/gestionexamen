import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ExamenService, Examen } from '../../services/examen.service';
import { dateFr, heure, messageErreur } from '../../../core/auth';

@Component({
  selector: 'app-gestion-examens',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './gestion-examenes.html'
})
export class GestionExamenes implements OnInit {
  private service = inject(ExamenService);
  examens = signal<Examen[]>([]);
  recherche = signal('');
  filtres = computed(() => this.examens().filter(e =>
    JSON.stringify(e).toLowerCase().includes(this.recherche().toLowerCase())));
  dateFr = dateFr;
  heure = heure;

  ngOnInit(): void { this.charger(); }
  charger(): void { this.service.lister().subscribe(e => this.examens.set(e)); }

  supprimer(e: Examen): void {
    if (!confirm(`Supprimer l'examen de « ${e.matiereNom} » ?`)) return;
    this.service.supprimer(e.id).subscribe({ next: () => this.charger(), error: x => alert(messageErreur(x)) });
  }
}
