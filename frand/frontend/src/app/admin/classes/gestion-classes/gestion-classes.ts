import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ClasseService, ClasseEffectifDTO } from '../../services/classe.service';

@Component({
  selector: 'app-gestion-classes',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './gestion-classes.html'
})
export class GestionClasses implements OnInit {
  private service = inject(ClasseService);
  classes = signal<ClasseEffectifDTO[]>([]);
  recherche = signal('');
  filtrees = computed(() => {
    const r = this.recherche().toLowerCase();
    return this.classes().filter(x => x.nombreEtudiants > 0).filter(x => [x.classe.nom, x.classe.departement, x.classe.niveau, x.classe.section]
      .join(' ').toLowerCase().includes(r));
  });
  ngOnInit(): void { this.service.afficherClassesAvecEffectif().subscribe(c => this.classes.set(c)); }
}