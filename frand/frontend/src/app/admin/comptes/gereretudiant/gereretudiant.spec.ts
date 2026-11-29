import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Gereretudiant } from './gereretudiant';

describe('Gereretudiant', () => {
  let component: Gereretudiant;
  let fixture: ComponentFixture<Gereretudiant>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Gereretudiant]
    })
    .compileComponents();

    fixture = TestBed.createComponent(Gereretudiant);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
