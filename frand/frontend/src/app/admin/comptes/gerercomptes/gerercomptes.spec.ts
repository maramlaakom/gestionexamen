import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Gerercomptes } from './gerercomptes';

describe('Gerercomptes', () => {
  let component: Gerercomptes;
  let fixture: ComponentFixture<Gerercomptes>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Gerercomptes]
    })
    .compileComponents();

    fixture = TestBed.createComponent(Gerercomptes);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
