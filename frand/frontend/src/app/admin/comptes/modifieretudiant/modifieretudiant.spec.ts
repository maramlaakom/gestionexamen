import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Modifieretudiant } from './modifieretudiant';

describe('Modifieretudiant', () => {
  let component: Modifieretudiant;
  let fixture: ComponentFixture<Modifieretudiant>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Modifieretudiant]
    })
    .compileComponents();

    fixture = TestBed.createComponent(Modifieretudiant);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
