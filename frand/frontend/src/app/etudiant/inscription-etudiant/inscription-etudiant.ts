
import { Component, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { EtudiantAuthService } from '../Service/etudiant_auth';
import { ClasseService, Classe } from '../../admin/services/classe.service';

@Component({
  selector: 'app-inscription-etudiant',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './inscription-etudiant.html',
  styleUrl: './inscription-etudiant.css',
})
export class InscriptionEtudiant implements OnInit {


  nom = '';
  prenom = '';
  email = '';
  numeroInscription: number | null = null;
  niveau = '';
  departement = '';
  classeId: number | null = null;
  motDePasse = '';
  confirmation = '';

  classes = signal<Classe[]>([]);
  erreur = signal('');
  succes = signal('');
  chargement = signal(false);
  voirMotDePasse = false;
  voirconMotDePasse = false;

  constructor(
    private auth: EtudiantAuthService,
    private classeService: ClasseService
  ) {}

  ngOnInit(): void {
    this.classeService.afficherClasses().subscribe({
      next: (liste) => this.classes.set(liste),
      error: () => this.erreur.set('Impossible de charger la liste des classes. Vérifiez que le serveur est démarré.')
    });
  }

  // Listes en cascade : niveau -> département -> classe
  get niveaux(): string[] {
    return this.valeursUniques(this.classes().map(c => c.niveau));
  }

  get departements(): string[] {
    if (!this.niveau) {
      return [];
    }
    return this.valeursUniques(
      this.classes().filter(c => c.niveau === this.niveau).map(c => c.departement)
    );
  }

  get classesFiltrees(): Classe[] {
    return this.classes().filter(
      c => c.niveau === this.niveau && c.departement === this.departement
    );
  }

  private valeursUniques(valeurs: string[]): string[] {
    return [...new Set(valeurs.filter(v => !!v))].sort();
  }

  choisirNiveau(valeur: string): void {
    this.niveau = valeur;
    this.departement = '';
    this.classeId = null;

    // un seul département possible : on le sélectionne
    if (this.departements.length === 1) {
      this.choisirDepartement(this.departements[0]);
    }
  }

  choisirDepartement(valeur: string): void {
    this.departement = valeur;
    this.classeId = null;

    // une seule classe possible : on la sélectionne
    const liste = this.classesFiltrees;
    if (liste.length === 1) {
      this.classeId = liste[0].id ?? null;
    }
  }

  private valider(): string {
    if (!this.nom.trim() || !this.prenom.trim()) {
      return 'Le nom et le prénom sont obligatoires.';
    }
    if (!this.email.trim()) {
      return "L'adresse email est obligatoire.";
    }
    if (!this.numeroInscription || this.numeroInscription <= 0) {
      return "Le numéro d'inscription est obligatoire.";
    }
    if (!this.niveau) {
      return 'Choisissez votre niveau.';
    }
    if (!this.departement) {
      return 'Choisissez votre département.';
    }
    if (!this.classeId) {
      return 'Choisissez votre classe.';
    }
    if (this.motDePasse.length < 6) {
      return 'Le mot de passe doit contenir au moins 6 caractères.';
    }
    if (this.motDePasse !== this.confirmation) {
      return 'Les deux mots de passe ne sont pas identiques.';
    }
    return '';
  }

  sinscrire(): void {
    this.erreur.set('');

    const probleme = this.valider();
    if (probleme) {
      this.erreur.set(probleme);
      return;
    }

    this.chargement.set(true);

    this.auth.sinscrire({
      nom: this.nom.trim(),
      prenom: this.prenom.trim(),
      email: this.email.trim(),
      motDePasse: this.motDePasse,
      numeroInscription: this.numeroInscription,
      niveau: this.niveau,
      departement: this.departement,
      classeId: this.classeId
    }).subscribe({
      next: (r) => {
        this.chargement.set(false);
        this.succes.set(r.message);
      },
      error: (e: any) => {
        this.chargement.set(false);
        this.erreur.set(
          e?.error?.message || "Inscription impossible. Vérifiez que le serveur est démarré."
        );
      }
    });
  }
}
