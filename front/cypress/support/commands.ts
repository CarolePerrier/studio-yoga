declare global {
  namespace Cypress {
    interface Chainable {
      login(email: string, password: string): Chainable<void>;
    }
  }
}

Cypress.Commands.add('login', (email: string, password: string) => {
  cy.visit('/login');

  cy.get('#login-email')
    .should('be.visible')
    .type(email);

  cy.get('#login-password')
    .should('be.visible')
    .type(password, { log: false });

  cy.get('button[type="submit"]')
    .should('be.enabled')
    .click();
});

export {};
