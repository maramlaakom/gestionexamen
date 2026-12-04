import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

/** Un examen vu par un étudiant : SA salle et SA place uniquement. */
export interface ExamenEtudiant {
  examenId: number;
  matiere: string;
  dateExamen: string;
  heureDebut: string;
  heureFin: string;
  classe: string;
  salle: string | null;
  place: number | null;
}

/** Une salle surveillée par un enseignant. */
export interface Surveillance {
  examenId: number;
  matiere: string;
  dateExamen: string;
  heureDebut: string;
  heureFin: string;
  salle: string;
  classe: string;
  effectif: number | null;
}

@Injectable({
  providedIn: 'root'
})
export class EspaceService {

  private api = 'https://gestionexamenbackend.onrender.com/api/espace';

  constructor(private http: HttpClient) {}

  examensEtudiant(etudiantId: number): Observable<ExamenEtudiant[]> {
    return this.http.get<ExamenEtudiant[]>(`${this.api}/etudiant/${etudiantId}/examens`);
  }

  surveillancesEnseignant(enseignantId: number): Observable<Surveillance[]> {
    return this.http.get<Surveillance[]>(`${this.api}/enseignant/${enseignantId}/surveillances`);
  }
}
