
import { Routes } from '@angular/router';

import { AdminLogin } from './admin/admin-login/admin-login';
import { Home } from './home/home';
import { GestionClasses } from './admin/classes/gestion-classes/gestion-classes';
import { AjouterClasses } from './admin/classes/ajouter-classes/ajouter-classes';
import {ModifierClasses  } from './admin/classes/modifier-classes/modifier-classes';
import { GestionExamenes } from './admin/examen/gestion-examenes/gestion-examenes';
import { AjouterExamen } from './admin/examen/ajoute-examene/ajoute-examene';
import { ModifierExamen } from './admin/examen/modifier-examenes/modifier-examenes';
import { GestionMatieres } from './admin/matieres/gestion-matieres/gestion-matieres';
import { AjouterMatiere } from './admin/matieres/ajouter-matiere/ajouter-matiere';
import { ModifierMatiere } from './admin/matieres/modifier-matiere/modifier-matiere';
import { DashboardAdmin } from './admin/dashboard-admin/dashboard-admin';
import { AdminLayout } from './admin/admin-layout/admin-layout';
import { Gerercomptes } from './admin/comptes/gerercomptes/gerercomptes';
import { Ajouterenseignant } from './admin/comptes/ajouterenseignant/ajouterenseignant';
import { Modifierenseignant } from './admin/comptes/modifierenseignant/modifierenseignant';
import { Gereretudiants } from './admin/comptes/gereretudiant/gereretudiant';
import { DemandeCompte } from './admin/comptes/demande-compte/demande-compte';
import { Ajouteretudiant } from './admin/comptes/ajouteretudiant/ajouteretudiant';
import { Modifieretudiant } from './admin/comptes/modifieretudiant/modifieretudiant';
import { GestionSalles } from './admin/salles/gestionsalles/gestionsalles';
import { AjouterSalle } from './admin/salles/ajoutesalle/ajoutesalle';
import { ModifierSalle } from './admin/salles/modifiersalle/modifiersalle';
import { LoginEtudiant } from './etudiant/login-etudiant/login-etudiant';
import { InscriptionEtudiant } from './etudiant/inscription-etudiant/inscription-etudiant';
import { EspaceEtudiant } from './etudiant/espace-etudiant/espace-etudiant';
import { LoginEnseignant } from './enseignant/login-enseignant/login-enseignant';
import { EspaceEnseignant } from './enseignant/espace-enseignant/espace-enseignant';
import { MotDePasseOublie } from './auth/mot-de-passe-oublie/mot-de-passe-oublie';
import { ReinitialiserMotDePasse } from './auth/reinitialiser-mot-de-passe/reinitialiser-mot-de-passe';

export const routes: Routes = [
  { path: '', component: Home },
  { path: 'admin-login', component: AdminLogin },
    { path: 'etudiant-login', component: LoginEtudiant },
  { path: 'etudiant-inscription', component: InscriptionEtudiant },
  { path: 'etudiant/espace', component: EspaceEtudiant },
  { path: 'enseignant-login', component: LoginEnseignant },
  { path: 'enseignant/espace', component: EspaceEnseignant },
  { path: 'mot-de-passe-oublie', component: MotDePasseOublie },
  { path: 'reinitialiser-mot-de-passe', component: ReinitialiserMotDePasse },
  {path: 'admin',
    component: AdminLayout, children: [

      { path: 'dashboard', component: DashboardAdmin },
      { path: 'admin-login', component: AdminLogin },
      { path: 'classes', component: GestionClasses },
      { path: 'classes/ajouter', component: AjouterClasses },
      { path: 'classes/modifier/:id', component: ModifierClasses },

     {
  path: 'examens',
  component: GestionExamenes
},
      { path: 'examens/ajouter', component: AjouterExamen },
      { path: 'examens/modifier/:id', component: ModifierExamen },

      { path: 'matieres', component: GestionMatieres },
      { path: 'matieres/ajouter', component: AjouterMatiere },
      { path: 'matieres/modifier/:id', component: ModifierMatiere },
        { path: 'comptes', component: Gerercomptes  },
        { path: 'ajouterenseignant', component: Ajouterenseignant },
{ path: 'modifierenseignant/:id', component: Modifierenseignant },
      { path: 'comptes', component: Gerercomptes },
      { path: 'ajouterenseignant', component: Ajouterenseignant },
      { path: 'modifierenseignant/:id', component: Modifierenseignant },

      { path: 'demandes', component: DemandeCompte },
      { path: 'etudiants', component: Gereretudiants },
      { path: 'ajouteretudiant', component: Ajouteretudiant },
      { path: 'modifieretudiant/:id', component: Modifieretudiant },
            { path: 'salles', component: GestionSalles },
      { path: 'salles/ajouter', component: AjouterSalle },
      { path: 'salles/modifier/:id', component: ModifierSalle }
    ]}

 
];
