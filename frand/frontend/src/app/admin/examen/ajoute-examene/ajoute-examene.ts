import { Component, OnInit, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { ExamenService, ExamenRequest, Groupe } from '../../services/examen.service';
import { MatiereService, Matiere } from '../../services/matiere.service';
import { ClasseService, Classe } from '../../services/classe.service';
import { SalleService, Salle } from '../../services/salle.service';
import { gerercomptes, Enseignant } from '../../services/compte.service';

@Component({
  selector: 'app-ajouter-examen',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './ajoute-examene.html',
  styleUrl: './ajoute-examene.css',
})
export class AjouterExamen implements OnInit {

  matieres = signal<Matiere[]>([]);
  classes = signal<Classe[]>([]);
  salles = signal<Salle[]>([]);
  enseignants = signal<Enseignant[]>([]);

  // L'admin ne remplit que ça
  nom = '';
  matiereId: number | null = null;
  dateExamen = '';
  classesChoisies = signal<number[]>([]);

  // Optionnels : si vides, l'application choisit
  dureeMinutes: number | null = 120;
  heureDebut = '';

  // Proposition de l'application (modifiable avant enregistrement)
  proposition = signal<ExamenRequest | null>(null);
  heureDebutProp = '';
  heureFinProp = '';
  groupes: Groupe[] = [];
  erreur = signal('');
  chargement = signal(false);

  constructor(
    private examenService: ExamenService,
    private matiereService: MatiereService,
    private classeService: ClasseService,
    private salleService: SalleService,
    private compteService: gerercomptes,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.matiereService.afficherMatieres().subscribe({ next: d => this.matieres.set(d) });
    this.classeService.afficherClasses().subscribe({ next: d => this.classes.set(d) });
    this.salleService.afficherSalles().subscribe({ next: d => this.salles.set(d) });
    this.compteService.afficherEnseignants().subscribe({ next: d => this.enseignants.set(d) });
  }

  estCochee(id: number | undefined): boolean {
    return id !== undefined && this.classesChoisies().includes(id);
  }

  basculerClasse(id: number | undefined): void {
    if (id === undefined) return;
    const l = this.classesChoisies();
    this.classesChoisies.set(l.includes(id) ? l.filter(x => x !== id) : [...l, id]);
    this.proposition.set(null);
  }

  private requete(avecGroupes: boolean): ExamenRequest {
    return {
      nom: this.nom,
      matiereId: this.matiereId,
      dateExamen: this.dateExamen,
      heureDebut: avecGroupes ? this.heureDebutProp : (this.heureDebut || null),
      heureFin: avecGroupes ? this.heureFinProp : null,
      dureeMinutes: avecGroupes ? null : this.dureeMinutes,
      classeIds: this.classesChoisies(),
      groupes: avecGroupes ? this.groupes : null
    };
  }

  private valide(): boolean {
    if (!this.matiereId || !this.dateExamen) {
      this.erreur.set('Choisissez une matière et une date.');
      return false;
    }
    if (this.classesChoisies().length === 0) {
      this.erreur.set('Choisissez au moins une classe.');
      return false;
    }
    return true;
  }

  proposer(): void {
    this.erreur.set('');
    if (!this.valide()) return;
    this.chargement.set(true);
    this.examenService.proposer(this.requete(false)).subscribe({
      next: (p) => {
        this.chargement.set(false);
        this.heureDebutProp = (p.heureDebut ?? '').substring(0, 5);
        this.heureFinProp = (p.heureFin ?? '').substring(0, 5);
        this.groupes = p.groupes ?? [];
        this.proposition.set(p);
      },
      error: (e: any) => {
        this.chargement.set(false);
        this.proposition.set(null);
        this.erreur.set(e?.error?.message || e?.error?.detail || "Impossible de proposer un créneau");
      }
    });
  }

  changerSalle(g: Groupe, id: number): void {
    g.salleId = Number(id);
    g.salleNom = this.salles().find(s => s.id === g.salleId)?.nom;
  }

  changerEnseignant(g: Groupe, id: number): void {
    g.enseignantId = Number(id);
  }

  enregistrer(): void {
    this.erreur.set('');
    if (!this.valide()) return;
    this.chargement.set(true);
    this.examenService.ajouterExamen(this.requete(true)).subscribe({
      next: () => {
        this.chargement.set(false);
        alert('Examen ajouté avec succès !');
        this.router.navigate(['/admin/examens']);
      },
      error: (e: any) => {
        this.chargement.set(false);
        // Conflit (classe, salle, enseignant, capacité, tawjih) : le backend explique pourquoi
        this.erreur.set(e?.error?.message || e?.error?.detail || "Erreur lors de l'ajout de l'examen");
      }
    });
  }
}
