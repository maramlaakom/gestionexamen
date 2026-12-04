
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Classe {
  id?: number;
  nom: string;
  niveau: string;
  departement: string;
  section?: string | null;
}

// DTO : classe + nombre réel d'étudiants
export interface ClasseEffectifDTO {
  classe: Classe;
  nombreEtudiants: number;
}

@Injectable({
  providedIn: 'root'
})
export class ClasseService {

  private apiUrl = 'https://gestionexamenbackend.onrender.com/api/classes';

  constructor(private http: HttpClient) {}

  // Afficher toutes les classes
  afficherClasses(): Observable<Classe[]> {
    return this.http.get<Classe[]>(this.apiUrl);
  }

  // Afficher les classes avec le nombre d'étudiants
  afficherClassesAvecEffectif(): Observable<ClasseEffectifDTO[]> {
    return this.http.get<ClasseEffectifDTO[]>(
      `${this.apiUrl}/avec-effectif`
    );
  }

  // Ajouter une classe
  ajouterClasse(classe: Classe): Observable<Classe> {
    return this.http.post<Classe>(this.apiUrl, classe);
  }

  // Chercher une classe
  chercherClasse(id: number): Observable<Classe> {
    return this.http.get<Classe>(`${this.apiUrl}/${id}`);
  }

  // Modifier une classe
  modifierClasse(id: number, classe: Classe): Observable<Classe> {
    return this.http.put<Classe>(`${this.apiUrl}/${id}`, classe);
  }

  // Supprimer une classe
  supprimerClasse(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

}
