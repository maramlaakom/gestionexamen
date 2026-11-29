import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Ajouteretudiant } from './ajouteretudiant';

describe('Ajouteretudiant', () => {
  let component: Ajouteretudiant;
  let fixture: ComponentFixture<Ajouteretudiant>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Ajouteretudiant]
    })
    .compileComponents();

    fixture = TestBed.createComponent(Ajouteretudiant);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
