describe('Giftcard aankoop en inzien na bestelling', () => {
  const email = `test${Date.now()}@test.com`;
  const password = 'TestTest123!';

  beforeEach(() => {
    cy.intercept('GET', '/api/products', { fixture: 'giftcard.json' }).as('getProducts');
    cy.intercept('POST', '/api/auth/register', {
      statusCode: 200,
      body: {
        token: 'test-jwt-token',
        user: { id: 1, email: 'test@test.com', role: 'USER' }
      }
    }).as('register');
    cy.intercept('GET', '/api/users/1', { fixture: 'user.json' }).as('getUser');
    cy.intercept('GET', '/api/orders/1', { fixture: 'orders.json' }).as('getOrders');
    cy.intercept('POST', '/api/orders/create', {
      statusCode: 201,
      body: { orderId: 1, status: 'CONFIRMED' }
    }).as('createOrder');
    cy.intercept('GET', '/api/auth/*', { statusCode: 200, body: {} }).as('authWildcard');
  });

  it('Registreert, koopt giftcard, plaatst bestelling en ziet giftcardcode', () => {
    // Stap 1: Registreer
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
    cy.visit('/products');
    cy.wait('@getProducts');
    cy.contains('button', 'Buy').should('be.visible').click();

    // Ga naar de winkelwagen
    cy.contains('a', 'Shopping Cart').click();

    // Controleer of de giftcard in de winkelwagen staat
    cy.get('[data-cy=cart-item]').should('contain', 'Cadeaubon €100');

    // Zet tokens opnieuw vlak voor checkout
    cy.window().then((win) => {
      win.localStorage.setItem('authToken', 'test-jwt-token');
      win.localStorage.setItem('loggedInUserId', '1');
      win.localStorage.setItem('role', 'ROLE_USER');
    });

    // Klik op de checkout-knop
    cy.get('[data-cy=checkout-btn]').click();

    // Controleer dat je op de juiste pagina bent en het formulier zichtbaar is
    cy.url({ timeout: 10000 }).should('include', '/order');
    cy.get('form').should('be.visible');

    // Vul adresgegevens in
    cy.get('input[formControlName=street]').type('Teststraat 1');
    cy.get('input[formControlName=city]').type('Amsterdam');
    cy.get('input[formControlName=zip_code]').type('1000AA');

    // Plaats de bestelling
    cy.get('[data-cy=place-order-btn]').click();

    // Controleer dat je wordt doorgestuurd naar de user/account pagina
    cy.url({ timeout: 10000 }).should('include', '/user');

    // Controleer of de gekochte cadeaubon zichtbaar is bij het account
    cy.get('[data-cy=purchased-giftcard-code]', { timeout: 10000 })
      .should('be.visible')
      .and('have.length.at.least', 1)
      .first()
      .invoke('text')
      .should('match', /^[A-Z0-9]{6,}$/); // Bijvoorbeeld: 'ABC123'
  });
});
