import { Component, inject, OnInit, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { API, messageErreur } from '../../core/auth';

@Component({
  selector: 'app-codes',
  standalone: true,
  template: `
    <header class="titre"><div><h1>Codes enseignants</h1><p>Remettez un code à chaque enseignant pour qu'il crée son compte. Un code ne sert qu'une fois.</p></div>
      <button class="btn" (click)="generer()">+ Générer un code</button></header>
    <div class="table-carte"><table>
      <thead><tr><th>Code</th><th>État</th><th>Actions</th></tr></thead>
      <tbody>@for (c of codes(); track c.id) {
        <tr><td><code>{{ c.code }}</code></td>
          <td>@if (c.utilise) { <span class="puce">utilisé par {{ c.utilisePar }}</span> } @else { <span class="puce vert">disponible</span> }</td>
          <td class="actions"><button class="btn petit danger" (click)="supprimer(c.id)">Supprimer</button></td></tr>
      } @empty { <tr><td colspan="3" class="vide">Aucun code.</td></tr> }</tbody>
    </table></div>`
})
export class Codes implements OnInit {
  private http = inject(HttpClient);
  codes = signal<any[]>([]);
  ngOnInit(): void { this.charger(); }
  charger(): void { this.http.get<any[]>(`${API}/codes`).subscribe(c => this.codes.set([...c].reverse())); }
  generer(): void { this.http.post(`${API}/codes`, {}).subscribe({ next: () => this.charger(), error: e => alert(messageErreur(e)) }); }
  supprimer(id: number): void {
    if (confirm('Supprimer ce code ?')) this.http.delete(`${API}/codes/${id}`).subscribe(() => this.charger());
  }
}
