import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface ClasseRef {
  id: number;
  nom: string;
  niveau: string;
  departement: string;
}

/** Un groupe = une partie d'une classe, dans UNE salle, avec UN surveillant. */
export interface Groupe {
  classeId: number;
  classeNom?: string;
  departement?: string;
  numero?: number;
  effectif: number;
  salleId: number;
  salleNom?: string;
  enseignantId: number;
  enseignantNom?: string;
}

/** Ce que l'admin envoie : seuls matiereId, dateExamen et classeIds sont obligatoires. */
export interface ExamenRequest {
  nom?: string;
  matiereId: number | null;
  dateExamen: string;
  heureDebut?: string | null;
  heureFin?: string | null;
  dureeMinutes?: number | null;
  classeIds: number[];
  groupes?: Groupe[] | null;
}

/** Ce que le backend renvoie. */
export interface Examen {
  id?: number;
  nom: string;
  dateExamen: string;
  heureDebut: string;
  heureFin: string;
  dureeMinutes?: number;
  matiereId?: number;
  matiereNom?: string;
  semestre?: string;
  classes?: ClasseRef[];
  groupes?: Groupe[];
}

@Injectable({
  providedIn: 'root'
})
export class ExamenService {

  private apiUrl = 'http://localhost:8081/api/examens';

  constructor(private http: HttpClient) {}

  afficherExamens(): Observable<Examen[]> {
    return this.http.get<Examen[]>(this.apiUrl);
  }

  /** Demande à l'application de proposer heure + groupes + salles + surveillants (rien n'est enregistré). */
  proposer(req: ExamenRequest, idExamen?: number): Observable<ExamenRequest> {
    const url = idExamen ? `${this.apiUrl}/${idExamen}/proposer` : `${this.apiUrl}/proposer`;
    return this.http.post<ExamenRequest>(url, req);
  }

  ajouterExamen(req: ExamenRequest): Observable<Examen> {
    return this.http.post<Examen>(this.apiUrl, req);
  }

  chercherExamen(id: number): Observable<Examen> {
    return this.http.get<Examen>(`${this.apiUrl}/${id}`);
  }

  modifierExamen(id: number, req: ExamenRequest): Observable<Examen> {
    return this.http.put<Examen>(`${this.apiUrl}/${id}`, req);
  }

  supprimerExamen(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
