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
import { RegisterRequest } from '../../core/models/registerRequest.interface';
import { AuthService } from '../../core/service/auth.service';
import { RegisterComponent } from './register.component';

describe('RegisterComponent Integration tests', () => {
  let component: RegisterComponent;
  let fixture: ComponentFixture<RegisterComponent>;
  let debugElement: DebugElement;
  let httpTestingController: HttpTestingController;
  let router: Router;

  const registerApiUrl = '/api/auth/register';

  const mockRegisterRequest: RegisterRequest = {
    email: 'user@example.com',
    firstName: 'Alexandre',
    lastName: 'Martin',
    password: 'secure-password',
  };

  beforeEach(async () => {
    // Configure le composant avec le vrai client HTTP, son contrôleur de test et le routeur.
    await TestBed.configureTestingModule({
      imports: [RegisterComponent],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        provideNoopAnimations(),
        AuthService,
      ],
    }).compileComponents();

    httpTestingController = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);

    // Espionner la navigation permet de vérifier la redirection sans changer de page.
    jest.spyOn(router, 'navigate').mockResolvedValue(true);

    // Créer le composant et rendre son formulaire accessible au test.
    fixture = TestBed.createComponent(RegisterComponent);
    component = fixture.componentInstance;
    debugElement = fixture.debugElement;

    fixture.detectChanges();
  });

  afterEach(() => {
    // Vérifier qu'aucune requête HTTP du test n'est restée sans réponse.
    httpTestingController.verify();
    // Réinitialiser les espions entre les scénarios.
    jest.clearAllMocks();
  });

  it('should POST register request and redirect to /login on success', async () => {
    // Remplir le formulaire avec les données d'inscription du scénario.
    component.form.setValue(mockRegisterRequest);
    fixture.detectChanges();

    // Soumettre le formulaire comme le ferait l'utilisateur.
    const submitButton = debugElement.query(By.css('button[type="submit"]'));
    submitButton.nativeElement.click();

    // Intercepter la requête émise et vérifier sa méthode et son contenu.
    const req = httpTestingController.expectOne(registerApiUrl);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(mockRegisterRequest);

    // Simuler une réponse réussie de l'API pour laisser le composant traiter le succès.
    req.flush(null);

    // Vérifier que l'inscription réussie redirige vers la page de connexion.
    expect(router.navigate).toHaveBeenCalledWith(['/login']);
  });

  it('should handle HTTP error, display error message in DOM and not navigate', () => {
    // Remplir puis soumettre le formulaire pour déclencher l'appel d'inscription.
    component.form.setValue(mockRegisterRequest);
    fixture.detectChanges();

    const submitButton = debugElement.query(By.css('button[type="submit"]'));
    submitButton.nativeElement.click();

    // Récupérer la requête envoyée et confirmer qu'elle utilise la méthode POST.
    const req = httpTestingController.expectOne(registerApiUrl);
    expect(req.request.method).toBe('POST');

    // Simuler un rejet de l'API, par exemple lorsque l'adresse email existe déjà.
    req.flush('Email already exists', {
      status: 400,
      statusText: 'Bad Request',
    });

    // Mettre à jour le DOM après le traitement de l'erreur par le composant.
    fixture.detectChanges();

    // Vérifier que l'erreur est visible, mémorisée par le composant et sans redirection.
    const errorMessage = debugElement.query(
      By.css('[data-testid="error-message"]'),
    );
    expect(errorMessage).toBeTruthy();
    expect(errorMessage.nativeElement.textContent.trim()).toBe(
      'An error occurred',
    );
    expect(component.onError).toBe(true);
    expect(router.navigate).not.toHaveBeenCalled();
  });
});
