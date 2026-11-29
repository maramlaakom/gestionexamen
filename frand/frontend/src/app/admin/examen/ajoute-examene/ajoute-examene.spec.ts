import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AjouteExamene } from './ajoute-examene';

describe('AjouteExamene', () => {
  let component: AjouteExamene;
  let fixture: ComponentFixture<AjouteExamene>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AjouteExamene]
    })
    .compileComponents();

    fixture = TestBed.createComponent(AjouteExamene);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
