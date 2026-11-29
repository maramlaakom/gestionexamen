import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Gestionsalles } from './gestionsalles';

describe('Gestionsalles', () => {
  let component: Gestionsalles;
  let fixture: ComponentFixture<Gestionsalles>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Gestionsalles]
    })
    .compileComponents();

    fixture = TestBed.createComponent(Gestionsalles);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
