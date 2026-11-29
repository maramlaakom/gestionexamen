import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EspaceEnseignant } from './espace-enseignant';

describe('EspaceEnseignant', () => {
  let component: EspaceEnseignant;
  let fixture: ComponentFixture<EspaceEnseignant>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EspaceEnseignant]
    })
    .compileComponents();

    fixture = TestBed.createComponent(EspaceEnseignant);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
