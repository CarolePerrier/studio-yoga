import type { Session } from '../../src/app/core/models/session.interface';
import type { Teacher } from '../../src/app/core/models/teacher.interface';
import type { SessionInformation } from '../../src/app/core/models/sessionInformation.interface';

describe('Session form', () => {

  const password = 'TestPassword123!';

  const sessionRequest = {
    name: 'New Yoga Session',
    date: '2027-01-15',
    teacher_id: 1,
    description: 'A relaxing yoga session'
  };

  let sessions: Session[];
  let teachers: Teacher[];

  beforeEach(() => {

    cy.fixture<Session[]>('sessions').then(data => {
      sessions = data;
    });

    cy.fixture<Teacher[]>('teachers').then(data => {
      teachers = data;
    });

  });

  // ==========================================
  // Reusable helpers
  // ==========================================

  function openSessionsPage(admin = true): void {

    const profile = admin ? 'admin' : 'user';

    cy.intercept('POST', '/api/auth/login', {
      statusCode: 200,
      fixture: `${profile}.json`
    }).as('login');

    cy.intercept('GET', '/api/session', {
      statusCode: 200,
      fixture: 'sessions.json'
    }).as('sessions');

    cy.intercept('GET', '/api/teacher', {
      statusCode: 200,
      fixture: 'teachers.json'
    }).as('teachers');

    cy.fixture<SessionInformation>(profile).then(user => {
      cy.login(user.username, password);
    });

    cy.wait('@login');
    cy.wait('@sessions');

    cy.location('pathname')
      .should('eq', '/sessions');

  }

  function openCreateForm(): void {

    openSessionsPage();

    cy.contains('button', 'Create')
      .should('be.visible')
      .click();

    cy.location('pathname')
      .should('eq', '/sessions/create');

    cy.wait('@teachers');

    cy.contains('h1', 'Create session')
      .should('be.visible');

  }

  function openUpdateForm(loadError = false): void {

    openSessionsPage();

    cy.then(() => {

      cy.intercept('GET', '/api/session/1',
        loadError
          ? {
              statusCode: 404,
              body: {
                message: 'Session not found'
              }
            }
          : {
              statusCode: 200,
              body: sessions.find(session => session.id === 1)
            }
      ).as('sessionDetail');

    });

    cy.get('.item')
      .first()
      .contains('button', 'Edit')
      .click();

    cy.wait('@sessionDetail');

    if (!loadError) {

      cy.location('pathname')
        .should('eq', '/sessions/update/1');

      cy.wait('@teachers');

      cy.contains('h1', 'Update session')
        .should('be.visible');

    }

  }

  function saveButton() {
    return cy.get('button[type="submit"]');
  }

  function selectTeacher(teacherId = 1): void {

    cy.then(() => {

      const teacher = teachers.find(
        item => item.id === teacherId
      );

      if (!teacher) {
        throw new Error('Missing teacher fixture');
      }

      cy.get('mat-select[formControlName="teacher_id"]')
        .click();

      cy.contains(
        'mat-option',
        `${teacher.firstName} ${teacher.lastName}`
      ).click();

    });

  }

  function fillForm(): void {

    cy.get('#session-name')
      .clear()
      .type(sessionRequest.name);

    cy.get('#session-date')
      .clear()
      .type(sessionRequest.date);

    selectTeacher(sessionRequest.teacher_id);

    cy.get('#session-description')
      .clear()
      .type(sessionRequest.description);

  }

  function expectError(message: string): void {

    cy.contains('mat-error', message)
      .should('be.visible');

  }

  // ==========================================
  // Creation form display
  // ==========================================

  describe('Creation form display', () => {

    it('should display the creation form', () => {

      openCreateForm();

      cy.get('#session-name')
        .should('be.visible')
        .and('have.value', '');

      cy.get('#session-date')
        .should('be.visible')
        .and('have.value', '');

      cy.get('mat-select[formControlName="teacher_id"]')
        .should('be.visible');

      cy.get('#session-description')
        .should('be.visible')
        .and('have.value', '');

      saveButton()
        .should('contain.text', 'Save');

    });

    it('should disable submission when the form is empty', () => {

      openCreateForm();

      saveButton()
        .should('be.disabled');

    });

    it('should display the available teachers', () => {

      openCreateForm();

      cy.get('mat-select[formControlName="teacher_id"]')
        .click();

      cy.then(() => {

        cy.get('mat-option')
          .should('have.length', teachers.length);

        teachers.forEach(teacher => {

          cy.contains(
            'mat-option',
            `${teacher.firstName} ${teacher.lastName}`
          ).should('be.visible');

        });

      });

      cy.get('body').type('{esc}');

    });

    it('should return to the sessions list', () => {

      openCreateForm();

      cy.get('button[aria-label="Back to sessions"]')
        .click();

      cy.location('pathname')
        .should('eq', '/sessions');

      cy.contains('Sessions available')
        .should('be.visible');

    });

  });

  // ==========================================
  // Form validation
  // ==========================================

  describe('Form validation', () => {

  const invalidFields = [
    {
      title: 'should require a session name',
      selector: '#session-name',
      value: '',
      message: 'Name is required.'
    },
    {
      title: 'should reject a whitespace-only name',
      selector: '#session-name',
      value: '   ',
      message: 'Name cannot contain only spaces.'
    },
    {
      title: 'should reject a name longer than 50 characters',
      selector: '#session-name',
      value: 'a'.repeat(51),
      message: 'Maximum 50 characters.'
    },
    {
      title: 'should require a session date',
      selector: '#session-date',
      value: '',
      message: 'Date is required.'
    },
    {
      title: 'should require a description',
      selector: '#session-description',
      value: '',
      message: 'Description is required.'
    },
    {
      title: 'should reject a whitespace-only description',
      selector: '#session-description',
      value: '   ',
      message: 'Description cannot contain only spaces.'
    },
    {
      title: 'should reject a description longer than 2500 characters',
      selector: '#session-description',
      value: 'a'.repeat(2501),
      message: 'Maximum 2500 characters.'
    }
  ];

  invalidFields.forEach(({ title, selector, value, message }) => {

    it(title, () => {

      openCreateForm();

      fillForm();

      cy.get(selector)
        .clear();

      if (value.length > 100) {

        cy.get(selector)
          .invoke('val', value)
          .trigger('input');

      } else if (value.length > 0) {

        cy.get(selector)
          .type(value, { delay: 0 });

      }

      cy.get(selector)
        .focus()
        .blur();

      expectError(message);

      saveButton()
        .should('be.disabled');

    });

  });

  it('should require a teacher', () => {

    openCreateForm();

    cy.get('#session-name')
      .type(sessionRequest.name);

    cy.get('#session-date')
      .type(sessionRequest.date);

    cy.get('#session-description')
      .type(sessionRequest.description);

    saveButton()
      .should('be.disabled');

  });

  it('should enable submission when the form is valid', () => {

    openCreateForm();

    fillForm();

    saveButton()
      .should('be.enabled');

  });

});

  // ==========================================
  // Session creation
  // ==========================================

  describe('Session creation', () => {

    it('should create a session and return to the list', () => {

      openCreateForm();

      cy.intercept('POST', '/api/session', {
        statusCode: 200,
        body: {
          id: 3,
          ...sessionRequest,
          users: []
        }
      }).as('createSession');

      fillForm();

      saveButton().click();

      cy.wait('@createSession').then(({ request, response }) => {

        expect(request.body)
          .to.deep.equal(sessionRequest);

        expect(request.headers['authorization'])
          .to.match(/^Bearer .+/);

        expect(response?.statusCode)
          .to.equal(200);

      });

      cy.contains('Session created !')
        .should('be.visible');

      cy.location('pathname')
        .should('eq', '/sessions');

    });

    it('should display an error when creation fails', () => {

      openCreateForm();

      cy.intercept('POST', '/api/session', {
        statusCode: 500,
        body: {
          message: 'Internal Server Error'
        }
      }).as('createSession');

      fillForm();

      saveButton().click();

      cy.wait('@createSession');

      cy.contains('Unable to save the session.')
        .should('be.visible');

      cy.location('pathname')
        .should('eq', '/sessions/create');

      saveButton()
        .should('be.enabled');

    });

    it('should allow a successful creation after a failed attempt', () => {

      openCreateForm();

      cy.intercept('POST', '/api/session', {
        statusCode: 500
      }).as('failedCreation');

      fillForm();

      saveButton().click();

      cy.wait('@failedCreation');

      cy.contains('Unable to save the session.')
        .should('be.visible');

      cy.intercept('POST', '/api/session', {
        statusCode: 200,
        body: {
          id: 3,
          ...sessionRequest,
          users: []
        }
      }).as('successfulCreation');

      saveButton()
        .should('be.enabled')
        .click();

      cy.wait('@successfulCreation');

      cy.contains('Session created !')
        .should('be.visible');

      cy.location('pathname')
        .should('eq', '/sessions');

    });

    it('should disable submission while saving a session', () => {

      openCreateForm();

      let requestCount = 0;

      cy.intercept('POST', '/api/session', request => {

        requestCount++;

        request.reply({
          delay: 1500,
          statusCode: 200,
          body: {
            id: 3,
            ...sessionRequest,
            users: []
          }
        });

      }).as('createSession');

      fillForm();

      saveButton().click();

      saveButton()
        .should('be.disabled')
        .and('contain.text', 'Saving...');

      cy.wait('@createSession');

      cy.location('pathname')
        .should('eq', '/sessions');

      cy.then(() => {
        expect(requestCount).to.equal(1);
      });

    });

  });

  // ==========================================
  // Update form
  // ==========================================

  describe('Session update', () => {

    it('should display the prefilled update form', () => {

      openUpdateForm();

      cy.then(() => {

        const session = sessions.find(
          item => item.id === 1
        );

        if (!session) {
          throw new Error('Missing session fixture');
        }

        cy.get('#session-name')
          .should('have.value', session.name);

        cy.get('#session-date')
          .should('have.value', session.date.slice(0, 10));

        cy.get('#session-description')
          .should('have.value', session.description);

        const teacher = teachers.find(
          item => item.id === session.teacher_id
        );

        if (!teacher) {
          throw new Error('Missing teacher fixture');
        }

        cy.get('mat-select[formControlName="teacher_id"]')
          .should(
            'contain.text',
            `${teacher.firstName} ${teacher.lastName}`
          );

      });

      saveButton()
        .should('be.enabled');

    });

    it('should update a session and return to the list', () => {

      openUpdateForm();

      cy.intercept('PUT', '/api/session/1', {
        statusCode: 200,
        body: {
          id: 1,
          ...sessionRequest,
          users: []
        }
      }).as('updateSession');

      fillForm();

      saveButton().click();

      cy.wait('@updateSession').then(({ request, response }) => {

        expect(request.body)
          .to.deep.equal(sessionRequest);

        expect(request.headers['authorization'])
          .to.match(/^Bearer .+/);

        expect(response?.statusCode)
          .to.equal(200);

      });

      cy.contains('Session updated !')
        .should('be.visible');

      cy.location('pathname')
        .should('eq', '/sessions');

    });

    it('should display an error when updating fails', () => {

      openUpdateForm();

      cy.intercept('PUT', '/api/session/1', {
        statusCode: 500
      }).as('updateSession');

      fillForm();

      saveButton().click();

      cy.wait('@updateSession');

      cy.contains('Unable to save the session.')
        .should('be.visible');

      cy.location('pathname')
        .should('eq', '/sessions/update/1');

      saveButton()
        .should('be.enabled');

    });

    it('should handle an error when loading the session', () => {

      openUpdateForm(true);

      cy.contains('Unable to load the session.')
        .should('be.visible');

      cy.location('pathname')
        .should('eq', '/sessions');

    });

    it('should return to the list without updating', () => {

      openUpdateForm();

      cy.get('button[aria-label="Back to sessions"]')
        .click();

      cy.location('pathname')
        .should('eq', '/sessions');

      cy.contains('Sessions available')
        .should('be.visible');

    });

  });

  // ==========================================
  // Administrator permissions
  // ==========================================

  describe('Administrator permissions', () => {

    it('should hide the create action for a regular user', () => {

      openSessionsPage(false);

      cy.contains('button', 'Create')
        .should('not.exist');

    });

    it('should hide the edit actions for a regular user', () => {

      openSessionsPage(false);

      cy.contains('button', 'Edit')
        .should('not.exist');

    });

  });

});
