import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { expect, jest } from '@jest/globals';
import { AuthService } from '../../core/service/auth.service';
import { RegisterComponent } from './register.component';

describe('RegisterComponent', () => {
  // Ces espions remplacent le service HTTP réel et le routeur pour isoler la logique d'inscription du composant.
  const authService = { register: jest.fn() };
  const router = { navigate: jest.fn() };

  let component: RegisterComponent;

  beforeEach(async () => {
    // Chaque test repart sans historique d'appels des tests précédents.
    jest.clearAllMocks();

    await TestBed.configureTestingModule({
      imports: [RegisterComponent],
      providers: [
        { provide: AuthService, useValue: authService },
        { provide: Router, useValue: router },
      ],
    })
      // Cette suite vérifie la logique du composant ; le rendu est testé séparément.
      .overrideComponent(RegisterComponent, { set: { template: '' } })
      .compileComponents();

    component = TestBed.createComponent(RegisterComponent).componentInstance;
  });

  it('starts with an empty and invalid form', () => {
    expect(component.form.invalid).toBe(true);
  });
});
