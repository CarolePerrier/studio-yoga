import type { SessionInformation } from '../../src/app/core/models/sessionInformation.interface';

describe('Application navigation', () => {

  let user: SessionInformation;

  beforeEach(() => {

    cy.fixture<SessionInformation>('user').then(data => {
      user = data;
    });

  });

  // ==========================================
  // Reusable helpers
  // ==========================================

  function navigation() {
    return cy.get('nav[aria-label="Main navigation"]');
  }

  function login(): void {

    cy.then(() => {

      cy.intercept('POST', '/api/auth/login', {
        statusCode: 200,
        body: user
      }).as('login');

      cy.intercept('GET', '/api/session', {
        statusCode: 200,
        fixture: 'sessions.json'
      }).as('sessions');

      cy.intercept('GET', '/api/teacher', {
        statusCode: 200,
        fixture: 'teachers.json'
      }).as('teachers');

      cy.intercept('GET', `/api/user/${user.id}`, {
        statusCode: 200,
        body: {
          id: user.id,
          email: user.username,
          firstName: user.firstName,
          lastName: user.lastName,
          admin: user.admin,
          createdAt: '2026-01-15T12:00:00',
          updatedAt: '2026-02-20T12:00:00'
        }
      }).as('account');

      cy.login(user.username, 'TestPassword123!');

      cy.wait('@login');
      cy.wait('@sessions');

      cy.location('pathname')
        .should('eq', '/sessions');

    });

  }

  function navigateWithoutReload(path: string): void {

    cy.window().then(win => {

      win.history.pushState(null, '', path);

      win.dispatchEvent(
        new PopStateEvent('popstate')
      );

    });

  }

  // ==========================================
  // Public navigation
  // ==========================================

  describe('Public navigation', () => {

    it('should display the application title', () => {

      cy.visit('/login');

      cy.get('.app-title')
        .should('be.visible')
        .and('have.text', 'Yoga app');

    });

    it('should display public navigation links', () => {

      cy.visit('/login');

      navigation().within(() => {

        cy.contains('a', 'Login')
          .should('be.visible');

        cy.contains('a', 'Register')
          .should('be.visible');

        cy.contains('a', 'Sessions')
          .should('not.exist');

        cy.contains('a', 'Account')
          .should('not.exist');

        cy.contains('button', 'Logout')
          .should('not.exist');

      });

    });

    it('should redirect the root URL to login', () => {

      cy.visit('/');

      cy.location('pathname')
        .should('eq', '/login');

      cy.get('#login-email')
        .should('be.visible');

    });

    it('should navigate between login and register', () => {

      cy.visit('/login');

      navigation()
        .contains('a', 'Register')
        .click();

      cy.location('pathname')
        .should('eq', '/register');

      cy.get('#register-email')
        .should('be.visible');

      navigation()
        .contains('a', 'Login')
        .click();

      cy.location('pathname')
        .should('eq', '/login');

      cy.get('#login-email')
        .should('be.visible');

    });

  });

  // ==========================================
  // AuthGuard
  // ==========================================

  describe('Protected routes', () => {

    const protectedRoutes = [
      '/sessions',
      '/sessions/detail/1',
      '/sessions/create',
      '/sessions/update/1',
      '/me'
    ];

    protectedRoutes.forEach(path => {

      it(`should redirect unauthenticated access to ${path}`, () => {

        cy.visit(path);

        cy.location('pathname')
          .should('eq', '/login');

        cy.get('#login-email')
          .should('be.visible');

      });

    });

  });

  // ==========================================
  // Authenticated navigation
  // ==========================================

  describe('Authenticated navigation', () => {

    it('should display authenticated navigation links', () => {

      login();

      navigation().within(() => {

        cy.contains('a', 'Sessions')
          .should('be.visible');

        cy.contains('a', 'Account')
          .should('be.visible');

        cy.contains('button', 'Logout')
          .should('be.visible');

        cy.contains('a', 'Login')
          .should('not.exist');

        cy.contains('a', 'Register')
          .should('not.exist');

      });

    });

    it('should navigate between sessions and account', () => {

      login();

      navigation()
        .contains('a', 'Account')
        .click();

      cy.wait('@account');

      cy.location('pathname')
        .should('eq', '/me');

      cy.contains('h1', 'User information')
        .should('be.visible');

      navigation()
        .contains('a', 'Sessions')
        .click();

      cy.wait('@sessions');

      cy.location('pathname')
        .should('eq', '/sessions');

      cy.contains('Sessions available')
        .should('be.visible');

    });

    it('should log out and redirect to login', () => {

      login();

      navigation()
        .contains('button', 'Logout')
        .click();

      cy.location('pathname')
        .should('eq', '/login');

      cy.get('#login-email')
        .should('be.visible');

      navigation().within(() => {

        cy.contains('a', 'Login')
          .should('be.visible');

        cy.contains('a', 'Register')
          .should('be.visible');

        cy.contains('a', 'Sessions')
          .should('not.exist');

        cy.contains('a', 'Account')
          .should('not.exist');

        cy.contains('button', 'Logout')
          .should('not.exist');

      });

      navigateWithoutReload('/sessions');

      cy.location('pathname')
        .should('eq', '/login');

    });

  });

  // ==========================================
  // UnauthGuard
  // ==========================================

  describe('Guest-only routes', () => {

    const guestRoutes = [
      '/login',
      '/register'
    ];

    guestRoutes.forEach(path => {

      it(`should redirect authenticated access to ${path}`, () => {

        login();

        navigateWithoutReload(path);

        cy.location('pathname')
          .should('eq', '/sessions');

        cy.contains('Sessions available')
          .should('be.visible');

      });

    });

  });

  // ==========================================
  // Administrator restrictions
  // ==========================================

  describe('Administrator-only screens', () => {

    const adminRoutes = [
      '/sessions/create',
      '/sessions/update/1'
    ];

    adminRoutes.forEach(path => {

      it(`should prevent regular user access to ${path}`, () => {

        login();

        navigateWithoutReload(path);

        cy.location('pathname')
          .should('eq', '/sessions');

        cy.contains('Sessions available')
          .should('be.visible');

        cy.get('#session-name')
          .should('not.exist');

      });

    });

  });

  // ==========================================
  // Not found page
  // ==========================================

  describe('Not found page', () => {

    it('should display the 404 page', () => {

      cy.visit('/404');

      cy.location('pathname')
        .should('eq', '/404');

      cy.contains('h1', 'Page not found !')
        .should('be.visible');

    });

    it('should redirect an unknown URL to the 404 page', () => {

      cy.visit('/unknown-page');

      cy.location('pathname')
        .should('eq', '/404');

      cy.contains('h1', 'Page not found !')
        .should('be.visible');

    });

    it('should allow navigation back to login from the 404 page', () => {

      cy.visit('/404');

      navigation()
        .contains('a', 'Login')
        .click();

      cy.location('pathname')
        .should('eq', '/login');

      cy.get('#login-email')
        .should('be.visible');

    });

    it('should display the 404 page for an authenticated user', () => {

      login();

      navigateWithoutReload('/unknown-page');

      cy.location('pathname')
        .should('eq', '/404');

      cy.contains('h1', 'Page not found !')
        .should('be.visible');

      navigation()
        .contains('a', 'Sessions')
        .should('be.visible');

    });

  });

});
