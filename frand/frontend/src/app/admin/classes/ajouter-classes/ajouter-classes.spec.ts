import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AjouterClasses } from './ajouter-classes';

describe('AjouterClasses', () => {
  let component: AjouterClasses;
  let fixture: ComponentFixture<AjouterClasses>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AjouterClasses]
    })
    .compileComponents();

    fixture = TestBed.createComponent(AjouterClasses);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
