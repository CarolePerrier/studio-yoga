import type { Session } from '../../src/app/core/models/session.interface';
import type { Teacher } from '../../src/app/core/models/teacher.interface';
import type { SessionInformation } from '../../src/app/core/models/sessionInformation.interface';

describe('Session detail', () => {

    const password = 'TestPassword123!';

    let sessions: Session[];
    let teachers: Teacher[];
    let currentSession: Session;

    beforeEach(() => {

        cy.fixture<Session[]>('sessions').then(data => {
            sessions = data;
        });

        cy.fixture<Teacher[]>('teachers').then(data => {
            teachers = data;
        });

    });

    function openSessionsPage(admin = false): void {

        const profile = admin ? 'admin' : 'user';

        cy.intercept('POST', '/api/auth/login', {
            statusCode: 200,
            fixture: `${profile}.json`
        }).as('login');

        cy.intercept('GET', '/api/session', {
            statusCode: 200,
            fixture: 'sessions.json'
        }).as('sessions');

        cy.fixture<SessionInformation>(profile).then(user => {
            cy.login(user.username, password);
        });

        cy.wait('@login');
        cy.wait('@sessions');

        cy.location('pathname')
            .should('eq', '/sessions');

    }

    function openDetail(
        admin = false,
        sessionId = 1,
        teacherError = false
    ): void {

        openSessionsPage(admin);

        cy.then(() => {

            const session = sessions.find(
                item => item.id === sessionId
            );

            if (!session) {
                throw new Error('Missing session fixture');
            }

            currentSession = {
                ...session,
                users: [...session.users]
            };

            const teacher = teachers.find(
                item => item.id === currentSession.teacher_id
            );

            if (!teacher) {
                throw new Error('Missing teacher fixture');
            }

            cy.intercept(
                'GET',
                `/api/session/${sessionId}`,
                request => {

                    request.reply({
                        statusCode: 200,
                        body: currentSession
                    });

                }
            ).as('sessionDetail');

            cy.intercept(
                'GET',
                `/api/teacher/${teacher.id}`,
                teacherError
                    ? {
                        statusCode: 404,
                        body: { message: 'Teacher not found' }
                    }
                    : {
                        statusCode: 200,
                        body: teacher
                    }
            ).as('teacherDetail');

            cy.contains('.item', currentSession.name)
                .contains('button', 'Detail')
                .click();

        });

        cy.wait('@sessionDetail');
        cy.wait('@teacherDetail');

        cy.location('pathname')
            .should('eq', `/sessions/detail/${sessionId}`);

    }

    function actionButton(label: string) {

        return cy.contains(
            'button span.ml1',
            new RegExp(`^${label}$`)
        ).closest('button');

    }

    function expectActionAbsent(label: string): void {
        cy.contains(
            'button span.ml1',
            new RegExp(`^${label}$`)
        ).should('not.exist');
    }

    function expectMessage(message: string): void {

        cy.contains('mat-snack-bar-container', message)
            .should('be.visible');

    }

    describe('Session information and navigation', () => {

        beforeEach(() => {
            openDetail();
        });

        it('should display the session name and description', () => {

            cy.get('h1')
                .should('have.text', 'Morning Yoga');

            cy.get('.description')
                .should('contain.text', 'Relaxing morning session');

        });

        it('should display the teacher information', () => {

            cy.get('mat-card-subtitle')
                .should('contain.text', 'Sophie')
                .and('contain.text', 'MARTIN');

        });

        it('should display the session image and attendees count', () => {

            cy.get('img[alt="Yoga session"]')
                .should('be.visible')
                .and('have.attr', 'src', 'assets/sessions.png');

            cy.get('.session-info')
                .should('contain.text', '0 attendees');

        });

        it('should display the session dates', () => {

            cy.get('.session-info')
                .should('contain.text', 'January 15, 2027');

            cy.get('.created')
                .should('contain.text', 'December 1, 2026');

            cy.get('.updated')
                .should('contain.text', 'December 15, 2026');

        });

        it('should navigate back to the sessions list', () => {

            cy.get('button[aria-label="Go back"]')
                .click();

            cy.location('pathname')
                .should('eq', '/sessions');

            cy.contains('mat-card-title', 'Sessions available')
                .should('be.visible');

        });

    });

    describe('Role-based permissions', () => {

        it('should display only the delete action for an admin', () => {

            openDetail(true);

            actionButton('Delete')
                .should('be.visible');

            expectActionAbsent('Participate');

            expectActionAbsent('Do not participate');

        });

        it('should allow a regular user to participate', () => {

            openDetail();

            actionButton('Participate')
                .should('be.visible');

            expectActionAbsent('Delete');

            expectActionAbsent('Do not participate');

        });

        it('should allow an existing participant to cancel', () => {

            openDetail(false, 2);

            actionButton('Do not participate')
                .should('be.visible');

            expectActionAbsent('Participate');

            expectActionAbsent('Delete');

            cy.get('.session-info')
                .should('contain.text', '1 attendees');

        });

    });

    describe('Session participation', () => {

        it('should participate and refresh the session details', () => {

            openDetail();

            cy.intercept(
                'POST',
                '/api/session/1/participate/2',
                request => {

                    currentSession = {
                        ...currentSession,
                        users: [...currentSession.users, 2]
                    };

                    request.reply({
                        statusCode: 200,
                        body: null
                    });

                }
            ).as('participate');

            actionButton('Participate').click();

            cy.wait('@participate').then(({ request }) => {

                expect(request.method).to.equal('POST');

                expect(request.headers['authorization'])
                    .to.equal('Bearer mock-user-jwt-token');

            });

            cy.wait('@sessionDetail');
            cy.wait('@teacherDetail');

            actionButton('Do not participate')
                .should('be.visible');

            expectActionAbsent('Participate');

            cy.get('.session-info')
                .should('contain.text', '1 attendees');

        });

        it('should display an error when participation fails', () => {

            openDetail();

            cy.intercept(
                'POST',
                '/api/session/1/participate/2',
                {
                    statusCode: 400,
                    body: { message: 'Participation failed' }
                }
            ).as('participate');

            actionButton('Participate').click();

            cy.wait('@participate');

            expectMessage('Unable to participate in the session.');

            actionButton('Participate')
                .should('be.visible');

            cy.get('.session-info')
                .should('contain.text', '0 attendees');

        });

        it('should cancel participation and refresh the details', () => {

            openDetail(false, 2);

            cy.intercept(
                'DELETE',
                '/api/session/2/participate/2',
                request => {

                    currentSession = {
                        ...currentSession,
                        users: currentSession.users.filter(
                            id => id !== 2
                        )
                    };

                    request.reply({
                        statusCode: 200,
                        body: null
                    });

                }
            ).as('unParticipate');

            actionButton('Do not participate').click();

            cy.wait('@unParticipate');

            cy.wait('@sessionDetail');
            cy.wait('@teacherDetail');

            actionButton('Participate')
                .should('be.visible');

            expectActionAbsent('Do not participate');

            cy.get('.session-info')
                .should('contain.text', '0 attendees');

        });

        it('should display an error when cancellation fails', () => {

            openDetail(false, 2);

            cy.intercept(
                'DELETE',
                '/api/session/2/participate/2',
                {
                    statusCode: 400,
                    body: { message: 'Cancellation failed' }
                }
            ).as('unParticipate');

            actionButton('Do not participate').click();

            cy.wait('@unParticipate');

            expectMessage('Unable to cancel participation.');

            actionButton('Do not participate')
                .should('be.visible');

            cy.get('.session-info')
                .should('contain.text', '1 attendees');

        });

    });

    describe('Session deletion', () => {

        beforeEach(() => {
            openDetail(true);
        });

        it('should delete a session and return to the list', () => {

            cy.intercept('DELETE', '/api/session/1', {
                statusCode: 200,
                body: null
            }).as('deleteSession');

            cy.then(() => {

                cy.intercept('GET', '/api/session', {
                    statusCode: 200,
                    body: sessions.filter(session => session.id !== 1)
                }).as('updatedSessions');

            });

            actionButton('Delete').click();

            cy.wait('@deleteSession');
            cy.wait('@updatedSessions');

            cy.location('pathname')
                .should('eq', '/sessions');

            expectMessage('Session deleted !');

            cy.get('.item')
                .should('have.length', 1);

            cy.contains('.item', 'Morning Yoga')
                .should('not.exist');

            cy.contains('.item', 'Evening Yoga')
                .should('be.visible');

        });

        it('should display an error when deletion fails', () => {

            cy.intercept('DELETE', '/api/session/1', {
                statusCode: 403,
                body: { message: 'Forbidden' }
            }).as('deleteSession');

            actionButton('Delete').click();

            cy.wait('@deleteSession');

            expectMessage('Unable to delete the session.');

            cy.location('pathname')
                .should('eq', '/sessions/detail/1');

            actionButton('Delete')
                .should('be.visible');

        });

    });

    describe('Session loading errors', () => {

        it('should display an error when teacher retrieval fails', () => {

            openDetail(false, 1, true);

            expectMessage('Unable to load session details.');

            cy.get('h1')
                .should('have.text', 'Morning Yoga');

            cy.get('mat-card-subtitle')
                .should('not.exist');

        });

    });

});
