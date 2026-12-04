import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API } from '../../core/auth';

export interface LigneExamen {
  classeId: number; classeNom: string; salleId: number; salleNom: string;
  enseignantId: number | null; enseignantNom: string | null; effectif: number;
}
export interface Examen {
  id: number; nom: string; dateExamen: string; heureDebut: string; heureFin: string;
  matiereId: number; matiereNom: string; departement: string; niveau: string; section: string | null;
  classes: LigneExamen[];
}
export interface ExamenPayload {
  matiereId: number; dateExamen: string; heureDebut: string; heureFin: string;
  classes: { classeId: number; salleId: number | null; enseignantId: number | null }[];
}
export interface Disponibilites { sallesOccupees: number[]; classesOccupees: number[]; enseignantsOccupes: number[]; }

@Injectable({ providedIn: 'root' })
export class ExamenService {
  private url = `${API}/examens`;
  constructor(private http: HttpClient) {}

  lister(): Observable<Examen[]> { return this.http.get<Examen[]>(this.url); }
  chercher(id: number): Observable<Examen> { return this.http.get<Examen>(`${this.url}/${id}`); }
  planifier(examens: ExamenPayload[]) { return this.http.post<Examen[]>(`${this.url}/session`, { examens }); }
  modifier(id: number, p: ExamenPayload) { return this.http.put<Examen>(`${this.url}/${id}`, p); }
  supprimer(id: number) { return this.http.delete<void>(`${this.url}/${id}`); }

  disponibilites(date: string, debut: string, fin: string, exclure?: number) {
    const params: Record<string, string> = { date, debut, fin };
    if (exclure) params['exclure'] = String(exclure);
    return this.http.get<Disponibilites>(`${this.url}/disponibilites`, { params });
  }
}
