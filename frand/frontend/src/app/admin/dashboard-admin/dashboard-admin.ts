import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { forkJoin } from 'rxjs';
import { API } from '../../core/auth';

@Component({
  selector: 'app-dashboard-admin',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './dashboard-admin.html'
})
export class DashboardAdmin implements OnInit {
  private http = inject(HttpClient);
  cartes = signal<{ titre: string; valeur: number; lien: string }[]>([]);

  ngOnInit(): void {
    const l = (u: string) => this.http.get<any[]>(`${API}/${u}`);
    forkJoin([l('etudiants/valides'), l('enseignants'), l('examens'), l('etudiants/demandes'), l('devoirs'), l('demandes-enseignants')])
      .subscribe(([e, p, x, d, v, m]) => this.cartes.set([
        { titre: 'Étudiants validés', valeur: e.length, lien: '/admin/etudiants' },
        { titre: 'Enseignants', valeur: p.length, lien: '/admin/comptes' },
        { titre: 'Examens planifiés', valeur: x.length, lien: '/admin/examens' },
        { titre: 'Inscriptions en attente', valeur: d.length, lien: '/admin/demandes' },
        { titre: 'Devoirs à imprimer', valeur: v.filter(y => y.statut === 'ENVOYE').length, lien: '/admin/devoirs' },
        { titre: 'Messages non traités', valeur: m.filter(y => y.statut === 'EN_ATTENTE').length, lien: '/admin/messages' }
      ]));
  }
}
