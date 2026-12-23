import type { Session } from '../../src/app/core/models/session.interface';
import type { SessionInformation } from '../../src/app/core/models/sessionInformation.interface';

describe('Sessions list', () => {

  const sessionCardSelector = '.item';
  const pageTitle = 'Sessions available';
  const password = 'TestPassword123!';

  function openSessionsPage(
    admin = false,
    emptyList = false
  ): void {

    const profile = admin ? 'admin' : 'user';

    cy.intercept('POST', '/api/auth/login', {
      statusCode: 200,
      fixture: `${profile}.json`
    }).as('login');

    if (emptyList) {
      cy.intercept('GET', '/api/session', {
        statusCode: 200,
        body: []
      }).as('sessions');
    } else {
      cy.intercept('GET', '/api/session', {
        statusCode: 200,
        fixture: 'sessions.json'
      }).as('sessions');
    }

    cy.fixture<SessionInformation>(profile).then(user => {
      cy.login(user.username, password);
    });

    cy.wait('@login');

    cy.location('pathname')
      .should('eq', '/sessions');

    cy.wait('@sessions');
  }

  describe('Sessions display', () => {

    beforeEach(() => {
      openSessionsPage();
    });

    it('should display the sessions page title', () => {

      cy.contains('mat-card-title', pageTitle)
        .should('be.visible');

    });

    it('should retrieve and display all sessions', () => {

      cy.fixture<Session[]>('sessions').then(sessions => {

        cy.get(sessionCardSelector)
          .should('have.length', sessions.length);

        sessions.forEach(session => {

          cy.contains(
            `${sessionCardSelector} mat-card-title`,
            session.name
          ).should('be.visible');

        });

      });

    });

    it('should display the session descriptions', () => {

      cy.fixture<Session[]>('sessions').then(sessions => {

        sessions.forEach(session => {

          cy.contains(
            `${sessionCardSelector} mat-card-content`,
            session.description
          ).should('be.visible');

        });

      });

    });

    it('should display an image for each session', () => {

      cy.get(`${sessionCardSelector} img`)
        .should('have.length', 2)
        .each(image => {

          cy.wrap(image)
            .should('be.visible')
            .and('have.attr', 'alt', 'Yoga session')
            .and('have.attr', 'src', 'assets/sessions.png');

        });

    });

  });

  describe('Empty sessions list', () => {

    it('should display an empty list message', () => {

      openSessionsPage(false, true);

      cy.get(sessionCardSelector)
        .should('not.exist');

      cy.contains('No sessions available.')
        .should('be.visible');

    });

  });

  describe('Administrator permissions', () => {

    beforeEach(() => {
      openSessionsPage(true);
    });

    it('should display the create button for an admin', () => {

      cy.contains('button', 'Create')
        .should('be.visible')
        .and('be.enabled');

    });

    it('should display an edit button for each session', () => {

      cy.get(sessionCardSelector).each(card => {

        cy.wrap(card)
          .contains('button', 'Edit')
          .should('be.visible')
          .and('be.enabled');

      });

    });

    it('should display a detail button for each session', () => {

      cy.get(sessionCardSelector).each(card => {

        cy.wrap(card)
          .contains('button', 'Detail')
          .should('be.visible')
          .and('be.enabled');

      });

    });

  });

  describe('Regular user permissions', () => {

    beforeEach(() => {
      openSessionsPage();
    });

    it('should hide the create button for a regular user', () => {

      cy.contains('button', 'Create')
        .should('not.exist');

    });

    it('should hide edit buttons for a regular user', () => {

      cy.contains('button', 'Edit')
        .should('not.exist');

    });

    it('should display a detail button for each session', () => {

      cy.get(sessionCardSelector).each(card => {

        cy.wrap(card)
          .contains('button', 'Detail')
          .should('be.visible')
          .and('be.enabled');

      });

    });

  });

  describe('Authenticated API requests', () => {

    it('should send the JWT when retrieving sessions', () => {

      cy.fixture<SessionInformation>('user').then(user => {

        cy.intercept('POST', '/api/auth/login', {
          statusCode: 200,
          body: user
        }).as('login');

        cy.intercept('GET', '/api/session', {
          statusCode: 200,
          fixture: 'sessions.json'
        }).as('sessions');

        cy.login(user.username, password);

        cy.wait('@login');

        cy.wait('@sessions').then(({ request, response }) => {

          expect(request.method).to.equal('GET');

          expect(request.headers['authorization'])
            .to.equal(`Bearer ${user.token}`);

          expect(response?.statusCode).to.equal(200);

        });

      });

    });

  });

});
