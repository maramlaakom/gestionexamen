import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Modifierenseignant } from './modifierenseignant';

describe('Modifierenseignant', () => {
  let component: Modifierenseignant;
  let fixture: ComponentFixture<Modifierenseignant>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Modifierenseignant]
    })
    .compileComponents();

    fixture = TestBed.createComponent(Modifierenseignant);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
