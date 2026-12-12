import { TestBed } from '@angular/core/testing';
import { expect, jest } from '@jest/globals';
import { of } from 'rxjs';
import { Session } from '../../../../core/models/session.interface';
import { SessionInformation } from '../../../../core/models/sessionInformation.interface';
import { SessionApiService } from '../../../../core/service/session-api.service';
import { SessionService } from '../../../../core/service/session.service';
import { ListComponent } from './list.component';

describe('ListComponent', () => {
  // Les espions remplacent les services pour tester la logique du composant
  // sans faire d'appel HTTP ni dépendre d'une vraie session utilisateur.
  const sessionApiService = { all: jest.fn() };
  const sessionService: { sessionInformation: SessionInformation | undefined } = {
    sessionInformation: undefined,
  };

  let component: ListComponent;

  beforeEach(async () => {
    jest.clearAllMocks();
    sessionService.sessionInformation = undefined;

    await TestBed.configureTestingModule({
      imports: [ListComponent],
      providers: [
        { provide: SessionApiService, useValue: sessionApiService },
        { provide: SessionService, useValue: sessionService },
      ],
    })
      // Le template et ses boutons sont couverts par les tests fonctionnels.
      .overrideComponent(ListComponent, { set: { template: '' } })
      .compileComponents();
  });

  it('loads the sessions from the API service', () => {
    const sessions: Session[] = [
      {
        id: 1,
        name: 'Morning yoga',
        description: 'A gentle class',
        date: new Date('2026-01-15'),
        teacher_id: 2,
        users: [],
      },
    ];
    sessionApiService.all.mockReturnValue(of(sessions));

    component = TestBed.createComponent(ListComponent).componentInstance;

    let receivedSessions: Session[] | undefined;
    component.sessions$.subscribe(value => (receivedSessions = value));

    expect(sessionApiService.all).toHaveBeenCalledTimes(1);
    expect(receivedSessions).toEqual(sessions);
  });

  it('exposes the connected user information', () => {
    const user: SessionInformation = {
      token: 'test-token',
      type: 'Bearer',
      id: 7,
      username: 'admin@example.com',
      firstName: 'Alex',
      lastName: 'Martin',
      admin: true,
    };
    sessionService.sessionInformation = user;
    sessionApiService.all.mockReturnValue(of([]));

    component = TestBed.createComponent(ListComponent).componentInstance;

    expect(component.user).toEqual(user);
  });

  it('returns undefined when there is no connected user', () => {
    sessionApiService.all.mockReturnValue(of([]));

    component = TestBed.createComponent(ListComponent).componentInstance;

    expect(component.user).toBeUndefined();
  });
});
