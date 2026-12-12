import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { expect, jest } from '@jest/globals';
import { Observable, of } from 'rxjs';
import { AuthService } from './core/service/auth.service';
import { SessionService } from './core/service/session.service';
import { AppComponent } from './app.component';

describe('AppComponent logout', () => {
  // Ces espions évitent de dépendre d'une vraie session et d'effectuer une navigation réelle.
  const sessionService = {
    $isLogged: jest.fn<() => Observable<boolean>>(),
    logOut: jest.fn(),
  };
  const router = { navigate: jest.fn() };

  let component: AppComponent;

  beforeEach(async () => {
    // Réinitialise les espions pour que les appels restent propres à chaque test.
    jest.clearAllMocks();

    await TestBed.configureTestingModule({
      imports: [AppComponent],
      providers: [
        // AppComponent injecte AuthService même si ses méthodes ne sont pas utilisées ici.
        { provide: AuthService, useValue: {} },
        { provide: SessionService, useValue: sessionService },
        { provide: Router, useValue: router },
      ],
    })
      // Cette suite teste la logique TypeScript, pas le rendu du template.
      .overrideComponent(AppComponent, { set: { template: '' } })
      .compileComponents();

    component = TestBed.createComponent(AppComponent).componentInstance;
  });

  it('exposes the connected state from SessionService', () => {
    // Simule une session active et vérifie que l'observable transmet true.
    sessionService.$isLogged.mockReturnValue(of(true));
    let loggedIn: boolean | undefined;

    component.$isLogged().subscribe(value => (loggedIn = value));

    expect(sessionService.$isLogged).toHaveBeenCalledTimes(1);
    expect(loggedIn).toBe(true);
  });

  it('exposes the disconnected state from SessionService', () => {
    // Simule l'absence de session et vérifie que l'observable transmet false.
    sessionService.$isLogged.mockReturnValue(of(false));
    let loggedIn: boolean | undefined;

    component.$isLogged().subscribe(value => (loggedIn = value));

    expect(loggedIn).toBe(false);
  });

  it('clears the current session when logout is called', () => {
    // Le composant délègue l'effacement de la session au SessionService.
    component.logout();

    expect(sessionService.logOut).toHaveBeenCalledTimes(1);
  });

  it('navigates to the home route after logout', () => {
    // Après la déconnexion, le composant demande au routeur d'afficher l'accueil.
    component.logout();

    expect(router.navigate).toHaveBeenCalledWith(['']);
  });
});
