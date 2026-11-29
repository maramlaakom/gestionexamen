import { Component, OnInit, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { gerercomptes, Etudiant, Classe } from '../../services/compte.service';

@Component({
  selector: 'app-ajouteretudiant',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './ajouteretudiant.html',
  styleUrl: './ajouteretudiant.css',
})
export class Ajouteretudiant implements OnInit {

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
    private router: Router
  ) {}

  ngOnInit(): void {
    this.com.afficherClasses().subscribe({
      next: (data) => this.classes.set(data),
      error: (e) => console.error('Erreur classes', e)
    });
  }

  enregistrerEtudiant(): void {

    if (!this.etudiant.nom.trim()) {
      alert("Veuillez saisir le nom de l'étudiant");
      return;
    }

    if (!this.etudiant.prenom.trim()) {
      alert("Veuillez saisir le prénom de l'étudiant");
      return;
    }

    if (!this.etudiant.email.trim()) {
      alert("Veuillez saisir l'email de l'étudiant");
      return;
    }

    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(this.etudiant.email.trim())) {
      alert("Veuillez saisir un email valide");
      return;
    }

    if (!this.etudiant.motDePasse?.trim()) {
      alert("Veuillez saisir le mot de passe");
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

    this.com.ajouterEtudiant(etu).subscribe({
      next: () => {
        alert('Étudiant ajouté avec succès !');
        this.router.navigate(['/admin/etudiants']);
      },
      error: (erreur) => {
        console.error('Erreur:', erreur);
        alert("Erreur lors de l'ajout de l'étudiant");
      }
    });
  }
}