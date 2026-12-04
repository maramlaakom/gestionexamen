import { Component, inject, OnInit, signal, ChangeDetectorRef } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { gerercomptes, Enseignant, Classe } from '../../services/compte.service';
import { messageErreur } from '../../../core/auth';

/** Même formulaire pour l'ajout (sans id) et la modification. */
@Component({
  selector: 'app-modifierenseignant',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './formulaire-enseignant.html'
})
export class Modifierenseignant implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private service = inject(gerercomptes);
  private vue = inject(ChangeDetectorRef);

  id = Number(this.route.snapshot.paramMap.get('id')) || 0;
  enseignant: Enseignant = { nom: '', prenom: '', email: '', motDePasse: '', codeEnseignant: '' };
  classes = signal<Classe[]>([]);
  choisies = signal<number[]>([]);
  erreur = signal('');

  ngOnInit(): void {
    this.service.afficherClasses().subscribe(c => this.classes.set(c));
    if (this.id) {
      this.service.chercherEnseignant(this.id).subscribe({
        next: e => {
          this.enseignant = { ...e, motDePasse: '' };
          this.choisies.set((e.classes ?? []).map(c => c.id));
          this.vue.markForCheck();
        },
        error: e => this.erreur.set(messageErreur(e))
      });
    }
  }

  basculer(id: number): void {
    this.choisies.update(l => l.includes(id) ? l.filter(x => x !== id) : [...l, id]);
  }

  enregistrer(): void {
    const donnees = { ...this.enseignant, classes: this.choisies().map(id => ({ id })) };
    const appel = this.id ? this.service.modifierEnseignant(this.id, donnees) : this.service.ajouterEnseignant(donnees);
    appel.subscribe({
      next: () => this.router.navigate(['/admin/comptes']),
      error: e => this.erreur.set(messageErreur(e, 'Enregistrement impossible'))
    });
  }
}
