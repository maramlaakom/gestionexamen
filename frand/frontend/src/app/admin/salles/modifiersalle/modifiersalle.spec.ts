import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Modifiersalle } from './modifiersalle';

describe('Modifiersalle', () => {
  let component: Modifiersalle;
  let fixture: ComponentFixture<Modifiersalle>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Modifiersalle]
    })
    .compileComponents();

    fixture = TestBed.createComponent(Modifiersalle);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
