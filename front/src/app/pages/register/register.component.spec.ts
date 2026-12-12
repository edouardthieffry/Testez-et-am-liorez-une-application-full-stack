import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { expect, jest } from '@jest/globals';
import { AuthService } from '../../core/service/auth.service';
import { RegisterComponent } from './register.component';
import {of, throwError} from "rxjs";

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
  it('requires an email', () => {
    component.form.controls.email.setValue('');
    expect(component.form.controls.email.hasError('required')).toBe(true);
  });

  it('rejects an email with an invalid format', () => {
    component.form.controls.email.setValue('not-an-email');
    expect(component.form.controls.email.hasError('email')).toBe(true);
  });

  it('requires a first name', () => {
    component.form.controls.firstName.setValue('');
    expect(component.form.controls.firstName.hasError('required')).toBe(true);
  });

  it('requires a last name', () => {
    component.form.controls.lastName.setValue('');
    expect(component.form.controls.lastName.hasError('required')).toBe(true);
  });

  it('requires a password', () => {
    component.form.controls.password.setValue('');
    expect(component.form.controls.password.hasError('required')).toBe(true);
  });

  it('accepts a complete profile with a valid email', () => {
    component.form.setValue({
      email: 'user@example.com',
      firstName: 'Alexandre',
      lastName: 'Martin',
      password: 'secure-password',
    });

    expect(component.form.valid).toBe(true);
  });
  it('sends the profile and navigates to login after successful registration', () => {
    authService.register.mockReturnValue(of(void 0));
    const request = {
      email: 'user@example.com',
      firstName: 'Alexandre',
      lastName: 'Martin',
      password: 'secure-password',
    };
    component.form.setValue(request);

    component.submit();

    expect(authService.register).toHaveBeenCalledWith(request);
    expect(router.navigate).toHaveBeenCalledWith(['/login']);
    expect(component.onError).toBe(false);
  });

  it('sets the error state when registration fails', () => {
    authService.register.mockReturnValue(throwError(() => new Error('Email already used')));
    component.form.setValue({
      email: 'user@example.com',
      firstName: 'Alexandre',
      lastName: 'Martin',
      password: 'secure-password',
    });

    component.submit();

    expect(authService.register).toHaveBeenCalled();
    expect(component.onError).toBe(true);
    expect(router.navigate).not.toHaveBeenCalled();
  });
});
