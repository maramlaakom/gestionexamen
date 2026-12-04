import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ExamenService, ExamenPayload, Disponibilites, Examen } from '../../services/examen.service';
import { MatiereService, Matiere } from '../../services/matiere.service';
import { ClasseService, Classe } from '../../services/classe.service';
import { SalleService, Salle } from '../../services/salle.service';
import { gerercomptes, Enseignant } from '../../services/compte.service';
import { ChoixFiliere, Filiere, filiereComplete, filiereVide, memeFiliere } from '../../../shared/referentiel';
import { messageErreur, dateFr } from '../../../core/auth';

interface Ligne { classe: Classe; salleId: number | null; enseignantId: number | null; }
interface Bloc {
  matiere: Matiere; date: string; debut: string; fin: string;
  lignes: Ligne[]; pris: Disponibilites | null;
}
type Champ = 'salleId' | 'enseignantId';

/** Planification : filière -> matières -> créneau par matière -> salle par classe. Sert aussi à modifier un examen. */
@Component({
  selector: 'app-ajouter-examen',
  standalone: true,
  imports: [RouterLink, ChoixFiliere],
  templateUrl: './ajoute-examene.html'
})
export class AjouterExamen implements OnInit {
  private examens = inject(ExamenService);
  private matieresS = inject(MatiereService);
  private classesS = inject(ClasseService);
  private sallesS = inject(SalleService);
  private comptes = inject(gerercomptes);
  private router = inject(Router);

  id = Number(inject(ActivatedRoute).snapshot.paramMap.get('id')) || 0;
  matieres = signal<Matiere[]>([]);
  classes = signal<Classe[]>([]);
  salles = signal<Salle[]>([]);
  enseignants = signal<Enseignant[]>([]);
  planifiees = signal<number[]>([]);
  filiere = signal<Filiere>(filiereVide());
  blocs = signal<Bloc[]>([]);
  erreur = signal('');
  envoi = signal(false);
  complete = computed(() => filiereComplete(this.filiere()));
  classesFiliere = computed(() => this.classes().filter(c => memeFiliere(c, this.filiere())));
  aujourdhui = new Date().toLocaleDateString('en-CA');
  dateFr = dateFr;

  ngOnInit(): void {
    this.examens.lister().subscribe(l => this.planifiees.set(l.map(x => x.matiereId)));
    forkJoin({
      m: this.matieresS.afficherMatieres(), c: this.classesS.afficherClasses(),
      s: this.sallesS.afficherSalles(), e: this.comptes.afficherEnseignants()
    }).subscribe({
      next: r => {
        this.matieres.set(r.m); this.classes.set(r.c); this.salles.set(r.s); this.enseignants.set(r.e);
        if (this.id) this.examens.chercher(this.id).subscribe(x => this.charger(x));
      },
      error: e => this.erreur.set(messageErreur(e))
    });
  }

  private charger(x: Examen): void {
    this.filiere.set({ departement: x.departement ?? '', niveau: x.niveau ?? '', section: x.section ?? '' });
    const matiere = this.matieres().find(m => m.id === x.matiereId);
    if (!matiere) return;
    const lignes = this.classesFiliere().map(classe => {
      const l = x.classes.find(y => y.classeId === classe.id);
      return { classe, salleId: l?.salleId ?? null, enseignantId: l?.enseignantId ?? null };
    });
    this.blocs.set([{ matiere, date: x.dateExamen, debut: x.heureDebut.substring(0, 5),
      fin: x.heureFin.substring(0, 5), lignes, pris: null }]);
    this.actualiser(matiere.id!);
  }

  changerFiliere(f: Filiere): void {
    this.filiere.set(f);
    this.blocs.set([]);
    this.erreur.set('');
  }

  matieresFiliere(): Matiere[] {
    return this.matieres().filter(m => memeFiliere(m, this.filiere()) && !this.planifiees().includes(m.id!));
  }

  choisie(id: number): boolean { return this.blocs().some(b => b.matiere.id === id); }

  basculer(m: Matiere): void {
    this.blocs.update(l => this.choisie(m.id!)
      ? l.filter(b => b.matiere.id !== m.id)
      : [...l, { matiere: m, date: '', debut: '08:30', fin: '10:30', pris: null,
          lignes: this.classesFiliere().map(classe => ({ classe, salleId: null, enseignantId: null })) }]);
  }

  private modifierBloc(id: number, f: (b: Bloc) => Bloc): void {
    this.blocs.update(l => l.map(b => b.matiere.id === id ? f(b) : b));
  }

  creneau(id: number, champ: 'date' | 'debut' | 'fin', v: string): void {
    // le créneau change : les salles sont à rechoisir
    this.modifierBloc(id, b => ({ ...b, [champ]: v, pris: null,
      lignes: b.lignes.map(l => ({ ...l, salleId: null, enseignantId: null })) }));
    this.actualiser(id);
  }

  pret(b: Bloc): boolean { return !!b.date && !!b.debut && !!b.fin && b.debut < b.fin; }

  private actualiser(id: number): void {
    const b = this.blocs().find(x => x.matiere.id === id);
    if (!b || !this.pret(b)) return;
    this.examens.disponibilites(b.date, b.debut, b.fin, this.id || undefined).subscribe({
      next: pris => this.modifierBloc(id, x =>
        x.date === b.date && x.debut === b.debut && x.fin === b.fin ? { ...x, pris } : x),
      error: e => this.erreur.set(messageErreur(e))
    });
  }

  private seChevauchent(a: Bloc, b: Bloc): boolean {
    return a.date === b.date && a.debut < b.fin && b.debut < a.fin;
  }

  /** Salles (ou surveillants) encore libres : ni pris en base, ni choisis ailleurs sur le même créneau. */
  libres<T extends { id?: number }>(tous: T[], b: Bloc, ligne: Ligne, champ: Champ): T[] {
    const occupes = new Set<number>(champ === 'salleId' ? b.pris?.sallesOccupees : b.pris?.enseignantsOccupes);
    for (const autre of this.blocs()) {
      if (autre !== b && !this.seChevauchent(autre, b)) continue;
      for (const l of autre.lignes) {
        if (l !== ligne && l[champ]) occupes.add(l[champ]!);
      }
    }
    return tous.filter(x => x.id === ligne[champ] || !occupes.has(x.id!));
  }

  choisir(b: Bloc, classeId: number, champ: Champ, v: string): void {
    this.modifierBloc(b.matiere.id!, x => ({ ...x,
      lignes: x.lignes.map(l => l.classe.id === classeId ? { ...l, [champ]: v ? Number(v) : null } : l) }));
  }

  classeOccupee(b: Bloc, l: Ligne): boolean {
    return !!b.pris?.classesOccupees.includes(l.classe.id!)
      || this.blocs().some(x => x !== b && this.seChevauchent(x, b));
  }

  private probleme(): string {
    if (!this.blocs().length) return 'Choisissez au moins une matière.';
    for (const b of this.blocs()) {
      const n = b.matiere.nom;
      if (!this.pret(b)) return `${n} : indiquez la date et un horaire valide.`;
      if (b.debut < '08:30' || b.fin > '18:00') return `${n} : horaire entre 08:30 et 18:00.`;
      if (!b.lignes.length) return `${n} : aucune classe dans cette filière.`;
      if (b.lignes.some(l => !l.salleId)) return `${n} : choisissez une salle pour chaque classe.`;
      if (b.lignes.some(l => this.classeOccupee(b, l))) return `${n} : les classes ont déjà un examen sur ce créneau.`;
    }
    return '';
  }

  enregistrer(): void {
    const p = this.probleme();
    this.erreur.set(p);
    if (p) return;
    const donnees: ExamenPayload[] = this.blocs().map(b => ({
      matiereId: b.matiere.id!, dateExamen: b.date, heureDebut: b.debut, heureFin: b.fin,
      classes: b.lignes.map(l => ({ classeId: l.classe.id!, salleId: l.salleId, enseignantId: l.enseignantId }))
    }));
    this.envoi.set(true);
    const suite = {
      next: () => {
        alert('Planning enregistré et envoyé aux étudiants et enseignants.');
        this.router.navigate(['/admin/examens']);
      },
      error: (e: any) => { this.envoi.set(false); this.erreur.set(messageErreur(e)); }
    };
    if (this.id) this.examens.modifier(this.id, donnees[0]).subscribe(suite);
    else this.examens.planifier(donnees).subscribe(suite);
  }
}
