import { Component, OnInit, signal } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { forkJoin } from 'rxjs';
import { gerercomptes } from '../../services/compte.service';

@Component({
  selector: 'app-admin-tabs',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './admin-tabs.html',
  styleUrl: './admin-tabs.css'
})
export class AdminTabs implements OnInit {

  nbDemandes = signal(0);
  nbValides = signal(0);
  nbEnseignants = signal(0);

  constructor(private compteService: gerercomptes) {}

  ngOnInit(): void {
    this.charger();
  }

  // les pages l'appellent après suppression / acceptation / refus
  charger(): void {
    forkJoin({
      demandes: this.compteService.afficherDemandes(),
      valides: this.compteService.afficherEtudiants(),
      enseignants: this.compteService.afficherEnseignants()
    }).subscribe({
      next: (r) => {
        this.nbDemandes.set(r.demandes.length);
        this.nbValides.set(r.valides.length);
        this.nbEnseignants.set(r.enseignants.length);
      },
      error: (e) => console.error('Erreur compteurs', e)
    });
  }
}