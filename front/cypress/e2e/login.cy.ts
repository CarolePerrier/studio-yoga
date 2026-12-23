import type { SessionInformation } from '../../src/app/core/models/sessionInformation.interface';

describe('Login', () => {

  const credentials = {
    email: 'admin@example.com',
    password: 'TestPassword123!'
  };

  const mockSession: SessionInformation = {
    token: 'mock-jwt-token',
    type: 'Bearer',
    id: 1,
    username: credentials.email,
    firstName: 'Test',
    lastName: 'Admin',
    admin: true
  };

  const emailSelector = '#login-email';
  const passwordSelector = '#login-password';
  const submitSelector = 'button[type="submit"]';
  const errorSelector = '[role="alert"]';

  function mockSuccessfulLogin(): void {
    cy.intercept('POST', '/api/auth/login', {
      statusCode: 200,
      body: mockSession
    }).as('login');

    cy.intercept('GET', '/api/session', {
      statusCode: 200,
      body: []
    }).as('sessions');
  }

  function mockFailedLogin(): void {
    cy.intercept('POST', '/api/auth/login', {
      statusCode: 401,
      body: {
        message: 'Unauthorized'
      }
    }).as('failedLogin');
  }

  describe('Login form', () => {

    beforeEach(() => {
      cy.visit('/login');
    });

    it('should display the login form', () => {
      cy.contains('mat-card-title', 'Login')
        .should('be.visible');

      cy.get('.login-form')
        .should('be.visible');

      cy.get(emailSelector)
        .should('be.visible')
        .and('have.attr', 'type', 'email');

      cy.get(passwordSelector)
        .should('be.visible')
        .and('have.attr', 'type', 'password');

      cy.get(submitSelector)
        .should('be.visible')
        .and('contain.text', 'Submit');

      cy.get(errorSelector)
        .should('not.exist');
    });

    it('should disable submission when the form is empty', () => {
      cy.get(submitSelector)
        .should('be.disabled');
    });

    it('should reject an invalid email', () => {
      cy.get(emailSelector)
        .type('invalid-email');

      cy.get(passwordSelector)
        .type(credentials.password, { log: false });

      cy.get(submitSelector)
        .should('be.disabled');
    });

    it('should require an email', () => {
      cy.get(passwordSelector)
        .type(credentials.password, { log: false });

      cy.get(submitSelector)
        .should('be.disabled');
    });

    it('should require a password', () => {
      cy.get(emailSelector)
        .type(credentials.email);

      cy.get(submitSelector)
        .should('be.disabled');
    });

    it('should reject a whitespace-only password', () => {
      cy.get(emailSelector)
        .type(credentials.email);

      cy.get(passwordSelector)
        .type('   ', { log: false });

      cy.get(submitSelector)
        .should('be.disabled');
    });

    it('should toggle password visibility', () => {
      cy.get(passwordSelector)
        .type(credentials.password, { log: false })
        .should('have.attr', 'type', 'password');

      cy.get('button[aria-label="Show password"]')
        .click();

      cy.get(passwordSelector)
        .should('have.attr', 'type', 'text');

      cy.get('button[aria-label="Hide password"]')
        .click();

      cy.get(passwordSelector)
        .should('have.attr', 'type', 'password');
    });

  });

  describe('Authentication', () => {

    it('should log in successfully and redirect to the sessions page', () => {

      // Arrange
      mockSuccessfulLogin();

      // Act
      cy.login(credentials.email, credentials.password);

      // Assert
      cy.wait('@login').then(({ request, response }) => {
        expect(request.body).to.deep.equal(credentials);
        expect(response?.statusCode).to.equal(200);
      });

      cy.location('pathname')
        .should('eq', '/sessions');

      cy.wait('@sessions').then(({ request, response }) => {
        expect(request.headers['authorization'])
          .to.equal(`Bearer ${mockSession.token}`);

        expect(response?.statusCode).to.equal(200);
      });

    });

    it('should display an error for invalid credentials', () => {

      // Arrange
      mockFailedLogin();

      // Act
      cy.login(credentials.email, 'wrong-password');

      // Assert
      cy.wait('@failedLogin').then(({ response }) => {
        expect(response?.statusCode).to.equal(401);
      });

      cy.get(errorSelector)
        .should('be.visible')
        .and('contain.text', 'An error occurred');

      cy.location('pathname')
        .should('eq', '/login');

    });

    it('should allow a successful login after a failed attempt', () => {

      // Arrange
      mockFailedLogin();

      // Act - First attempt
      cy.login(credentials.email, 'wrong-password');

      cy.wait('@failedLogin');

      cy.get(errorSelector)
        .should('be.visible');

      // Arrange - Second attempt
      mockSuccessfulLogin();

      // Act - Correct the password
      cy.get(passwordSelector)
        .clear()
        .type(credentials.password, { log: false });

      cy.get(submitSelector)
        .should('be.enabled')
        .click();

      // Assert
      cy.wait('@login').then(({ request, response }) => {
        expect(request.body).to.deep.equal(credentials);
        expect(response?.statusCode).to.equal(200);
      });

      cy.location('pathname')
        .should('eq', '/sessions');

      cy.wait('@sessions');

      cy.get(errorSelector)
        .should('not.exist');

    });

  });

});
