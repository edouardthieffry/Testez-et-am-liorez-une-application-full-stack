describe('App spec', () => {
  // Ici on passe par le formulaire pour que cy.intercept puisse simuler l'API.
  // cy.request() utilisé par cy.loginAsAdmin() ne passe pas par les interceptions.
  const loginAsAdmin = () => {
    cy.intercept('POST', '/api/auth/login', {
      statusCode: 200,
      body: {
        token: 'fake-token',
        type: 'Bearer',
        id: 1,
        username: 'admin@example.com',
        firstName: 'Admin',
        lastName: 'User',
        admin: true,
      },
    }).as('login');

    cy.visit('/login');
    cy.getByTestId('email-input').type('admin@example.com');
    cy.getByTestId('password-input').type('password123');
    cy.get('form.login-form button[type="submit"]').click();
    cy.wait('@login');
  };

  it('should redirect to /login while not logged in', () => {
    cy.visit('/sessions');
    cy.url().should('include', '/login');
  });

  it('should display login and register links when not logged', () => {
    cy.visit('/');
    cy.getByTestId('login-button').should('be.visible');
    cy.getByTestId('register-button').should('be.visible');
    cy.getByTestId('logout-button').should('not.exist');
  });

  it('should display the logout link and hide login/register links when logged', () => {
    loginAsAdmin();

    cy.getByTestId('logout-button').should('be.visible');
    cy.getByTestId('login-button').should('not.exist');
    cy.getByTestId('register-button').should('not.exist');
  });

  it('should logout and navigate back to the home page when click logout', () => {
    loginAsAdmin();

    cy.getByTestId('logout-button').click();

    cy.url().should('contain', '/login');
    cy.getByTestId('login-button').should('be.visible');
    cy.getByTestId('logout-button').should('not.exist');
  });
});
