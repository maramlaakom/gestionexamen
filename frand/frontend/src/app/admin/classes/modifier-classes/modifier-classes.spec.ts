import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ModifierClasses } from './modifier-classes';

describe('ModifierClasses', () => {
  let component: ModifierClasses;
  let fixture: ComponentFixture<ModifierClasses>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ModifierClasses]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ModifierClasses);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
