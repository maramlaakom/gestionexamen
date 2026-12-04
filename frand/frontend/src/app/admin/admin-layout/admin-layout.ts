import { Component, inject } from '@angular/core';
import { Router, RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { API, fermerSession } from '../../core/auth';

@Component({
  selector: 'app-admin-layout',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './admin-layout.html'
})
export class AdminLayout {
  private router = inject(Router);
  private http = inject(HttpClient);

  menu = [
    ['dashboard', '📊', 'Tableau de bord'], ['comptes', '👥', 'Comptes'], ['codes', '🔑', 'Codes enseignants'],
    ['classes', '🏫', 'Classes'], ['matieres', '📚', 'Matières'], ['salles', '🚪', 'Salles'],
    ['examens', '📝', 'Examens'], ['devoirs', '🖨️', 'Devoirs à imprimer'], ['messages', '✉️', 'Messages']
  ];

  seDeconnecter(): void {
    this.http.post(`${API}/auth/deconnexion`, {}).subscribe({ error: () => {} });
    // le jeton est déjà joint à la requête ci-dessus
    queueMicrotask(() => { fermerSession(); this.router.navigate(['/']); });
  }
}
