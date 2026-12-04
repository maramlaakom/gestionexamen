import { Component, inject, OnInit, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { API, dateFr, messageErreur } from '../../core/auth';

@Component({
  selector: 'app-messages',
  standalone: true,
  template: `
    <header class="titre"><div><h1>Messages des enseignants</h1><p>Accepter une indisponibilité remplace automatiquement le surveillant ce jour-là</p></div></header>
    @for (m of messages(); track m.id) {
      <article class="carte">
        <div class="titre"><div><h2>{{ m.enseignant }}</h2>
          <p>{{ m.type === 'INDISPONIBILITE' ? 'Indisponible le ' + dateFr(m.dateConcernee) : 'Message' }} · envoyé le {{ dateFr(m.dateEnvoi) }}</p></div>
          <span class="puce" [class.vert]="m.statut === 'ACCEPTEE'" [class.rouge]="m.statut === 'REFUSEE'">{{ m.statut.replace('_', ' ').toLowerCase() }}</span></div>
        <p>{{ m.message }}</p>
        @if (m.statut === 'EN_ATTENTE') {
          <label class="champ">Réponse (facultative)<input #r></label>
          <div class="barre"><button class="btn petit danger" (click)="repondre(m.id, 'REFUSEE', r.value)">Refuser</button>
            <button class="btn petit succes" (click)="repondre(m.id, 'ACCEPTEE', r.value)">Accepter</button></div>
        } @else if (m.reponse) { <p class="aide">Réponse : {{ m.reponse }}</p> }
      </article>
    } @empty { <p class="vide carte">Aucun message.</p> }`
})
export class Messages implements OnInit {
  private http = inject(HttpClient);
  messages = signal<any[]>([]);
  dateFr = dateFr;
  ngOnInit(): void { this.charger(); }
  charger(): void { this.http.get<any[]>(`${API}/demandes-enseignants`).subscribe(m => this.messages.set(m)); }
  repondre(id: number, statut: string, reponse: string): void {
    this.http.put(`${API}/demandes-enseignants/${id}`, { statut, reponse }).subscribe({
      next: () => this.charger(), error: e => alert(messageErreur(e))
    });
  }
}
