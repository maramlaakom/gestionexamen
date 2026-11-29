import { ComponentFixture, TestBed } from '@angular/core/testing';

import { InscriptionEtudiant } from './inscription-etudiant';

describe('InscriptionEtudiant', () => {
  let component: InscriptionEtudiant;
  let fixture: ComponentFixture<InscriptionEtudiant>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [InscriptionEtudiant]
    })
    .compileComponents();

    fixture = TestBed.createComponent(InscriptionEtudiant);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
