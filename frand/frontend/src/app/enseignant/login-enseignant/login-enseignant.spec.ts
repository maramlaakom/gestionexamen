import { ComponentFixture, TestBed } from '@angular/core/testing';

import { LoginEnseignant } from './login-enseignant';

describe('LoginEnseignant', () => {
  let component: LoginEnseignant;
  let fixture: ComponentFixture<LoginEnseignant>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LoginEnseignant]
    })
    .compileComponents();

    fixture = TestBed.createComponent(LoginEnseignant);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
