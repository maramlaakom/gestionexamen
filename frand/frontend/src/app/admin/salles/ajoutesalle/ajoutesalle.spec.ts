import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Ajoutesalle } from './ajoutesalle';

describe('Ajoutesalle', () => {
  let component: Ajoutesalle;
  let fixture: ComponentFixture<Ajoutesalle>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Ajoutesalle]
    })
    .compileComponents();

    fixture = TestBed.createComponent(Ajoutesalle);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
