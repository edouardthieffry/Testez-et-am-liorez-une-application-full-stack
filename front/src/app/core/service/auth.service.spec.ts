import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { expect } from '@jest/globals';
import { LoginRequest } from '../models/loginRequest.interface';
import { RegisterRequest } from '../models/registerRequest.interface';
import { SessionInformation } from '../models/sessionInformation.interface';
import { AuthService } from './auth.service';

describe('AuthService', () => {
  let service: AuthService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(AuthService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('sends registration data to the register endpoint', () => {
    // Vérifie l'URL, la méthode HTTP et les données envoyées pour l'inscription.
    const requestBody: RegisterRequest = {
      email: 'user@example.com',
      firstName: 'Alex',
      lastName: 'Martin',
      password: 'secure-password',
    };

    service.register(requestBody).subscribe();

    const request = http.expectOne('/api/auth/register');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(requestBody);
    request.flush(null);
  });

  it('sends login credentials and returns the session information', () => {
    // Vérifie la requête de connexion et les informations de session reçues.
    const requestBody: LoginRequest = {
      email: 'user@example.com',
      password: 'secure-password',
    };
    const responseBody: SessionInformation = {
      token: 'test-token',
      type: 'Bearer',
      id: 5,
      username: 'user@example.com',
      firstName: 'Alex',
      lastName: 'Martin',
      admin: false,
    };
    let response: SessionInformation | undefined;

    service.login(requestBody).subscribe(session => (response = session));

    const request = http.expectOne('/api/auth/login');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(requestBody);
    request.flush(responseBody);

    expect(response).toEqual(responseBody);
  });
});
