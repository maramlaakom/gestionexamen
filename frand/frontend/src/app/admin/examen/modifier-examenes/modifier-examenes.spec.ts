import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ModifierExamenes } from './modifier-examenes';

describe('ModifierExamenes', () => {
  let component: ModifierExamenes;
  let fixture: ComponentFixture<ModifierExamenes>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ModifierExamenes]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ModifierExamenes);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
