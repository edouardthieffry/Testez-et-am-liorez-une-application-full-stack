import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { expect, jest } from '@jest/globals';
import { AuthService } from '../../core/service/auth.service';
import { SessionService } from '../../core/service/session.service';
import { LoginComponent } from './login.component';

describe('LoginComponent', () => {
  // Remplace les dépendances réelles par des fonctions espionnes : aucun appel
  // HTTP ni changement de page réel n'est effectué pendant ces tests unitaires.
  const authService = { login: jest.fn() };
  const sessionService = { logIn: jest.fn() };
  const router = { navigate: jest.fn() };

  let component: LoginComponent;

  beforeEach(async () => {
    // Efface l'historique des appels pour que chaque test soit indépendant.
    jest.clearAllMocks();

    await TestBed.configureTestingModule({
      imports: [LoginComponent],
      providers: [
        // useValue fournit les simulations à la place des services injectés par Angular.
        { provide: AuthService, useValue: authService },
        { provide: SessionService, useValue: sessionService },
        { provide: Router, useValue: router },
      ],
    })
      .overrideComponent(LoginComponent, { set: { template: '' } })
      .compileComponents();

    component = TestBed.createComponent(LoginComponent).componentInstance;
  });

  it('invalid form when empty', () => {
    expect(component.form.invalid).toBe(true);
  });
  it('requires an email', () => {
    component.form.controls.email.setValue('');
    component.form.controls.password.setValue('password');
    expect(component.form.controls.email.hasError('required')).toBe(true);
  });

  it('rejects an email with an invalid format', () => {
    component.form.controls.email.setValue('not-an-email');
    expect(component.form.controls.email.hasError('email')).toBe(true);
  });

  it('requires a password', () => {
    component.form.controls.email.setValue('user@example.com');
    component.form.controls.password.setValue('');
    expect(component.form.controls.password.hasError('required')).toBe(true);
  });

  it('accepts a valid email and password', () => {
    component.form.controls.email.setValue('user@example.com');
    component.form.controls.password.setValue('password');
    expect(component.form.valid).toBe(true);
  });
});
