describe('Giftcard functionaliteit na registratie', () => {
  const email = `test${Date.now()}@test.com`;
  const password = 'Test1234';

  it('Registreert, voegt product toe, past giftcard toe', () => {
    cy.visit('http://localhost:4200/register');

    cy.get('input[formControlName=email]').type(email);
    cy.get('input[formControlName=password]').type(password);
    cy.get('input[formControlName=password_confirmation]').type(password);
    cy.get('button[type=submit]').click();

    cy.contains('Products').click(); 


    cy.contains("Rolex Submariner").click();
    cy.contains("Add to cart").click();

    cy.contains('Shoppingcart').click();
    
    cy.get('[data-cy=cart-item]', { timeout: 10000 }).should('have.length.at.least', 1);

    cy.get('[data-cy=giftcard-input]').clear().type('VALIDCODE123');
    cy.get('[data-cy=giftcard-apply-btn]').click();

    cy.get('[data-cy=applied-giftcard-section]', { timeout: 10000 }).should('be.visible');
    cy.get('[data-cy=applied-giftcard-section]').contains('€').should('exist');
  });
});
