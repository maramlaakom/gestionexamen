import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GestionMatieres } from './gestion-matieres';

describe('GestionMatieres', () => {
  let component: GestionMatieres;
  let fixture: ComponentFixture<GestionMatieres>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [GestionMatieres]
    })
    .compileComponents();

    fixture = TestBed.createComponent(GestionMatieres);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
