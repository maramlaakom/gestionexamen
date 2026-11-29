import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

/** Fonctionnalités, étapes et choix de l'espace (page d'accueil). */
@Component({
  selector: 'app-home-sections',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './home-sections.html',
  styleUrl: './home-sections.css'
})
export class HomeSections {
}
