import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { expect } from '@jest/globals';
import { Session } from '../models/session.interface';
import { SessionApiService } from './session-api.service';

describe('SessionApiService', () => {
  let service: SessionApiService;
  let http: HttpTestingController;

  const session: Session = {
    id: 42,
    name: 'Morning yoga',
    description: 'A gentle class',
    date: new Date('2026-01-15T00:00:00.000Z'),
    teacher_id: 3,
    users: [],
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(SessionApiService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('requests all sessions and returns the list', () => {
    // all() doit faire un GET sur la collection des sessions.
    let response: Session[] | undefined;
    service.all().subscribe(sessions => (response = sessions));

    const request = http.expectOne('api/session');
    expect(request.request.method).toBe('GET');
    request.flush([session]);

    expect(response).toEqual([session]);
  });

  it('requests a session by id and returns its data', () => {
    // detail() doit ajouter l'identifiant à l'URL et retourner la session reçue.
    let response: Session | undefined;
    service.detail('42').subscribe(sessionResponse => (response = sessionResponse));

    const request = http.expectOne('api/session/42');
    expect(request.request.method).toBe('GET');
    request.flush(session);

    expect(response).toEqual(session);
  });

  it('deletes a session by id', () => {
    // delete() doit envoyer DELETE sur la session demandée.
    service.delete('42').subscribe();

    const request = http.expectOne('api/session/42');
    expect(request.request.method).toBe('DELETE');
    request.flush(null);
  });

  it('creates a session with the supplied data', () => {
    // create() doit envoyer les informations de la nouvelle session avec POST.
    service.create(session).subscribe();

    const request = http.expectOne('api/session');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(session);
    request.flush(session);
  });

  it('updates a session by id with the supplied data', () => {
    // update() doit cibler la session et transmettre ses nouvelles informations.
    service.update('42', session).subscribe();

    const request = http.expectOne('api/session/42');
    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toEqual(session);
    request.flush(session);
  });

  it('adds a user to a session', () => {
    // participate() crée le lien entre la session et l'utilisateur avec POST.
    service.participate('42', '5').subscribe();

    const request = http.expectOne('api/session/42/participate/5');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toBeNull();
    request.flush(null);
  });

  it('removes a user from a session', () => {
    // unParticipate() supprime le lien entre la session et l'utilisateur.
    service.unParticipate('42', '5').subscribe();

    const request = http.expectOne('api/session/42/participate/5');
    expect(request.request.method).toBe('DELETE');
    request.flush(null);
  });
});
