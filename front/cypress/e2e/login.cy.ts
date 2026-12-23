import type { SessionInformation } from '../../src/app/core/models/sessionInformation.interface';

describe('Login', () => {

  it('should log in successfully and redirect to the sessions page', () => {

    // Arrange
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

    cy.intercept('POST', '/api/auth/login', {
      statusCode: 200,
      body: mockSession
    }).as('login');

    cy.intercept('GET', '/api/session', {
      statusCode: 200,
      body: []
    }).as('sessions');

    // Act
    cy.login(credentials.email, credentials.password);

    // Assert
    cy.wait('@login').then(({ request, response }) => {
      expect(request.body).to.deep.equal(credentials);
      expect(response?.statusCode).to.equal(200);
    });

    cy.url().should('include', '/sessions');

    cy.wait('@sessions').then(({ request, response }) => {
      expect(request.headers['authorization'])
        .to.equal(`Bearer ${mockSession.token}`);

      expect(response?.statusCode).to.equal(200);
    });

  });

});
