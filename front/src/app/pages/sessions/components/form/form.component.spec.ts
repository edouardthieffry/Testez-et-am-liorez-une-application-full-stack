import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, Router } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { expect, jest } from '@jest/globals';
import { of } from 'rxjs';
import { Session } from '../../../../core/models/session.interface';
import { SessionApiService } from '../../../../core/service/session-api.service';
import { SessionService } from '../../../../core/service/session.service';
import { TeacherService } from '../../../../core/service/teacher.service';
import { FormComponent } from './form.component';

describe('FormComponent', () => {
  // Les espions remplacent les API, les enseignants, la session et la navigation.
  const sessionService: { sessionInformation: { admin: boolean } } = {
    sessionInformation: { admin: true },
  };
  const sessionApiService = {
    detail: jest.fn(),
    create: jest.fn(),
    update: jest.fn(),
  };
  const teacherService = { all: jest.fn() };
  const route = { snapshot: { paramMap: { get: jest.fn(() => '42') } } };
  const router = { url: '/sessions/create', navigate: jest.fn() };
  const snackBar = { open: jest.fn() };

  let component: FormComponent;

  const existingSession: Session = {
    id: 42,
    name: 'Morning yoga',
    description: 'A gentle class',
    date: new Date('2026-01-15T00:00:00.000Z'),
    teacher_id: 3,
    users: [],
  };

  // Crée le composant après avoir configuré l'URL afin de tester les deux modes.
  function createComponent(url = '/sessions/create'): FormComponent {
    router.url = url;
    const fixture = TestBed.createComponent(FormComponent);
    fixture.detectChanges();
    return fixture.componentInstance;
  }

  beforeEach(async () => {
    jest.clearAllMocks();
    sessionService.sessionInformation = { admin: true };
    sessionApiService.detail.mockReturnValue(of(existingSession));
    sessionApiService.create.mockReturnValue(of(existingSession));
    sessionApiService.update.mockReturnValue(of(existingSession));
    teacherService.all.mockReturnValue(of([]));

    await TestBed.configureTestingModule({
      imports: [FormComponent],
      providers: [
        { provide: ActivatedRoute, useValue: route },
        { provide: SessionService, useValue: sessionService },
        { provide: SessionApiService, useValue: sessionApiService },
        { provide: TeacherService, useValue: teacherService },
        { provide: Router, useValue: router },
        { provide: MatSnackBar, useValue: snackBar },
      ],
    })
      // Cette suite cible la logique métier ; le rendu du formulaire est testé séparément.
      .overrideComponent(FormComponent, {
        set: {
          template: '',
          providers: [{ provide: MatSnackBar, useValue: snackBar }],
        },
      })
      .compileComponents();

    component = createComponent();
  });

  it('initializes an empty form in create mode', () => {
    // En mode création, le formulaire est vide et aucune session existante n'est chargée.
    expect(component.onUpdate).toBe(false);
    expect(component.sessionForm?.value).toEqual({
      name: '',
      date: '',
      teacher_id: '',
      description: '',
    });
    expect(sessionApiService.detail).not.toHaveBeenCalled();
  });

  it('requires a session name', () => {
    // Le nom doit être renseigné pour rendre le formulaire valide.
    expect(component.sessionForm?.controls['name'].hasError('required')).toBe(true);
  });

  it('requires a session date', () => {
    // La date est également un champ obligatoire.
    expect(component.sessionForm?.controls['date'].hasError('required')).toBe(true);
  });

  it('requires a teacher', () => {
    // Une session doit être associée à un professeur.
    expect(component.sessionForm?.controls['teacher_id'].hasError('required')).toBe(true);
  });

  it('requires a description', () => {
    // La description ne peut pas être laissée vide.
    expect(component.sessionForm?.controls['description'].hasError('required')).toBe(true);
  });

  it('accepts a complete session form', () => {
    // Avec tous les champs remplis, le formulaire doit être valide.
    component.sessionForm?.setValue({
      name: 'Morning yoga',
      date: '2026-01-15',
      teacher_id: 3,
      description: 'A gentle class',
    });

    expect(component.sessionForm?.valid).toBe(true);
  });

  it('creates a session and shows confirmation before navigating to the list', () => {
    // Vérifie l'envoi des valeurs du formulaire et les effets après la création.
    const sessionFormValue = {
      name: 'Morning yoga',
      date: '2026-01-15',
      teacher_id: 3,
      description: 'A gentle class',
    };
    component.sessionForm?.setValue(sessionFormValue);

    component.submit();

    expect(sessionApiService.create).toHaveBeenCalledWith(sessionFormValue);
    expect(snackBar.open).toHaveBeenCalledWith('Session created !', 'Close', {
      duration: 3000,
    });
    expect(router.navigate).toHaveBeenCalledWith(['sessions']);
    expect(sessionApiService.update).not.toHaveBeenCalled();
  });

  it('loads the existing session and initializes the form in update mode', () => {
    // L'URL de modification doit charger la session et préremplir ses champs.
    component = createComponent('/sessions/update/42');

    expect(component.onUpdate).toBe(true);
    expect(route.snapshot.paramMap.get).toHaveBeenCalledWith('id');
    expect(sessionApiService.detail).toHaveBeenCalledWith('42');
    expect(component.sessionForm?.value).toEqual({
      name: 'Morning yoga',
      date: '2026-01-15',
      teacher_id: 3,
      description: 'A gentle class',
    });
  });

  it('updates the session and shows confirmation before navigating to the list', () => {
    // Vérifie l'identifiant transmis au service et les effets après la mise à jour.
    component = createComponent('/sessions/update/42');
    const sessionFormValue = {
      name: 'Updated yoga',
      date: '2026-01-16',
      teacher_id: 3,
      description: 'An updated class',
    };
    component.sessionForm?.setValue(sessionFormValue);

    component.submit();

    expect(sessionApiService.update).toHaveBeenCalledWith('42', sessionFormValue);
    expect(snackBar.open).toHaveBeenCalledWith('Session updated !', 'Close', {
      duration: 3000,
    });
    expect(router.navigate).toHaveBeenCalledWith(['sessions']);
    expect(sessionApiService.create).not.toHaveBeenCalled();
  });

  it('redirects a non-admin user to the session list', () => {
    // Un utilisateur sans droits d'administration ne peut pas gérer les sessions.
    sessionService.sessionInformation = { admin: false };
    const fixture = TestBed.createComponent(FormComponent);
    fixture.detectChanges();

    expect(router.navigate).toHaveBeenCalledWith(['/sessions']);
  });
});
