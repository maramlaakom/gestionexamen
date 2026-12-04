import { inject } from '@angular/core';
import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { CanActivateFn, Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

export const API = 'https://gestionexamenbackend.onrender.com/api';
export type Role = 'ADMIN' | 'ENSEIGNANT' | 'ETUDIANT';

export function ouvrirSession(token: string, role: Role): void {
  sessionStorage.setItem('jeton', token);
  sessionStorage.setItem('role', role);
}

export function fermerSession(): void {
  sessionStorage.clear();
}

/** Ajoute le jeton à chaque appel et renvoie à l'accueil si la session a expiré. */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const router = inject(Router);
  const jeton = sessionStorage.getItem('jeton');
  const envoi = jeton && req.url.startsWith(API)
    ? req.clone({ setHeaders: { Authorization: `Bearer ${jeton}` } })
    : req;
  return next(envoi).pipe(catchError((e: HttpErrorResponse) => {
    if (e.status === 401 && !req.url.includes('/auth/')) {
      fermerSession();
      router.navigate(['/']);
    }
    return throwError(() => e);
  }));
};

export function exigerRole(role: Role, connexion: string): CanActivateFn {
  return () => sessionStorage.getItem('role') === role
    ? true
    : inject(Router).createUrlTree([connexion]);
}

export function messageErreur(e: any, defaut = 'Une erreur est survenue'): string {
  if (e?.status === 0) return 'Serveur injoignable. Vérifiez que le backend est démarré.';
  return e?.error?.message || defaut;
}

export function dateFr(d: string): string {
  return d ? new Date(d.substring(0, 10) + 'T00:00:00').toLocaleDateString('fr-FR',
    { weekday: 'short', day: 'numeric', month: 'long', year: 'numeric' }) : '';
}

export const heure = (h: string) => (h ?? '').substring(0, 5);
