import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { expect, jest } from '@jest/globals';
import { of } from 'rxjs';
import { User } from '../../core/models/user.interface';
import { SessionService } from '../../core/service/session.service';
import { UserService } from '../../core/service/user.service';
import { MeComponent } from './me.component';

describe('MeComponent', () => {
  // Les espions isolent le composant des API, de la session et de la navigation réelles.
  const sessionService = {
    sessionInformation: { id: 5 },
    logOut: jest.fn(),
  };
  const userService = {
    getById: jest.fn(),
    delete: jest.fn(),
  };
  const router = { navigate: jest.fn() };
  const snackBar = { open: jest.fn() };

  let component: MeComponent;

  const user: User = {
    id: 5,
    email: 'user@example.com',
    firstName: 'Alex',
    lastName: 'Martin',
    admin: false,
    password: 'hashed-password',
    createdAt: new Date('2025-01-01'),
  };

  beforeEach(async () => {
    jest.clearAllMocks();
    userService.getById.mockReturnValue(of(user));
    userService.delete.mockReturnValue(of(void 0));

    await TestBed.configureTestingModule({
      imports: [MeComponent],
      providers: [
        { provide: SessionService, useValue: sessionService },
        { provide: UserService, useValue: userService },
        { provide: Router, useValue: router },
        { provide: MatSnackBar, useValue: snackBar },
      ],
    })
      // Cette suite vérifie la logique du composant ; son rendu est testé séparément.
      .overrideComponent(MeComponent, {
        set: {
          template: '',
          providers: [{ provide: MatSnackBar, useValue: snackBar }],
        },
      })
      .compileComponents();

    const fixture = TestBed.createComponent(MeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('loads the account for the connected user', () => {
    // L'identifiant de la session sert à demander le compte à UserService.
    expect(userService.getById).toHaveBeenCalledWith('5');
    expect(component.user).toEqual(user);
  });

  it('returns to the previous page', () => {
    const back = jest.spyOn(window.history, 'back').mockImplementation(() => {});

    component.back();

    expect(back).toHaveBeenCalledTimes(1);
  });

  it('requests deletion of the connected user account', () => {
    // La suppression doit cibler l'utilisateur actuellement connecté.
    component.delete();

    expect(userService.delete).toHaveBeenCalledWith('5');
  });

  it('shows a confirmation after the account is deleted', () => {
    // La confirmation n'est affichée qu'après la réponse réussie du service.
    component.delete();

    expect(snackBar.open).toHaveBeenCalledWith(
      'Your account has been deleted !',
      'Close',
      { duration: 3000 },
    );
  });

  it('logs out after the account is deleted', () => {
    // La suppression du compte doit aussi vider la session locale.
    component.delete();

    expect(sessionService.logOut).toHaveBeenCalledTimes(1);
  });

  it('navigates to the home page after account deletion', () => {
    // Une fois déconnecté, l'utilisateur est renvoyé à la page d'accueil.
    component.delete();

    expect(router.navigate).toHaveBeenCalledWith(['/']);
  });
});
