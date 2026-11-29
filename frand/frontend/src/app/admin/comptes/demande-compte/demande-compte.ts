import { Component, OnInit, signal, viewChild, computed } from '@angular/core';
import { AdminTabs } from '../admin-tabs/admin-tabs';
import { gerercomptes, Etudiant } from '../../services/compte.service';

@Component({
  selector: 'app-demande-compte',
  standalone: true,
  imports: [AdminTabs],
  templateUrl: './demande-compte.html',
  styleUrl: './demande-compte.css',
})
export class DemandeCompte implements OnInit {

  demandes = signal<Etudiant[]>([]);
  recherche = signal('');

  tabs = viewChild(AdminTabs);

  demandesFiltrees = computed(() => {
    const mot = this.normaliser(this.recherche());

    if (!mot) {
      return this.demandes();
    }

    return this.demandes().filter(e =>
      this.normaliser(
        [e.nom, e.prenom, e.email, e.numeroInscription, e.classe?.nom].join(' ')
      ).includes(mot)
    );
  });

  constructor(private compteService: gerercomptes) {}

  ngOnInit(): void {
    this.charger();
  }

  charger(): void {
    this.compteService.afficherDemandes().subscribe({
      next: (data: Etudiant[]) => this.demandes.set(data),
      error: (erreur: any) => {
        console.error('Erreur:', erreur);
        alert('Erreur lors du chargement des demandes');
      }
    });
  }

  accepter(id: number): void {
    this.compteService.accepterDemande(id).subscribe({
      next: () => {
        this.charger();
        this.tabs()?.charger();
      },
      error: (erreur: any) => {
        console.error('Erreur:', erreur);
        alert("Erreur lors de l'acceptation de la demande");
      }
    });
  }

  refuser(id: number): void {
    if (!confirm('Refuser cette demande ? Elle sera supprimée.')) {
      return;
    }

    this.compteService.refuserDemande(id).subscribe({
      next: () => {
        this.charger();
        this.tabs()?.charger();
      },
      error: (erreur: any) => {
        console.error('Erreur:', erreur);
        alert('Erreur lors du refus de la demande');
      }
    });
  }

  private normaliser(texte: string): string {
    return texte.normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .toLowerCase()
      .trim();
  }
}