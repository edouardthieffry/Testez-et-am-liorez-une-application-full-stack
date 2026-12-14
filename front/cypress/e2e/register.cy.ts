import { faker } from '@faker-js/faker'

describe('Register', () => {
  // Chaque scénario commence sur la page d'inscription.
  beforeEach(() => {
    // Utilise la même séquence de données générées à chaque exécution,
    // ce qui facilite la reproduction d'un éventuel échec.
    faker.seed(42)
    cy.visit('/register')
  })

  it('désactive la soumission tant que le formulaire est invalide', () => {
    // Les champs vides ne permettent pas d'envoyer le formulaire.
    cy.getByTestId('register-submit').should('be.disabled')

    // Remplit les autres champs avec des valeurs valides, mais conserve
    // une adresse e-mail invalide pour vérifier la validation du champ.
    cy.getByTestId('register-first-name-input').type('Camille')
    cy.getByTestId('register-last-name-input').type('Martin')
    cy.getByTestId('register-email-input').type('email-invalide')
    cy.getByTestId('register-password-input').type('motdepasse123')

    // Le bouton reste désactivé tant que l'adresse e-mail n'est pas valide.
    cy.getByTestId('register-submit').should('be.disabled')
  })

  it('inscrit l’utilisateur et le redirige vers la connexion', () => {
    // Génère des données réalistes. Les prénoms et noms ont une longueur
    // garantie supérieure au minimum demandé par le formulaire.
    const user = {
      firstName: faker.string.alpha({ length: 8 }),
      lastName: faker.string.alpha({ length: 8 }),
      email: faker.internet.email(),
      password: faker.internet.password({ length: 12 }),
    }

    // Simule une inscription acceptée par l'API.
    cy.intercept('POST', '/api/auth/register', {
      statusCode: 200,
      body: {},
    }).as('register')

    // Renseigne le formulaire avec les données générées puis le soumet.
    cy.getByTestId('register-first-name-input').type(user.firstName)
    cy.getByTestId('register-last-name-input').type(user.lastName)
    cy.getByTestId('register-email-input').type(user.email)
    cy.getByTestId('register-password-input').type(user.password)
    cy.getByTestId('register-submit').click()

    // Vérifie que la requête contient exactement les valeurs saisies.
    cy.wait('@register').its('request.body').should('deep.equal', user)

    // Une inscription réussie renvoie l'utilisateur sur la page de connexion.
    cy.url().should('include', '/login')
  })

  it('affiche une erreur si l’API refuse l’inscription', () => {
    // Génère des données valides afin que le formulaire puisse être soumis.
    const user = {
      firstName: faker.string.alpha({ length: 8 }),
      lastName: faker.string.alpha({ length: 8 }),
      email: faker.internet.email(),
      password: faker.internet.password({ length: 12 }),
    }

    // Simule un refus de l'API, par exemple si l'adresse est déjà utilisée.
    cy.intercept('POST', '/api/auth/register', {
      statusCode: 409,
      body: { message: 'Email already used' },
    }).as('register')

    // Remplit et envoie le formulaire avec les données générées.
    cy.getByTestId('register-first-name-input').type(user.firstName)
    cy.getByTestId('register-last-name-input').type(user.lastName)
    cy.getByTestId('register-email-input').type(user.email)
    cy.getByTestId('register-password-input').type(user.password)
    cy.getByTestId('register-submit').click()

    // Attend la réponse d'erreur, vérifie le message affiché et confirme
    // que l'utilisateur reste sur le formulaire d'inscription.
    cy.wait('@register')
    cy.get('.error').should('be.visible')
    cy.url().should('include', '/register')
  })
})
