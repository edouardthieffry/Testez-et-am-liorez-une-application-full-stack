import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { expect } from '@jest/globals';
import { User } from '../models/user.interface';
import { UserService } from './user.service';

describe('UserService', () => {
  let service: UserService;
  let http: HttpTestingController;

  const user: User = {
    id: 5,
    email: 'user@example.com',
    firstName: 'Alex',
    lastName: 'Martin',
    admin: false,
    password: 'hashed-password',
    createdAt: new Date('2025-01-01'),
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(UserService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('requests a user by id and returns the user data', () => {
    // getById() doit faire un GET sur le compte correspondant à l'identifiant fourni.
    let response: User | undefined;
    service.getById('5').subscribe(userResponse => (response = userResponse));

    const request = http.expectOne('api/user/5');
    expect(request.request.method).toBe('GET');
    request.flush(user);

    expect(response).toEqual(user);
  });

  it('deletes a user by id', () => {
    // delete() doit envoyer DELETE sur le compte de l'utilisateur demandé.
    service.delete('5').subscribe();

    const request = http.expectOne('api/user/5');
    expect(request.request.method).toBe('DELETE');
    request.flush(null);
  });
});
