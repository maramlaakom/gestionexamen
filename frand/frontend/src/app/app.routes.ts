import { Routes } from '@angular/router';

import { exigerRole } from './core/auth';
import { Home } from './home/home';
import { AdminLogin } from './admin/admin-login/admin-login';
import { AdminLayout } from './admin/admin-layout/admin-layout';
import { DashboardAdmin } from './admin/dashboard-admin/dashboard-admin';
import { GestionClasses } from './admin/classes/gestion-classes/gestion-classes';
import { AjouterClasses } from './admin/classes/ajouter-classes/ajouter-classes';
import { GestionExamenes } from './admin/examen/gestion-examenes/gestion-examenes';
import { AjouterExamen } from './admin/examen/ajoute-examene/ajoute-examene';
import { GestionMatieres } from './admin/matieres/gestion-matieres/gestion-matieres';
import { ModifierMatiere } from './admin/matieres/modifier-matiere/modifier-matiere';
import { Gerercomptes } from './admin/comptes/gerercomptes/gerercomptes';
import { Modifierenseignant } from './admin/comptes/modifierenseignant/modifierenseignant';
import { Gereretudiants } from './admin/comptes/gereretudiant/gereretudiant';
import { DemandeCompte } from './admin/comptes/demande-compte/demande-compte';
import { Ajouteretudiant } from './admin/comptes/ajouteretudiant/ajouteretudiant';
import { Modifieretudiant } from './admin/comptes/modifieretudiant/modifieretudiant';
import { GestionSalles } from './admin/salles/gestionsalles/gestionsalles';
import { Codes } from './admin/codes/codes';
import { Devoirs } from './admin/devoirs/devoirs';
import { Messages } from './admin/messages/messages';
import { LoginEtudiant } from './etudiant/login-etudiant/login-etudiant';
import { InscriptionEtudiant } from './etudiant/inscription-etudiant/inscription-etudiant';
import { EspaceEtudiant } from './etudiant/espace-etudiant/espace-etudiant';
import { LoginEnseignant } from './enseignant/login-enseignant/login-enseignant';
import { InscriptionEnseignant } from './enseignant/inscription-enseignant/inscription-enseignant';
import { EspaceEnseignant } from './enseignant/espace-enseignant/espace-enseignant';
import { MotDePasseOublie } from './auth/mot-de-passe-oublie/mot-de-passe-oublie';
import { ReinitialiserMotDePasse } from './auth/reinitialiser-mot-de-passe/reinitialiser-mot-de-passe';

export const routes: Routes = [
  { path: '', component: Home },
  { path: 'admin-login', component: AdminLogin },
  { path: 'etudiant-login', component: LoginEtudiant },
  { path: 'etudiant-inscription', component: InscriptionEtudiant },
  { path: 'etudiant/espace', component: EspaceEtudiant, canActivate: [exigerRole('ETUDIANT', '/etudiant-login')] },
  { path: 'enseignant-login', component: LoginEnseignant },
  { path: 'enseignant-inscription', component: InscriptionEnseignant },
  { path: 'enseignant/espace', component: EspaceEnseignant, canActivate: [exigerRole('ENSEIGNANT', '/enseignant-login')] },
  { path: 'mot-de-passe-oublie', component: MotDePasseOublie },
  { path: 'reinitialiser-mot-de-passe', component: ReinitialiserMotDePasse },
  {
    path: 'admin', component: AdminLayout, canActivate: [exigerRole('ADMIN', '/admin-login')], children: [
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
      { path: 'dashboard', component: DashboardAdmin },
      { path: 'comptes', component: Gerercomptes },
      { path: 'ajouterenseignant', component: Modifierenseignant },
      { path: 'modifierenseignant/:id', component: Modifierenseignant },
      { path: 'demandes', component: DemandeCompte },
      { path: 'etudiants', component: Gereretudiants },
      { path: 'ajouteretudiant', component: Ajouteretudiant },
      { path: 'modifieretudiant/:id', component: Modifieretudiant },
      { path: 'codes', component: Codes },
      { path: 'classes', component: GestionClasses },
      { path: 'classes/ajouter', component: AjouterClasses },
      { path: 'matieres', component: GestionMatieres },
      { path: 'matieres/ajouter', component: ModifierMatiere },
      { path: 'matieres/modifier/:id', component: ModifierMatiere },
      { path: 'salles', component: GestionSalles },
      { path: 'examens', component: GestionExamenes },
      { path: 'examens/ajouter', component: AjouterExamen },
      { path: 'examens/modifier/:id', component: AjouterExamen },
      { path: 'devoirs', component: Devoirs },
      { path: 'messages', component: Messages }
    ]
  },
  { path: '**', redirectTo: '' }
];
