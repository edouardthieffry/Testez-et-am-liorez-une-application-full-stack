import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, Router } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { expect, jest } from '@jest/globals';
import { of } from 'rxjs';
import { Session } from '../../../../core/models/session.interface';
import { Teacher } from '../../../../core/models/teacher.interface';
import { SessionApiService } from '../../../../core/service/session-api.service';
import { SessionService } from '../../../../core/service/session.service';
import { TeacherService } from '../../../../core/service/teacher.service';
import { DetailComponent } from './detail.component';

describe('DetailComponent', () => {
  // Les espions isolent le composant des API, de la session réelle et de la navigation.
  const sessionService: {
    sessionInformation: { admin: boolean; id: number } | undefined;
  } = { sessionInformation: { admin: true, id: 7 } };
  const sessionApiService = {
    detail: jest.fn(),
    delete: jest.fn(),
    participate: jest.fn(),
    unParticipate: jest.fn(),
  };
  const teacherService = { detail: jest.fn() };
  const route = { snapshot: { paramMap: { get: jest.fn(() => '42') } } };
  const snackBar = { open: jest.fn() };
  const router = { navigate: jest.fn() };

  let component: DetailComponent;

  const session: Session = {
    id: 42,
    name: 'Morning yoga',
    description: 'A gentle class',
    date: new Date('2026-01-15'),
    teacher_id: 3,
    users: [7],
  };

  const teacher: Teacher = {
    id: 3,
    firstName: 'Alex',
    lastName: 'Martin',
    createdAt: new Date('2025-01-01'),
    updatedAt: new Date('2025-01-02'),
  };

  beforeEach(async () => {
    jest.clearAllMocks();
    sessionService.sessionInformation = { admin: true, id: 7 };
    sessionApiService.detail.mockReturnValue(of(session));
    sessionApiService.delete.mockReturnValue(of(void 0));
    sessionApiService.participate.mockReturnValue(of(void 0));
    sessionApiService.unParticipate.mockReturnValue(of(void 0));
    teacherService.detail.mockReturnValue(of(teacher));

    await TestBed.configureTestingModule({
      imports: [DetailComponent],
      providers: [
        { provide: ActivatedRoute, useValue: route },
        { provide: SessionService, useValue: sessionService },
        { provide: SessionApiService, useValue: sessionApiService },
        { provide: TeacherService, useValue: teacherService },
        { provide: MatSnackBar, useValue: snackBar },
        { provide: Router, useValue: router },
      ],
    })
      // Les tests unitaires ciblent les méthodes et l'état du composant, pas son rendu.
      .overrideComponent(DetailComponent, {
        set: {
          template: '',
          providers: [{ provide: MatSnackBar, useValue: snackBar }],
        },
      })
      .compileComponents();

    component = TestBed.createComponent(DetailComponent).componentInstance;
  });

  it('initializes the session id and current user role from route and session', () => {
    expect(route.snapshot.paramMap.get).toHaveBeenCalledWith('id');
    expect(component.sessionId).toBe('42');
    expect(component.userId).toBe('7');
    expect(component.isAdmin).toBe(true);
  });

  it('redirects to login and does not load session data when no user is connected', () => {
    // Simule une session expirée ou un accès direct sans utilisateur connecté.
    sessionService.sessionInformation = undefined;
    component = TestBed.createComponent(DetailComponent).componentInstance;

    component.ngOnInit();

    // Le composant redirige et ne demande aucune donnée protégée à l'API.
    expect(router.navigate).toHaveBeenCalledWith(['login']);
    expect(sessionApiService.detail).not.toHaveBeenCalled();
  });

  it('loads the session and its teacher on initialization', () => {
    component.ngOnInit();

    expect(sessionApiService.detail).toHaveBeenCalledWith('42');
    expect(component.session).toEqual(session);
    expect(teacherService.detail).toHaveBeenCalledWith('3');
    expect(component.teacher).toEqual(teacher);
  });

  it('marks the current user as participating when their id is in the session', () => {
    component.ngOnInit();

    expect(component.isParticipate).toBe(true);
  });

  it('marks the current user as not participating when their id is absent', () => {
    sessionApiService.detail.mockReturnValue(of({ ...session, users: [] }));

    component.ngOnInit();

    expect(component.isParticipate).toBe(false);
  });

  it('deletes the session, shows a confirmation, and navigates to the session list', () => {
    component.delete();

    expect(sessionApiService.delete).toHaveBeenCalledWith('42');
    expect(snackBar.open).toHaveBeenCalledWith('Session deleted !', 'Close', {
      duration: 3000,
    });
    expect(router.navigate).toHaveBeenCalledWith(['sessions']);
  });

  it('registers participation and reloads the session', () => {
    component.participate();

    expect(sessionApiService.participate).toHaveBeenCalledWith('42', '7');
    expect(sessionApiService.detail).toHaveBeenCalledWith('42');
  });

  it('cancels participation and reloads the session', () => {
    component.unParticipate();

    expect(sessionApiService.unParticipate).toHaveBeenCalledWith('42', '7');
    expect(sessionApiService.detail).toHaveBeenCalledWith('42');
  });
});
