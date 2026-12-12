import { TestBed } from '@angular/core/testing';
import { expect } from '@jest/globals';
import { SessionInformation } from '../models/sessionInformation.interface';
import { SessionService } from './session.service';

describe('SessionService', () => {
  let service: SessionService;

  const user: SessionInformation = {
    token: 'test-token',
    type: 'Bearer',
    id: 5,
    username: 'user@example.com',
    firstName: 'Alex',
    lastName: 'Martin',
    admin: false,
  };

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(SessionService);
  });

  it('starts with no connected user and emits false', () => {
    // L'état initial du service doit correspondre à un utilisateur déconnecté.
    const states: boolean[] = [];
    service.$isLogged().subscribe(isLogged => states.push(isLogged));

    expect(service.isLogged).toBe(false);
    expect(service.sessionInformation).toBeUndefined();
    expect(states).toEqual([false]);
  });

  it('stores the user and emits true when logging in', () => {
    // logIn() conserve l'utilisateur puis notifie les abonnés de la connexion.
    const states: boolean[] = [];
    service.$isLogged().subscribe(isLogged => states.push(isLogged));

    service.logIn(user);

    expect(service.sessionInformation).toEqual(user);
    expect(service.isLogged).toBe(true);
    expect(states).toEqual([false, true]);
  });

  it('clears the user and emits false when logging out', () => {
    // Après une connexion, logOut() efface l'utilisateur et publie l'état déconnecté.
    service.logIn(user);
    const states: boolean[] = [];
    service.$isLogged().subscribe(isLogged => states.push(isLogged));

    service.logOut();

    expect(service.sessionInformation).toBeUndefined();
    expect(service.isLogged).toBe(false);
    expect(states).toEqual([true, false]);
  });
});
