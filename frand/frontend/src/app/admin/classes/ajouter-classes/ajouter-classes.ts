import { Component, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { ClasseService } from '../../services/classe.service';
import { ChoixFiliere, filiereComplete, filiereVide } from '../../../shared/referentiel';
import { messageErreur } from '../../../core/auth';

@Component({
  selector: 'app-ajouter-classes',
  standalone: true,
  imports: [RouterLink, ChoixFiliere],
  templateUrl: './ajouter-classes.html'
})
export class AjouterClasses {
  private service = inject(ClasseService);
  private router = inject(Router);
  nom = signal('');
  filiere = signal(filiereVide());
  erreur = signal('');

  enregistrer(): void {
    if (!this.nom().trim() || !filiereComplete(this.filiere())) {
      this.erreur.set('Saisissez le nom et choisissez la filière.');
      return;
    }
    this.service.ajouterClasse({ nom: this.nom().trim(), ...this.filiere() }).subscribe({
      next: () => this.router.navigate(['/admin/classes']),
      error: e => this.erreur.set(messageErreur(e))
    });
  }
}
