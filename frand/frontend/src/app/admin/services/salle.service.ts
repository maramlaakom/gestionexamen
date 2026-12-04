
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API } from '../../core/auth';

export interface Salle {
  id: number;
  nom: string;
  capacite: number;
}

@Injectable({ providedIn: 'root' })
export class SalleService {

  constructor(private http: HttpClient) {}

  afficherSalles(): Observable<Salle[]> {
    return this.http.get<Salle[]>(`${API}/salles`);
  }
}