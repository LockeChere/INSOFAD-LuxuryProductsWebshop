describe('Giftcard aankoop en inzien na bestelling', () => {
  const email = `test${Date.now()}@test.com`;
  const password = 'Test1234';

  it('Registreert, koopt giftcard, plaatst bestelling en ziet giftcardcode', () => {
    // Stap 1: Registreer
    cy.visit('http://localhost:4200/register');

    cy.get('input[formControlName=email]').type(email);
    cy.get('input[formControlName=password]').type(password);
    cy.get('input[formControlName=password_confirmation]').type(password);
    cy.get('button[type=submit]').click();


    cy.contains('Products').click();


    cy.get('[data-cy=product-add-to-cart-btn]').last().click();


    cy.contains('Shoppingcart').click();


    cy.get('[data-cy=cart-item]', { timeout: 10000 }).should('have.length.at.least', 1);


    cy.get('[data-cy=checkout-btn]').click();


    cy.get('input[formControlName=street]').type('Teststraat 1');
    cy.get('input[formControlName=city]').type('Amsterdam');
    cy.get('input[formControlName=zip_code]').type('1000AA');


    cy.get('[data-cy=place-order-btn]').click();


    cy.url({ timeout: 10000 }).should('include', '/user');

    cy.get('[data-cy=purchased-giftcard-code]', { timeout: 10000 })
      .should('be.visible')
      .and('have.length.at.least', 1)
      .first()
      .invoke('text')
      .should('match', /^[A-Z0-9]{6,}$/); // bijv. 'ABC123'
  });
});
