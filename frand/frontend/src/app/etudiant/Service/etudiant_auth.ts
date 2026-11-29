import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

export interface EtudiantSession {
  id: number;
  nom: string;
  prenom: string;
  email: string;
  role: string;
  classeId: number | null;
  classeNom: string | null;
}

export interface InscriptionEtudiant {
  nom: string;
  prenom: string;
  email: string;
  motDePasse: string;
  numeroInscription: number | null;
  niveau: string;
  departement: string;
  classeId: number | null;
}

@Injectable({
  providedIn: 'root'
})
export class EtudiantAuthService {

  private api = 'http://localhost:8081/api/auth';
  private cle = 'etudiant';

  constructor(private http: HttpClient) {}

  seConnecter(email: string, motDePasse: string): Observable<EtudiantSession> {
    return this.http
      .post<EtudiantSession>(`${this.api}/login/etudiant`, { email, motDePasse })
      .pipe(tap(u => sessionStorage.setItem(this.cle, JSON.stringify(u))));
  }

  sinscrire(donnees: InscriptionEtudiant): Observable<{ message: string }> {
    return this.http.post<{ message: string }>(`${this.api}/inscription/etudiant`, donnees);
  }

  session(): EtudiantSession | null {
    try {
      const brut = sessionStorage.getItem(this.cle);
      return brut ? JSON.parse(brut) as EtudiantSession : null;
    } catch {
      return null;
    }
  }

  seDeconnecter(): void {
    sessionStorage.removeItem(this.cle);
  }
}
