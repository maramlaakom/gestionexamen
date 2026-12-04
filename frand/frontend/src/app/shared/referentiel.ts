import { Component, inject, model, OnInit, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { API } from '../core/auth';

export interface Departement { nom: string; niveaux: { nom: string; sections: string[] }[]; }
export interface Filiere { departement: string; niveau: string; section: string; }

export const filiereVide = (): Filiere => ({ departement: '', niveau: '', section: '' });

export function filiereComplete(f: Filiere): boolean {
  return !!f.departement && !!f.niveau && (f.niveau === '1ère année' || !!f.section);
}

export function memeFiliere(x: { departement?: string | null; niveau?: string | null; section?: string | null }, f: Filiere): boolean {
  return x.departement === f.departement && x.niveau === f.niveau
    && (f.niveau === '1ère année' || x.section === f.section);
}

/** Listes en cascade : département -> niveau -> section (pas de section en 1ère année). */
@Component({
  selector: 'app-filiere',
  standalone: true,
  template: `
    <div class="grille trois">
      <label class="champ">Département
        <select [value]="valeur().departement" (change)="choisir('departement', $any($event.target).value)">
          <option value="">Choisir…</option>
          @for (d of arbre(); track d.nom) { <option [value]="d.nom" [selected]="d.nom === valeur().departement">{{ d.nom }}</option> }
        </select>
      </label>
      @if (valeur().departement) {
        <label class="champ">Niveau
          <select (change)="choisir('niveau', $any($event.target).value)">
            <option value="">Choisir…</option>
            @for (n of niveaux(); track n.nom) { <option [value]="n.nom" [selected]="n.nom === valeur().niveau">{{ n.nom }}</option> }
          </select>
        </label>
      }
      @if (sections().length) {
        <label class="champ">Section
          <select (change)="choisir('section', $any($event.target).value)">
            <option value="">Choisir…</option>
            @for (s of sections(); track s) { <option [value]="s" [selected]="s === valeur().section">{{ s }}</option> }
          </select>
        </label>
      }
    </div>`
})
export class ChoixFiliere implements OnInit {
  valeur = model<Filiere>(filiereVide());
  private http = inject(HttpClient);
  arbre = signal<Departement[]>([]);

  ngOnInit(): void {
    this.http.get<Departement[]>(`${API}/referentiel`).subscribe(a => this.arbre.set(a));
  }
  niveaux() { return this.arbre().find(d => d.nom === this.valeur().departement)?.niveaux ?? []; }
  sections() { return this.niveaux().find(n => n.nom === this.valeur().niveau)?.sections ?? []; }

  choisir(cle: keyof Filiere, v: string): void {
    const f = { ...this.valeur(), [cle]: v };
    if (cle === 'departement') { f.niveau = ''; f.section = ''; }
    if (cle === 'niveau') f.section = '';
    this.valeur.set(f);
  }
}
