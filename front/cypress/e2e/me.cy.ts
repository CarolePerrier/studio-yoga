import type { SessionInformation } from '../../src/app/core/models/sessionInformation.interface';

describe('My account', () => {

  let admin: SessionInformation;
  let user: SessionInformation;

  const accountDates = {
    createdAt: '2026-01-15T12:00:00',
    updatedAt: '2026-02-20T12:00:00'
  };

  beforeEach(() => {

    cy.fixture('admin.json').then((data: SessionInformation) => {
      admin = data;
    });

    cy.fixture('user.json').then((data: SessionInformation) => {
      user = data;
    });

  });

  function openAccountPage(isAdmin = false): void {

    cy.then(() => {

      const session = isAdmin ? admin : user;

      const account = {
        id: session.id,
        email: session.username,
        firstName: session.firstName,
        lastName: session.lastName,
        admin: session.admin,
        ...accountDates
      };

      cy.intercept('POST', '/api/auth/login', {
        statusCode: 200,
        body: session
      }).as('login');

      cy.intercept('GET', '/api/session', {
        statusCode: 200,
        body: []
      }).as('sessions');

      cy.intercept('GET', `/api/user/${session.id}`, {
        statusCode: 200,
        body: account
      }).as('account');

      cy.visit('/login');

      cy.get('#login-email')
        .type(session.username);

      cy.get('#login-password')
        .type('TestPassword123!', { log: false });

      cy.get('button[type="submit"]')
        .should('be.enabled')
        .click();

      cy.wait('@login');

      cy.location('pathname')
        .should('eq', '/sessions');

      cy.wait('@sessions');

      cy.contains('Account')
        .should('be.visible')
        .click();

      cy.location('pathname')
        .should('eq', '/me');

      cy.wait('@account');

    });

  }

  function deleteButton() {
    return cy.get('.account-delete button');
  }

  describe('Account information', () => {

    it('should display the account page title', () => {

      openAccountPage();

      cy.contains('h1', 'User information')
        .should('be.visible');

    });

    it('should display the authenticated user name', () => {

      openAccountPage();

      cy.get('.account-content')
        .should('contain.text', 'Alice MARTIN');

    });

    it('should display the authenticated user email', () => {

      openAccountPage();

      cy.get('.account-content')
        .should('contain.text', 'alice@example.com');

    });

    it('should display the account creation and update dates', () => {

      openAccountPage();

      cy.get('.account-dates')
        .should('contain.text', 'Created at:')
        .and('contain.text', 'January 15, 2026')
        .and('contain.text', 'Last update:')
        .and('contain.text', 'February 20, 2026');

    });

  });

  describe('Authenticated API requests', () => {

    it('should retrieve the authenticated user account', () => {

      openAccountPage();

      cy.get('@account.all')
        .should('have.length', 1);

      cy.get('@account').then(({ request, response }) => {

        expect(request.method)
          .to.equal('GET');

        expect(new URL(request.url).pathname)
          .to.equal(`/api/user/${user.id}`);

        expect(response?.statusCode)
          .to.equal(200);

        expect(response?.body.id)
          .to.equal(user.id);

      });

    });

    it('should send the JWT when retrieving the account', () => {

      openAccountPage();

      cy.get('@account').then(({ request }) => {

        expect(request.headers['authorization'])
          .to.equal(`Bearer ${user.token}`);

      });

    });

  });

  describe('Role-based permissions', () => {

    it('should display the delete button for a regular user', () => {

      openAccountPage();

      cy.contains('Delete my account:')
        .should('be.visible');

      deleteButton()
        .should('be.visible')
        .and('be.enabled');

    });

    it('should not display administrator information for a regular user', () => {

      openAccountPage();

      cy.contains('You are admin')
        .should('not.exist');

    });

    it('should display administrator information for an admin', () => {

      openAccountPage(true);

      cy.get('.account-content')
        .should('contain.text', 'Test ADMIN')
        .and('contain.text', 'admin@example.com');

      cy.contains('You are admin')
        .should('be.visible');

    });

    it('should hide the delete button for an admin', () => {

      openAccountPage(true);

      deleteButton()
        .should('not.exist');

      cy.contains('Delete my account:')
        .should('not.exist');

    });

  });

  describe('Navigation', () => {

    it('should navigate back to the sessions list', () => {

      openAccountPage();

      cy.get('button[aria-label="Go back"]')
        .should('be.visible')
        .click();

      cy.location('pathname')
        .should('eq', '/sessions');

      cy.contains('Sessions available')
        .should('be.visible');

    });

  });

  describe('Account deletion', () => {

    it('should delete the account, log out and redirect to login', () => {

      openAccountPage();

      cy.then(() => {

        cy.intercept('DELETE', `/api/user/${user.id}`, {
          statusCode: 200,
          body: null
        }).as('deleteAccount');

      });

      deleteButton()
        .should('be.enabled')
        .click();

      cy.wait('@deleteAccount').then(({ request, response }) => {

        expect(request.method)
          .to.equal('DELETE');

        expect(request.headers['authorization'])
          .to.equal(`Bearer ${user.token}`);

        expect(response?.statusCode)
          .to.equal(200);

      });

      cy.location('pathname')
        .should('eq', '/login');

      cy.contains('Your account has been deleted!')
        .should('be.visible');

      cy.get('#login-email')
        .should('be.visible');

      cy.get('#login-password')
        .should('be.visible');

      cy.visit('/me');

      cy.location('pathname')
        .should('eq', '/login');

    });

  });

});
