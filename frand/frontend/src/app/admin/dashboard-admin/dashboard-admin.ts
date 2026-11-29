
import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-dashboard-admin',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './dashboard-admin.html',
  styleUrl: './dashboard-admin.css'
})
export class DashboardAdmin {

  nomAdmin = 'Admin';
  prenomAdmin = 'Principal';


  totalEtudiants = 0;
  totalEnseignants = 0;
  totalExamens = 0;
  totalClasses = 0;
  demandesAttente = 0;

  dateActuelle = new Date();

  actions = [
    {
      titre: 'Gestion des classes',
      description: 'Consulter et gérer les classes',
      lien: '/admin/classes',
     
    },
    {
      titre: 'Gestion des examens',
      description: 'Consulter et gérer les examens',
      lien: '/admin/examens',
    
    },
    {
      titre: 'Gestion des matières',
      description: 'Consulter et gérer les matières',
      lien: '/admin/matieres',
     
    }
  ];

}
