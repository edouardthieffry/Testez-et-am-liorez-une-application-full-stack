import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MatSnackBar } from '@angular/material/snack-bar';
import { expect, jest } from '@jest/globals';

import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { DebugElement } from '@angular/core';
import { By } from '@angular/platform-browser';
import { provideRouter, Router } from '@angular/router';
import { SessionInformation } from '../../core/models/sessionInformation.interface';
import { User } from '../../core/models/user.interface';
import { SessionService } from '../../core/service/session.service';
import { UserService } from '../../core/service/user.service';
import { MeComponent } from './me.component';

describe('MeComponent Integration tests', () => {
  let component: MeComponent;
  let fixture: ComponentFixture<MeComponent>;
  let debugElement: DebugElement;
  let httpTestingController: HttpTestingController;
  let sessionService: SessionService;
  let router: Router;

  const mockSessionInformation: SessionInformation = {
    token: 'fake-token',
    type: 'Bearer',
    id: 1,
    username: 'john.doe@test.com',
    firstName: 'John',
    lastName: 'Doe',
    admin: false,
  };

  const mockUser: User = {
    id: 1,
    email: 'john.doe@test.com',
    lastName: 'Doe',
    firstName: 'John',
    admin: false,
    password: 'azerty',
    createdAt: new Date(),
    updatedAt: new Date(),
  };

  const mockAdminUser: User = {
    ...mockUser,
    admin: true,
  };

  const userApiUrl = `api/user/${mockSessionInformation.id}`;

  const mockMatSnackBar: jest.Mocked<Pick<MatSnackBar, 'open'>> = {
    open: jest.fn(),
  };

  beforeEach(async () => {
    // Configurer le composant avec les vrais services et un client HTTP contrôlé par le test.
    await TestBed.configureTestingModule({
      imports: [MeComponent],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        SessionService,
        UserService,
      ],
    })
      .overrideProvider(MatSnackBar, { useValue: mockMatSnackBar })
      .compileComponents();

    httpTestingController = TestBed.inject(HttpTestingController);
    sessionService = TestBed.inject(SessionService);
    router = TestBed.inject(Router);

    // Simuler une session déjà ouverte pour accéder à la page du profil.
    sessionService.logIn(mockSessionInformation);
    // Espionner la navigation pour vérifier les redirections sans quitter le test.
    jest.spyOn(router, 'navigate').mockResolvedValue(true);

    // Créer le composant ; son initialisation sera déclenchée par detectChanges().
    fixture = TestBed.createComponent(MeComponent);
    component = fixture.componentInstance;
    debugElement = fixture.debugElement;
  });

  afterEach(() => {
    // S'assurer que toutes les requêtes HTTP du scénario ont reçu une réponse.
    httpTestingController.verify();
    // Réinitialiser les espions pour isoler les scénarios.
    jest.clearAllMocks();
  });

  it('should create and fetch the user via GET request on init', () => {
    // Initialiser le composant, ce qui déclenche le chargement du profil.
    fixture.detectChanges();
    // Vérifier la requête GET du profil et simuler le retour du serveur.
    const req = httpTestingController.expectOne(userApiUrl);
    expect(req.request.method).toBe('GET');
    req.flush(mockUser);

    // Confirmer que le composant a bien été créé après le chargement.
    expect(component).toBeTruthy();
  });

  describe('when the user is admin', () => {
    beforeEach(() => {
      // Charger le profil administrateur pour préparer les tests de ce cas.
      fixture.detectChanges();
      httpTestingController.expectOne(userApiUrl).flush(mockAdminUser);
      fixture.detectChanges();
    });

    it('should fetch the admin user', () => {
      // Vérifier que les données reçues sont conservées dans le composant.
      expect(component.user).toEqual(mockAdminUser);
    });

    it('should show the admin message', () => {
      // Rechercher dans le DOM le message affiché aux administrateurs.
      const adminMessage = debugElement.query(
        By.css('[data-testid="admin-message"]'),
      );
      expect(adminMessage).toBeTruthy();
      expect(adminMessage.nativeElement.textContent.trim()).toBe(
        'You are admin',
      );
    });
  });

  describe('when the user is not admin', () => {
    beforeEach(() => {
      // Charger le profil standard pour préparer les tests de cet utilisateur.
      fixture.detectChanges();
      httpTestingController.expectOne(userApiUrl).flush(mockUser);
      fixture.detectChanges();
    });

    it('should fetch the user', () => {
      // Vérifier que le profil reçu est associé au composant.
      expect(component.user).toEqual(mockUser);
    });

    it('should delete the account, notify, log out and redirect when clicking Delete', () => {
      // Cliquer sur le bouton de suppression du compte dans le DOM.
      const deleteButton = debugElement.query(
        By.css('[data-testid="delete-button"]'),
      );
      deleteButton.nativeElement.click();

      // Vérifier la requête DELETE envoyée puis simuler sa réussite.
      const deleteReq = httpTestingController.expectOne(userApiUrl);
      expect(deleteReq.request.method).toBe('DELETE');
      deleteReq.flush(null);

      // Confirmer la déconnexion, la notification affichée et le retour à l'accueil.
      expect(sessionService.isLogged).toBe(false);
      expect(sessionService.sessionInformation).toBeUndefined();
      expect(mockMatSnackBar.open).toHaveBeenCalledWith(
        'Your account has been deleted !',
        'Close',
        { duration: 3000 },
      );
      expect(router.navigate).toHaveBeenCalledWith(['/']);
    });
  });
});
