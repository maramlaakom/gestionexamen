import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { ouvrirSession, fermerSession } from '../../core/auth';

export interface EnseignantSession {
  id: number;
  nom: string;
  prenom: string;
  email: string;
  role: string;
}

@Injectable({
  providedIn: 'root'
})
export class EnseignantAuthService {

  private api = 'https://gestionexamenbackend.onrender.com/api/auth';
  private cle = 'enseignant';

  constructor(private http: HttpClient) {}

  seConnecter(email: string, motDePasse: string): Observable<EnseignantSession> {
    return this.http
      .post<EnseignantSession>(`${this.api}/login/enseignant`, { email, motDePasse })
      .pipe(tap((u: any) => {
        ouvrirSession(u.token, 'ENSEIGNANT');
        sessionStorage.setItem(this.cle, JSON.stringify(u));
      }));
  }

  session(): EnseignantSession | null {
    try {
      const brut = sessionStorage.getItem(this.cle);
      return brut ? JSON.parse(brut) as EnseignantSession : null;
    } catch {
      return null;
    }
  }

  seDeconnecter(): void {
    this.http.post(`${this.api}/deconnexion`, {}).subscribe({ error: () => {} });
    queueMicrotask(fermerSession);
  }
}
