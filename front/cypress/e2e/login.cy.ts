import { faker } from '@faker-js/faker'

describe('Login', () => {
  // Chaque scénario démarre sur une page de connexion propre.
  beforeEach(() => {
    // Garde des données pseudo-aléatoires reproductibles d'une exécution à l'autre.
    faker.seed(42)
    cy.visit('/login')
  })

  it('désactive la soumission tant que le formulaire est invalide', () => {
    // Au chargement, les champs sont vides : le formulaire ne peut pas être envoyé.
    cy.getByTestId('login-submit').should('be.disabled')

    // Une adresse e-mail invalide maintient le formulaire en état invalide,
    // même si le champ mot de passe est renseigné.
    cy.getByTestId('email-input').type('email-invalide')
    cy.getByTestId('password-input').type('test123')

    // Vérifie que le bouton reste désactivé et empêche donc l'envoi du formulaire.
    cy.getByTestId('login-submit').should('be.disabled')
  })

  it('connecte l’utilisateur et l’envoie vers les sessions', () => {
    // Faker évite de réutiliser des identifiants codés en dur dans le scénario.
    const credentials = {
      email: faker.internet.email(),
      password: faker.internet.password({ length: 12 }),
    }

    // Simule la réponse positive du serveur pour rendre le test indépendant
    // d'une API réelle et prévisible à chaque exécution.
    cy.intercept('POST', '/api/auth/login', {
      statusCode: 200,
      body: {
        id: 1,
        username: 'yoga@studio.com',
        firstName: 'Camille',
        lastName: 'Martin',
        admin: true,
      },
    }).as('login')

    // La page des sessions peut charger la liste après la redirection.
    // Adapter cette route et son corps si l'API du projet attend d'autres données.
    cy.intercept('GET', '/api/session', { body: [] }).as('sessions')

    // Saisit les identifiants puis déclenche explicitement la soumission.
    cy.getByTestId('email-input').type(credentials.email)
    cy.getByTestId('password-input').type(credentials.password)
    cy.getByTestId('login-submit').click()

    // Attend la requête et vérifie que le navigateur a envoyé les bonnes valeurs.
    cy.wait('@login').its('request.body').should('deep.equal', credentials)

    // Une réponse positive doit conduire à la page des sessions.
    cy.url().should('include', '/sessions')
  })

  it('affiche une erreur si l’API refuse la connexion', () => {
    // Génère aussi les identifiants du cas d'échec avec Faker.
    const credentials = {
      email: faker.internet.email(),
      password: faker.internet.password({ length: 12 }),
    }

    // Simule un refus d'authentification renvoyé par le serveur.
    cy.intercept('POST', '/api/auth/login', {
      statusCode: 401,
      body: { message: 'Unauthorized' },
    }).as('login')

    // Envoie des identifiants qui seront refusés par la réponse simulée.
    cy.getByTestId('email-input').type(credentials.email)
    cy.getByTestId('password-input').type(credentials.password)
    cy.getByTestId('login-submit').click()

    // Attend la réponse avant de vérifier l'affichage du message d'erreur
    // et l'absence de redirection vers les sessions.
    cy.wait('@login')
    cy.get('.error').should('be.visible')
    cy.url().should('include', '/login')
  })
})
