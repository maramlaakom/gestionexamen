import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router,  } from '@angular/router';

import { gerercomptes, Enseignant } from '../../services/compte.service';

@Component({
  selector: 'app-modifierenseignant',
  standalone: true,
  imports: [CommonModule, FormsModule, ],
  templateUrl: './modifierenseignant.html',
  styleUrl: './modifierenseignant.css'
})
export class Modifierenseignant implements OnInit {

  id!: number;

  enseignant: Enseignant = {
    nom: '',
    prenom: '',
    email: '',
    motDePasse: '',
    codeEnseignant: ''
  };

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private compteService: gerercomptes
  ) {}

  ngOnInit(): void {

    this.id = Number(this.route.snapshot.paramMap.get('id'));

    this.compteService.chercherEnseignant(this.id).subscribe({
      next: (data: Enseignant) => {
        this.enseignant = {
          ...data,
          motDePasse: ''
        };
      },
      error: (erreur: any) => {
        console.error('Erreur:', erreur);
        alert('Erreur lors du chargement de l’enseignant');
      }
    });
  }

  modifierEnseignant(): void {

    this.compteService.modifierEnseignant(this.id, this.enseignant).subscribe({
      next: () => {
        alert('Enseignant modifié avec succès !');
        this.router.navigate(['/admin/comptes']);
      },
      error: (erreur: any) => {
        console.error(erreur);
        alert('Erreur lors de la modification de l’enseignant');
      }
    });
  }
}