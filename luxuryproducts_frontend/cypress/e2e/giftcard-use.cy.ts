describe('Giftcard functionaliteit na registratie', () => {
  const email = `test${Date.now()}@test.com`;
  const password = 'Test1234';

  beforeEach(() => {
    cy.intercept('GET', '/api/products', { fixture: 'products.json' }).as('getProducts');
    cy.intercept('POST', '/api/auth/register', {
      statusCode: 200,
      body: {
        token: 'test-jwt-token',
        user: { id: 1, email: 'test@test.com', role: 'USER' }
      }
    }).as('register');
    cy.intercept('GET', '/api/users/1', { fixture: 'user.json' }).as('getUser');
    cy.intercept('POST', '/api/giftcards/apply', {
      statusCode: 200,
      body: {
        success: true,
        discount: 100,
        message: 'Giftcard applied successfully'
      }
    }).as('applyGiftcard');
    cy.intercept('GET', '/api/auth/*', { statusCode: 200, body: {} }).as('authWildcard');
  });

  it('Registreert, voegt product toe, past giftcard toe', () => {
    cy.visit('http://localhost:4200/register');

    cy.get('input[formControlName=email]').type(email);
    cy.get('input[formControlName=password]').type(password);
    cy.get('input[formControlName=password_confirmation]').type(password);
    cy.get('button[type=submit]').click();

    // Na registratie, wacht op de response en zet tokens in localStorage
    cy.wait('@register');
    cy.window().then((win) => {
      win.localStorage.setItem('authToken', 'test-jwt-token');
      win.localStorage.setItem('loggedInUserId', '1');
      win.localStorage.setItem('role', 'ROLE_USER');
    });

    cy.contains('Products').click(); 

    // Wacht op het laden van de producten
    cy.wait('@getProducts');
    cy.contains("Rolex Submariner").click();
    cy.contains("Add to Cart").click();

    cy.contains('Shopping Cart').click();
    
    cy.get('[data-cy=cart-item]', { timeout: 10000 }).should('have.length.at.least', 1);

    cy.get('[data-cy=giftcard-input]').clear().type('VALIDCODE123');
    cy.get('[data-cy=giftcard-apply-btn]').click();

    // Wacht op de giftcard apply response
    cy.wait('@applyGiftcard');

    cy.get('[data-cy=applied-giftcard-section]', { timeout: 10000 }).should('be.visible');
    cy.get('[data-cy=applied-giftcard-section]').contains('€').should('exist');
  });
});
