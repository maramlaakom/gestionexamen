import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatiereService, Matiere } from '../../services/matiere.service';
import { ChoixFiliere, filiereComplete, filiereVide, memeFiliere } from '../../../shared/referentiel';
import { messageErreur } from '../../../core/auth';

@Component({
  selector: 'app-gestion-matieres',
  standalone: true,
  imports: [RouterLink, ChoixFiliere],
  templateUrl: './gestion-matieres.html'
})
export class GestionMatieres implements OnInit {
  private service = inject(MatiereService);
  matieres = signal<Matiere[]>([]);
  filiere = signal(filiereVide());
  complete = computed(() => filiereComplete(this.filiere()));
  liste = computed(() => this.matieres().filter(m => memeFiliere(m, this.filiere())));
  nonClassees = computed(() => this.matieres().filter(m => !m.departement));

  ngOnInit(): void { this.charger(); }
  charger(): void { this.service.afficherMatieres().subscribe(m => this.matieres.set(m)); }

  supprimer(m: Matiere): void {
    if (!confirm(`Supprimer la matière « ${m.nom} » ?`)) return;
    this.service.supprimerMatiere(m.id!).subscribe({ next: () => this.charger(), error: e => alert(messageErreur(e)) });
  }
}
