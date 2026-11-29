
import { Component } from '@angular/core';
import { HomeSections } from './home-sections/home-sections';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [HomeSections],
  templateUrl: './home.html',
  styleUrl: './home.css'
})
export class Home {
}
