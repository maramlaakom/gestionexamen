import { Component, OnInit, signal, inject, ChangeDetectorRef } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { gerercomptes, Etudiant, Classe } from '../../services/compte.service';

@Component({
  selector: 'app-modifieretudiant',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './modifieretudiant.html',
})
export class Modifieretudiant implements OnInit {

  private vue = inject(ChangeDetectorRef);
  id!: number;
  classes = signal<Classe[]>([]);
  classeId: number | null = null;

  etudiant: Etudiant = {
    nom: '',
    prenom: '',
    email: '',
    motDePasse: '',
    numeroInscription: null
  };

  afficherMotDePasse = false;

  constructor(
    private com: gerercomptes,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.id = Number(this.route.snapshot.paramMap.get('id'));

    this.com.afficherClasses().subscribe({
      next: (data) => this.classes.set(data),
      error: (e) => console.error('Erreur classes', e)
    });

    this.com.chercherEtudiant(this.id).subscribe({
      next: (data: Etudiant) => {
        this.etudiant = { ...data, motDePasse: '' };   // vide = mot de passe inchangé
        this.classeId = data.classe?.id ?? null;
        this.vue.markForCheck();
      },
      error: (e) => {
        console.error(e);
        alert("Erreur lors du chargement de l'étudiant");
      }
    });
  }

  modifierEtudiant(): void {

    if (!this.etudiant.nom.trim()) {
      alert("Veuillez saisir le nom de l'étudiant");
      return;
    }

    if (!this.etudiant.prenom.trim()) {
      alert("Veuillez saisir le prénom de l'étudiant");
      return;
    }

    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(this.etudiant.email.trim())) {
      alert("Veuillez saisir un email valide");
      return;
    }

    if (!this.classeId) {
      alert("Veuillez choisir la classe de l'étudiant");
      return;
    }

    const etu: Etudiant = {
      ...this.etudiant,
      classe: { id: this.classeId }
    };

    this.com.modifierEtudiant(this.id, etu).subscribe({
      next: () => {
        alert('Étudiant modifié avec succès !');
        this.router.navigate(['/admin/etudiants']);
      },
      error: (erreur) => {
        console.error('Erreur:', erreur);
        alert("Erreur lors de la modification de l'étudiant");
      }
    });
  }
}