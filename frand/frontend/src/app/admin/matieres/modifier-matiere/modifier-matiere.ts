import { ChangeDetectorRef, Component, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MatiereService, Matiere } from '../../services/matiere.service';
import { ChoixFiliere, filiereComplete, filiereVide } from '../../../shared/referentiel';
import { messageErreur } from '../../../core/auth';

/** Même formulaire pour l'ajout (sans id) et la modification. */
@Component({
  selector: 'app-modifier-matiere',
  standalone: true,
  imports: [FormsModule, RouterLink, ChoixFiliere],
  templateUrl: './formulaire-matiere.html'
})
export class ModifierMatiere implements OnInit {
  private service = inject(MatiereService);
  private router = inject(Router);
  private vue = inject(ChangeDetectorRef);
  id = Number(inject(ActivatedRoute).snapshot.paramMap.get('id')) || 0;

  matiere: Matiere = { nom: '', semestre: 'Semestre 1', cofficient: 1 };
  filiere = signal(filiereVide());
  erreur = signal('');

  ngOnInit(): void {
    if (!this.id) return;
    this.service.chercherMatiere(this.id).subscribe(m => {
      this.matiere = m;
      this.filiere.set({ departement: m.departement ?? '', niveau: m.niveau ?? '', section: m.section ?? '' });
      this.vue.markForCheck();
    });
  }

  enregistrer(): void {
    if (!this.matiere.nom.trim() || !filiereComplete(this.filiere())) {
      this.erreur.set('Saisissez le nom et choisissez la filière.');
      return;
    }
    const m = { ...this.matiere, ...this.filiere() };
    (this.id ? this.service.modifierMatiere(this.id, m) : this.service.ajouterMatiere(m)).subscribe({
      next: () => this.router.navigate(['/admin/matieres']),
      error: e => this.erreur.set(messageErreur(e))
    });
  }
}
