function loginAs(admin: boolean): void {
  const account = admin
    ? { id: 1, email: 'admin@example.com', firstName: 'yoga', lastName: 'studio', admin: true }
    : { id: 2, email: 'user@example.com', firstName: 'Camille', lastName: 'Martin', admin: false }

  cy.intercept('POST', '/api/auth/login', {
    statusCode: 200,
    body: { ...account, username: account.email, token: 'fake-token', type: 'Bearer' },
  }).as('login')
  cy.intercept('GET', '**/api/session', { body: [] }).as('sessions')

  cy.visit('/login')
  cy.getByTestId('email-input').type(account.email)
  cy.getByTestId('password-input').type('password123')
  cy.get('form.login-form button[type="submit"]').click()
  cy.wait('@login')
}

describe('Mon compte', () => {
  const regularUser = {
    id: 2,
    email: 'user@example.com',
    firstName: 'Camille',
    lastName: 'Martin',
    admin: false,
    password: 'password123',
    createdAt: '2025-01-01T00:00:00.000Z',
    updatedAt: '2025-02-01T00:00:00.000Z',
  }

  it('affiche les informations du compte et permet de revenir aux sessions', () => {
    cy.intercept('GET', '**/api/user/2', { body: regularUser }).as('user')

    loginAs(false)
    cy.getByTestId('account-button').click()
    cy.wait('@user')

    cy.contains('h1', 'User information').should('be.visible')
    cy.contains('Name: Grace HOPPER').should('be.visible')
    cy.contains('Email: user@example.com').should('be.visible')
    cy.contains('Create at:').should('be.visible')
    cy.contains('Last update:').should('be.visible')
    cy.getByTestId('delete-button').should('be.visible')

    cy.get('button mat-icon').contains('arrow_back').parent('button').click()
    cy.url().should('include', '/sessions')
  })

  it('indique quand le compte appartient à un administrateur', () => {
    const admin = {
      ...regularUser,
      id: 1,
      email: 'admin@example.com',
      firstName: 'yoga',
      lastName: 'studio',
      admin: true,
    }
    cy.intercept('GET', '**/api/user/1', { body: admin }).as('user')

    loginAs(true)
    cy.getByTestId('account-button').click()
    cy.wait('@user')

    cy.getByTestId('admin-message').should('contain.text', 'You are admin')
    cy.getByTestId('delete-button').should('not.exist')
  })

  it('supprime le compte utilisateur et termine la session', () => {
    cy.intercept('GET', '**/api/user/2', { body: regularUser }).as('user')
    cy.intercept('DELETE', '**/api/user/2', { statusCode: 200, body: {} }).as('deleteUser')

    loginAs(false)
    cy.getByTestId('account-button').click()
    cy.wait('@user')
    cy.getByTestId('delete-button').click()

    cy.wait('@deleteUser')
    cy.url().should('include', '/login')
    cy.getByTestId('login-button').should('be.visible')
    cy.getByTestId('logout-button').should('not.exist')
    cy.contains('Your account has been deleted !').should('be.visible')
  })
})
