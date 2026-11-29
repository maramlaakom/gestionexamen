import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Ajouterenseignant } from './ajouterenseignant';

describe('Ajouterenseignant', () => {
  let component: Ajouterenseignant;
  let fixture: ComponentFixture<Ajouterenseignant>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Ajouterenseignant]
    })
    .compileComponents();

    fixture = TestBed.createComponent(Ajouterenseignant);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
