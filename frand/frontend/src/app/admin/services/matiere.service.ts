
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Matiere {
  id?: number;
  nom: string;
  semestre: string;
  cofficient: number;
  departement?: string | null;
  niveau?: string | null;
  section?: string | null;
}

@Injectable({
  providedIn: 'root'
})
export class MatiereService {

  private apiUrl = 'https://gestionexamenbackend.onrender.com/api/matieres';

  constructor(private http: HttpClient) {}

  afficherMatieres(): Observable<Matiere[]> {
    return this.http.get<Matiere[]>(this.apiUrl);
  }

  ajouterMatiere(matiere: Matiere): Observable<Matiere> {
    return this.http.post<Matiere>(this.apiUrl, matiere);
  }

  chercherMatiere(id: number): Observable<Matiere> {
    return this.http.get<Matiere>(`${this.apiUrl}/${id}`);
  }

  modifierMatiere(id: number, matiere: Matiere): Observable<Matiere> {
    return this.http.put<Matiere>(`${this.apiUrl}/${id}`, matiere);
  }

  supprimerMatiere(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
