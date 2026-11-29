import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AjouterMatiere } from './ajouter-matiere';

describe('AjouterMatiere', () => {
  let component: AjouterMatiere;
  let fixture: ComponentFixture<AjouterMatiere>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AjouterMatiere]
    })
    .compileComponents();

    fixture = TestBed.createComponent(AjouterMatiere);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
