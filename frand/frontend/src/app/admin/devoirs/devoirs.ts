import { Component, inject, OnInit, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { API, dateFr, messageErreur } from '../../core/auth';

@Component({
  selector: 'app-devoirs',
  standalone: true,
  template: `
    <header class="titre"><div><h1>Devoirs à imprimer</h1><p>Sujets PDF envoyés par les enseignants</p></div></header>
    <div class="table-carte"><table>
      <thead><tr><th>Titre</th><th>Matière / classe</th><th>Enseignant</th><th>Envoyé le</th><th>État</th><th>Actions</th></tr></thead>
      <tbody>@for (d of devoirs(); track d.id) {
        <tr><td><strong>{{ d.titre }}</strong> <small>{{ d.type }}</small><br><small>{{ d.commentaire }}</small></td>
          <td>{{ d.matiere }}<br><small>{{ d.classe }}</small></td><td>{{ d.enseignant }}</td><td>{{ dateFr(d.dateEnvoi) }}</td>
          <td><span class="puce" [class.vert]="d.statut === 'IMPRIME'">{{ d.statut === 'IMPRIME' ? 'imprimé' : 'à imprimer' }}</span></td>
          <td class="actions"><button class="btn petit" (click)="telecharger(d)">Télécharger</button>
            @if (d.statut !== 'IMPRIME') { <button class="btn petit succes" (click)="imprime(d.id)">Imprimé ✓</button> }
            <button class="btn petit danger" (click)="supprimer(d.id)">Supprimer</button></td></tr>
      } @empty { <tr><td colspan="6" class="vide">Aucun devoir reçu.</td></tr> }</tbody>
    </table></div>`
})
export class Devoirs implements OnInit {
  private http = inject(HttpClient);
  devoirs = signal<any[]>([]);
  dateFr = dateFr;
  ngOnInit(): void { this.charger(); }
  charger(): void { this.http.get<any[]>(`${API}/devoirs`).subscribe(d => this.devoirs.set(d)); }
  telecharger(d: any): void {
    this.http.get(`${API}/devoirs/${d.id}/pdf`, { responseType: 'blob' }).subscribe({
      next: blob => {
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url; a.download = d.nomFichier || 'devoir.pdf'; a.click();
        URL.revokeObjectURL(url);
      },
      error: e => alert(messageErreur(e, 'Téléchargement impossible'))
    });
  }
  imprime(id: number): void { this.http.put(`${API}/devoirs/${id}/imprime`, {}).subscribe(() => this.charger()); }
  supprimer(id: number): void {
    if (confirm('Supprimer ce devoir ?')) this.http.delete(`${API}/devoirs/${id}`).subscribe(() => this.charger());
  }
}
