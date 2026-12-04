import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export type RoleEspace = 'admin' | 'etudiant' | 'enseignant';

/** Page de connexion de chaque espace (pour les liens "Retour à la connexion"). */
export const LOGIN_PAR_ROLE: Record<RoleEspace, string> = {
  admin: '/admin-login',
  etudiant: '/etudiant-login',
  enseignant: '/enseignant-login'
};

export function roleValide(valeur: string | null): RoleEspace {
  return valeur === 'admin' || valeur === 'enseignant' ? valeur : 'etudiant';
}

@Injectable({
  providedIn: 'root'
})
export class RecuperationService {

  private api = 'https://gestionexamenbackend.onrender.com/api/auth';

  constructor(private http: HttpClient) {}

  /** Envoie le lien de réinitialisation (même réponse que l'email existe ou non). */
  demander(email: string, role: RoleEspace): Observable<{ message: string }> {
    return this.http.post<{ message: string }>(`${this.api}/mot-de-passe-oublie`, { email, role });
  }

  reinitialiser(token: string, motDePasse: string): Observable<{ message: string; role: string }> {
    return this.http.post<{ message: string; role: string }>(
      `${this.api}/reinitialiser-mot-de-passe`,
      { token, motDePasse }
    );
  }
}
