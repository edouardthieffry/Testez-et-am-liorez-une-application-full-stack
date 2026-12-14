import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import { DebugElement } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { provideNoopAnimations } from '@angular/platform-browser/animations';
import { provideRouter, Router } from '@angular/router';
import { expect, jest } from '@jest/globals';
import { firstValueFrom } from 'rxjs';
import { SessionInformation } from '../../core/models/sessionInformation.interface';
import { AuthService } from '../../core/service/auth.service';
import { SessionService } from '../../core/service/session.service';
import { LoginComponent } from './login.component';

describe('LoginComponent Integration tests', () => {
  let component: LoginComponent;
  let fixture: ComponentFixture<LoginComponent>;
  let debugElement: DebugElement;
  let httpTestingController: HttpTestingController;
  let sessionService: SessionService;
  let router: Router;

  const loginApiUrl = '/api/auth/login';

  const mockSessionInformation: SessionInformation = {
    token: 'fake-token',
    type: 'Bearer',
    id: 1,
    username: 'user@example.com',
    firstName: 'Alexandre',
    lastName: 'Martin',
    admin: false,
  };

  beforeEach(async () => {
    // Configurer le composant avec les clients HTTP, le routeur et le service de session.
    await TestBed.configureTestingModule({
      imports: [LoginComponent],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        provideNoopAnimations(),
        AuthService,
        SessionService,
      ],
    }).compileComponents();

    httpTestingController = TestBed.inject(HttpTestingController);
    sessionService = TestBed.inject(SessionService);
    router = TestBed.inject(Router);

    // Espionner la navigation pour vérifier la redirection sans changer de page.
    jest.spyOn(router, 'navigate').mockResolvedValue(true);

    // Créer le composant et rendre son formulaire disponible dans le DOM de test.
    fixture = TestBed.createComponent(LoginComponent);
    component = fixture.componentInstance;
    debugElement = fixture.debugElement;
    fixture.detectChanges();
  });

  afterEach(() => {
    // Vérifier qu'aucune requête HTTP n'est restée en attente à la fin du scénario.
    httpTestingController.verify();
    // Réinitialiser les espions avant le test suivant.
    jest.clearAllMocks();
  });

  it('should POST login request, update session state and redirect on success', async () => {
    // Renseigner les identifiants valides dans le formulaire.
    component.form.setValue({
      email: 'user@example.com',
      password: 'secure-password',
    });
    fixture.detectChanges();

    // Soumettre le formulaire comme le ferait l'utilisateur.
    const submitButton = debugElement.query(By.css('button[type="submit"]'));
    submitButton.nativeElement.click();

    // Récupérer la requête de connexion et vérifier son endpoint, sa méthode et son corps.
    const req = httpTestingController.expectOne(loginApiUrl);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({
      email: 'user@example.com',
      password: 'secure-password',
    });
    // Simuler une réponse réussie contenant les informations de session et le jeton.
    req.flush(mockSessionInformation);

    // Vérifier que la session est enregistrée et que l'état connecté est émis.
    expect(sessionService.isLogged).toBe(true);
    expect(sessionService.sessionInformation).toEqual(mockSessionInformation);
    await expect(firstValueFrom(sessionService.$isLogged())).resolves.toBe(
      true,
    );

    // Vérifier la redirection vers la liste des sessions après la connexion.
    expect(router.navigate).toHaveBeenCalledWith(['/sessions']);
  });

  it('should handle HTTP 401 error, render error message in DOM and keep user logged out', () => {
    // Renseigner un mot de passe invalide pour simuler un échec d'authentification.
    component.form.setValue({
      email: 'user@example.com',
      password: 'wrong-password',
    });
    fixture.detectChanges();

    // Soumettre le formulaire pour déclencher la requête de connexion.
    const submitButton = debugElement.query(By.css('button[type="submit"]'));
    submitButton.nativeElement.click();

    // Récupérer la requête puis simuler une réponse 401 du serveur.
    const req = httpTestingController.expectOne(loginApiUrl);
    expect(req.request.method).toBe('POST');
    req.flush('Bad credentials', { status: 401, statusText: 'Unauthorized' });

    // Rafraîchir le DOM afin de prendre en compte l'erreur affichée par le composant.
    fixture.detectChanges();

    // Vérifier que le message d'erreur est présent et visible dans le DOM.
    const errorMessage = debugElement.query(
      By.css('[data-testid="error-message"]'),
    );
    expect(errorMessage).toBeTruthy();
    expect(errorMessage.nativeElement.textContent.trim()).toBe(
      'An error occurred',
    );

    // Confirmer que l'échec ne connecte pas l'utilisateur et ne déclenche pas de redirection.
    expect(sessionService.isLogged).toBe(false);
    expect(router.navigate).not.toHaveBeenCalled();
  });
});
