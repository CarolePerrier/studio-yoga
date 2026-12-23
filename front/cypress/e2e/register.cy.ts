import type { RegisterRequest } from '../../src/app/core/models/registerRequest.interface';

describe('Register', () => {

  const registerRequest: RegisterRequest = {
    email: 'alice@example.com',
    firstName: 'Alice',
    lastName: 'Martin',
    password: 'TestPassword123!'
  };

  const firstNameSelector = '#register-first-name';
  const lastNameSelector = '#register-last-name';
  const emailSelector = '#register-email';
  const passwordSelector = '#register-password';
  const submitSelector = 'button[type="submit"]';
  const errorSelector = '[role="alert"]';

  function fillRegistrationForm(
    data: RegisterRequest = registerRequest
  ): void {

    if (data.firstName) {
      cy.get(firstNameSelector).type(data.firstName);
    }

    if (data.lastName) {
      cy.get(lastNameSelector).type(data.lastName);
    }

    if (data.email) {
      cy.get(emailSelector).type(data.email);
    }

    if (data.password) {
      cy.get(passwordSelector)
        .type(data.password, { log: false });
    }
  }

  function mockSuccessfulRegistration(): void {
    cy.intercept('POST', '/api/auth/register', {
      statusCode: 200,
      body: {
        message: 'User registered successfully'
      }
    }).as('register');
  }

  function mockFailedRegistration(): void {
    cy.intercept('POST', '/api/auth/register', {
      statusCode: 400,
      body: {
        message: 'Email already registered'
      }
    }).as('failedRegister');
  }

  beforeEach(() => {
    cy.visit('/register');
  });

  describe('Registration form', () => {

    it('should display the registration form', () => {

      cy.contains('mat-card-title', 'Register')
        .should('be.visible');

      cy.get('.register-form')
        .should('be.visible');

      cy.get(firstNameSelector)
        .should('be.visible');

      cy.get(lastNameSelector)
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

    const invalidCases: {
      description: string;
      overrides: Partial<RegisterRequest>;
    }[] = [
      {
        description: 'should require a first name',
        overrides: { firstName: '' }
      },
      {
        description: 'should require a last name',
        overrides: { lastName: '' }
      },
      {
        description: 'should require an email',
        overrides: { email: '' }
      },
      {
        description: 'should require a password',
        overrides: { password: '' }
      },
      {
        description: 'should reject an invalid email',
        overrides: { email: 'invalid-email' }
      },
      {
        description: 'should reject an email longer than 50 characters',
        overrides: {
          email: `${'a'.repeat(45)}@example.com`
        }
      },
      {
        description: 'should reject a first name shorter than 3 characters',
        overrides: { firstName: 'Al' }
      },
      {
        description: 'should reject a last name shorter than 3 characters',
        overrides: { lastName: 'Ma' }
      },
      {
        description: 'should reject a first name longer than 20 characters',
        overrides: { firstName: 'a'.repeat(21) }
      },
      {
        description: 'should reject a last name longer than 20 characters',
        overrides: { lastName: 'b'.repeat(21) }
      },
      {
        description: 'should reject a whitespace-only first name',
        overrides: { firstName: '   ' }
      },
      {
        description: 'should reject a whitespace-only last name',
        overrides: { lastName: '   ' }
      },
      {
        description: 'should reject a password shorter than 6 characters',
        overrides: { password: '12345' }
      },
      {
        description: 'should reject a password longer than 40 characters',
        overrides: { password: 'a'.repeat(41) }
      },
      {
        description: 'should reject a whitespace-only password',
        overrides: { password: '      ' }
      }
    ];

    invalidCases.forEach(({ description, overrides }) => {

      it(description, () => {

        fillRegistrationForm({
          ...registerRequest,
          ...overrides
        });

        cy.get(submitSelector)
          .should('be.disabled');

      });

    });

    it('should enable submission when the form is valid', () => {

      fillRegistrationForm();

      cy.get(submitSelector)
        .should('be.enabled');

    });

  });

  describe('Registration', () => {

    it('should register a user and redirect to login', () => {

      // Arrange
      mockSuccessfulRegistration();

      // Act
      fillRegistrationForm();

      cy.get(submitSelector)
        .should('be.enabled')
        .click();

      // Assert
      cy.wait('@register').then(({ request, response }) => {
        expect(request.body).to.deep.equal(registerRequest);
        expect(response?.statusCode).to.equal(200);
      });

      cy.location('pathname')
        .should('eq', '/login');

      cy.get('#login-email')
        .should('be.visible');

    });

    it('should display an error when the email is already registered', () => {

      // Arrange
      mockFailedRegistration();

      // Act
      fillRegistrationForm();

      cy.get(submitSelector)
        .should('be.enabled')
        .click();

      // Assert
      cy.wait('@failedRegister').then(({ response }) => {
        expect(response?.statusCode).to.equal(400);
      });

      cy.get(errorSelector)
        .should('be.visible')
        .and('contain.text', 'An error occurred');

      cy.location('pathname')
        .should('eq', '/register');

    });

    it('should allow a successful registration after a failed attempt', () => {

      // Arrange
      mockFailedRegistration();

      // Act - First attempt
      fillRegistrationForm();

      cy.get(submitSelector).click();

      cy.wait('@failedRegister');

      cy.get(errorSelector)
        .should('be.visible');

      // Arrange - Second attempt
      mockSuccessfulRegistration();

      const updatedRequest: RegisterRequest = {
        ...registerRequest,
        email: 'new-alice@example.com'
      };

      // Act - Correct the email
      cy.get(emailSelector)
        .clear()
        .type(updatedRequest.email);

      cy.get(submitSelector)
        .should('be.enabled')
        .click();

      // Assert
      cy.wait('@register').then(({ request, response }) => {
        expect(request.body).to.deep.equal(updatedRequest);
        expect(response?.statusCode).to.equal(200);
      });

      cy.location('pathname')
        .should('eq', '/login');

      cy.get(errorSelector)
        .should('not.exist');

    });

  });

});
