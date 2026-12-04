import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Enseignant {
  id?: number;
  nom: string;
  prenom: string;
  email: string;
  motDePasse?: string;
  role?: string;
  codeEnseignant: string;
  classes?: Classe[];
}

export interface Classe {
  id: number;
  nom?: string;
  niveau?: string;
  departement?: string;
  section?: string | null;
}

export interface Etudiant {
  id?: number;
  nom: string;
  prenom: string;
  email: string;
  motDePasse?: string;
  role?: string;
  statutCompte?: string;
  numeroInscription?: number | null;
  classe?: Classe | null;
}

@Injectable({
  providedIn: 'root'
})
export class gerercomptes {

  private apiUrl = 'https://gestionexamenbackend.onrender.com/api/enseignants';
  private apiEtudiants = 'https://gestionexamenbackend.onrender.com/api/etudiants';
  private apiClasses = 'https://gestionexamenbackend.onrender.com/api/classes';

  constructor(private http: HttpClient) {}

  // ========== ENSEIGNANTS ==========
  afficherEnseignants(): Observable<Enseignant[]> {
    return this.http.get<Enseignant[]>(this.apiUrl);
  }

  chercherEnseignant(id: number): Observable<Enseignant> {
    return this.http.get<Enseignant>(`${this.apiUrl}/${id}`);
  }

  ajouterEnseignant(enseignant: Enseignant): Observable<Enseignant> {
    return this.http.post<Enseignant>(this.apiUrl, enseignant);
  }

  modifierEnseignant(id: number, enseignant: Enseignant): Observable<Enseignant> {
    return this.http.put<Enseignant>(`${this.apiUrl}/${id}`, enseignant);
  }

  supprimerEnseignant(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  // ========== ETUDIANTS ==========

  // étudiants validés
  afficherEtudiants(): Observable<Etudiant[]> {
    return this.http.get<Etudiant[]>(`${this.apiEtudiants}/valides`);
  }

  chercherEtudiant(id: number): Observable<Etudiant> {
    return this.http.get<Etudiant>(`${this.apiEtudiants}/${id}`);
  }

  ajouterEtudiant(etudiant: Etudiant): Observable<Etudiant> {
    return this.http.post<Etudiant>(this.apiEtudiants, etudiant);
  }

  modifierEtudiant(id: number, etudiant: Etudiant): Observable<Etudiant> {
    return this.http.put<Etudiant>(`${this.apiEtudiants}/${id}`, etudiant);
  }

  supprimerEtudiant(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiEtudiants}/${id}`);
  }

  // ========== DEMANDES D'INSCRIPTION ==========
  afficherDemandes(): Observable<Etudiant[]> {
    return this.http.get<Etudiant[]>(`${this.apiEtudiants}/demandes`);
  }

  accepterDemande(id: number): Observable<Etudiant> {
    return this.http.put<Etudiant>(`${this.apiEtudiants}/${id}/accepter`, {});
  }

  refuserDemande(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiEtudiants}/${id}/refuser`);
  }

  // ========== CLASSES (liste déroulante) ==========
  afficherClasses(): Observable<Classe[]> {
    return this.http.get<Classe[]>(this.apiClasses);
  }
}