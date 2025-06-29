describe('admin login test', () => {
  it('login as admin and go to admin panel', () => {
    cy.fixture('adminacc.json').then((data) => {
      cy.intercept('POST', 'http://localhost:8080/api/auth/login', (req) => {
        const token = 'eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwicm9sZSI6IlJPTEVfQURNSU4iLCJpYXQiOjE1MTYyMzkwMjJ9.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c';
        req.reply({
          statusCode: 200,
          body: {
            id: data.userId,
            email: data.email,
            token: token,
            role: 'ROLE_ADMIN'
          }
        });
      }).as('login');
    });

    cy.fixture('products.json').then((data) => {
      cy.intercept('GET', 'http://localhost:8080/api/products', {
        statusCode: 200,
        body: data.products
      }).as('getProducts');
    });

    cy.intercept('GET', 'http://localhost:8080/api/categories', {
      statusCode: 200,
      body: []
    }).as('getCategories');

    cy.visit('/login');

    cy.get('input[formControlName="email"]').type('admin@test.com');
    cy.get('input[formControlName="password"]').type('Robbertbob1!');

    cy.get('button[type="submit"]').click();

    cy.wait('@login').then((interception) => {
      if (interception.response) {
        expect(interception.response.statusCode).to.equal(200);
        expect(interception.response.body.role).to.equal('ROLE_ADMIN');
      }
    });

    cy.window().should((win) => {
      const token = win.localStorage.getItem('authToken');
      const role = win.localStorage.getItem('role');
      expect(token).to.not.be.null;
      expect(role).to.equal('ROLE_ADMIN');
    });

    cy.visit('/admin');
    cy.url().should('include', '/admin');

    // Click on the products tab
    // cy.contains('a', 'Manage Products').click();
    // cy.url().should('include', '/admin/products');

    // // Wait for products to load and check the table
    // cy.wait('@getProducts');
    // cy.get('.products-list').should('be.visible');
    // cy.get('.products-list table tbody tr').should('have.length', 3);
  });
}); 