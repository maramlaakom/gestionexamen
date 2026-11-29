import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DemandeCompte } from './demande-compte';

describe('DemandeCompte', () => {
  let component: DemandeCompte;
  let fixture: ComponentFixture<DemandeCompte>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DemandeCompte]
    })
    .compileComponents();

    fixture = TestBed.createComponent(DemandeCompte);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
