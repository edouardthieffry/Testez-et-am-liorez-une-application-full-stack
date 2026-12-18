import { faker } from '@faker-js/faker'

const teacher = {
  id: 3,
  firstName: 'Alexandre',
  lastName: 'Martin',
  createdAt: '2025-01-01T00:00:00.000Z',
  updatedAt: '2025-01-01T00:00:00.000Z',
}

// Prépare une session administrateur dans l'application en simulant la connexion.
function loginAs(admin = true): void {
  cy.intercept('POST', '/api/auth/login', {
    statusCode: 200,
    body: {
      token: 'fake-token',
      type: 'Bearer',
      id: admin ? 1 : 2,
      username: admin ? 'admin@example.com' : 'user@example.com',
      firstName: admin ? 'Admin' : 'Regular',
      lastName: 'User',
      admin,
    },
  }).as('login')

  cy.visit('/login')
  cy.getByTestId('email-input').type('admin@example.com')
  cy.getByTestId('password-input').type('password123')
  // Sélectionne le bouton submit par son type : login-submit est aussi utilisé
  // sur le bouton d'affichage du mot de passe dans le template actuel.
  cy.get('form.login-form button[type="submit"]').click()
  cy.wait('@login')
}

describe('Gestion des sessions', () => {
  beforeEach(() => {
    // Faker garde une suite de données reproductible pour faciliter le débogage.
    faker.seed(42)
  })

  it('crée une session et la retrouve dans la liste', () => {
    const newSession = {
      name: `Cours ${faker.word.words(2)}`,
      description: faker.lorem.sentence(),
      date: faker.date.soon({ days: 60 }).toISOString().slice(0, 10),
      teacher_id: teacher.id,
    }
    const createdSession = { ...newSession, id: 42, users: [] }
    let visibleSessions: object[] = []

    // Simule la liste initialement vide et les enseignants disponibles.
    cy.intercept('GET', '**/api/session', (request) => {
      request.reply({ body: visibleSessions })
    }).as('sessions')
    cy.intercept('GET', '**/api/teacher', { body: [teacher] }).as('teachers')

    loginAs()
    cy.wait('@sessions')
    cy.contains('button', 'Create').click()
    cy.wait('@teachers')

    // Renseigne les champs du formulaire avec les données générées par Faker.
    cy.getByTestId('session-name-input').type(newSession.name)
    cy.getByTestId('session-date-input').type(newSession.date)
    cy.getByTestId('session-teacher-select').click()
    cy.contains('mat-option', `${teacher.firstName} ${teacher.lastName}`).click()
    cy.getByTestId('session-description-input').type(newSession.description)

    // Simule la création, vérifie le corps de la requête, puis alimente la liste.
    cy.intercept('POST', '**/api/session', (request) => {
      expect(request.body).to.deep.equal(newSession)
      visibleSessions = [createdSession]
      request.reply({ statusCode: 200, body: createdSession })
    }).as('createSession')
    cy.getByTestId('session-save').click()
    cy.wait('@createSession')

    // Après sauvegarde, le formulaire revient à la liste qui contient la session.
    cy.url().should('include', '/sessions')
    cy.contains('.item mat-card-title', newSession.name).should('be.visible')
  })

  it('modifie une session existante', () => {
    const existingSession = {
      id: 42,
      name: 'Session à modifier',
      description: 'Description initiale',
      date: '2026-06-15',
      teacher_id: teacher.id,
      users: [],
      createdAt: '2025-01-01T00:00:00.000Z',
      updatedAt: '2025-01-01T00:00:00.000Z',
    }
    const updatedSession = {
      name: `Cours ${faker.word.words(2)}`,
      description: faker.lorem.sentence(),
      date: faker.date.soon({ days: 60 }).toISOString().slice(0, 10),
      teacher_id: teacher.id,
    }
    let visibleSessions: object[] = [existingSession]

    // Prépare la liste, les détails à modifier et les options du professeur.
    cy.intercept('GET', '**/api/session', (request) => {
      request.reply({ body: visibleSessions })
    }).as('sessions')
    cy.intercept('GET', '**/api/session/42', { body: existingSession }).as('sessionDetail')
    cy.intercept('GET', '**/api/teacher', { body: [teacher] }).as('teachers')

    loginAs()
    cy.wait('@sessions')
    cy.contains('.item', existingSession.name).within(() => {
      cy.contains('button', 'Edit').click()
    })
    cy.wait('@sessionDetail')
    cy.wait('@teachers')

    // Remplace les valeurs préremplies par les nouvelles données Faker.
    cy.getByTestId('session-name-input').clear().type(updatedSession.name)
    cy.getByTestId('session-date-input').clear().type(updatedSession.date)
    cy.getByTestId('session-teacher-select').click()
    cy.contains('mat-option', `${teacher.firstName} ${teacher.lastName}`).click()
    cy.getByTestId('session-description-input').clear().type(updatedSession.description)

    // Vérifie la requête PUT et met à jour la réponse de la liste simulée.
    cy.intercept('PUT', '**/api/session/42', (request) => {
      expect(request.body).to.deep.equal(updatedSession)
      visibleSessions = [{ ...existingSession, ...updatedSession }]
      request.reply({ statusCode: 200, body: visibleSessions[0] })
    }).as('updateSession')
    cy.getByTestId('session-save').click()
    cy.wait('@updateSession')

    // Confirme la redirection vers la liste et la présence du nouveau nom.
    cy.url().should('include', '/sessions')
    cy.contains('.item mat-card-title', updatedSession.name).should('be.visible')
  })

  it('supprime une session existante', () => {
    const sessionToDelete = {
      id: 42,
      name: 'Session à supprimer',
      description: faker.lorem.sentence(),
      date: '2026-06-15',
      teacher_id: teacher.id,
      users: [],
      createdAt: '2025-01-01T00:00:00.000Z',
      updatedAt: '2025-01-01T00:00:00.000Z',
    }
    let visibleSessions: object[] = [sessionToDelete]

    // Simule les données nécessaires à la liste et à la page de détail.
    cy.intercept('GET', '**/api/session', (request) => {
      request.reply({ body: visibleSessions })
    }).as('sessions')
    cy.intercept('GET', '**/api/session/42', { body: sessionToDelete }).as('sessionDetail')
    cy.intercept('GET', '**/api/teacher/3', { body: teacher }).as('teacherDetail')

    loginAs()
    cy.wait('@sessions')
    cy.contains('.item', sessionToDelete.name).within(() => {
      cy.contains('button', 'Detail').click()
    })
    cy.wait('@sessionDetail')
    cy.wait('@teacherDetail')

    // Répond à la suppression, puis simule une liste vide après redirection.
    cy.intercept('DELETE', '**/api/session/42', (request) => {
      visibleSessions = []
      request.reply({ statusCode: 200, body: {} })
    }).as('deleteSession')
    cy.contains('button', 'Delete').click()
    cy.wait('@deleteSession')

    // La session supprimée ne doit plus être présente dans la liste.
    cy.url().should('include', '/sessions')
    cy.contains('.item', sessionToDelete.name).should('not.exist')
  })

  it('lets a regular user participate in and leave a session', () => {
    let session = {
      id: 42,
      name: 'Session ouverte aux participants',
      description: 'Une séance de yoga',
      date: '2026-06-15',
      teacher_id: teacher.id,
      users: [] as number[],
      createdAt: '2025-01-01T00:00:00.000Z',
      updatedAt: '2025-01-01T00:00:00.000Z',
    }

    cy.intercept('GET', '**/api/session', { body: [session] }).as('sessions')
    cy.intercept('GET', '**/api/session/42', (request) => {
      request.reply({ body: session })
    }).as('sessionDetail')
    cy.intercept('GET', '**/api/teacher/3', { body: teacher }).as('teacherDetail')
    cy.intercept('POST', '**/api/session/42/participate/2', (request) => {
      session = { ...session, users: [2] }
      request.reply({ statusCode: 200, body: {} })
    }).as('participate')
    cy.intercept('DELETE', '**/api/session/42/participate/2', (request) => {
      session = { ...session, users: [] }
      request.reply({ statusCode: 200, body: {} })
    }).as('unparticipate')

    loginAs(false)
    cy.wait('@sessions')
    cy.contains('.item', session.name).within(() => {
      cy.contains('button', 'Detail').click()
    })
    cy.wait('@sessionDetail')
    cy.wait('@teacherDetail')

    cy.contains('button', 'Participate').click()
    cy.wait('@participate')
    cy.wait('@sessionDetail')
    cy.contains('button', 'Do not participate').should('be.visible')

    cy.contains('button', 'Do not participate').click()
    cy.wait('@unparticipate')
    cy.wait('@sessionDetail')
    cy.contains('button', 'Participate').should('be.visible')
  })
})
