describe('register test', () => {
  it('register and see products', () => {
    let email = 'test' + Date.now() + '@test.com';
    let password = 'Test123!';

    cy.fixture('register.json').then((data) => {
      cy.intercept('POST', 'http://localhost:8080/api/auth/register', {
        statusCode: 201,
        body: {
          ...data.user,
          email: email
        }
      }).as('register');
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

    cy.visit('/register');

    cy.get('input[type="email"]').type(email);
    cy.get('input[type="password"]').eq(0).should('not.be.disabled').type(password);
    cy.get('input[type="password"]').eq(1).should('not.be.disabled').type(password);

    cy.get('button[type="submit"]').click();

    cy.wait('@register');
    cy.url().should('include', '/products');
  });
}); 