import { ComponentFixture, TestBed } from '@angular/core/testing';

import { LoginEtudiant } from './login-etudiant';

describe('LoginEtudiant', () => {
  let component: LoginEtudiant;
  let fixture: ComponentFixture<LoginEtudiant>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LoginEtudiant]
    })
    .compileComponents();

    fixture = TestBed.createComponent(LoginEtudiant);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
