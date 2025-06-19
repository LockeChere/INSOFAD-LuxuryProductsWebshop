describe('Admin test', () => {
  beforeEach(() => {
    const token = 'eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxIiwicm9sZSI6IlJPTEVfQURNSU4iLCJleHAiOjE5MDAwMDAwMDB9.4Adcj3UFYzPUVaVF43Fm5S4IfqVJzPUVaVF43Fm5S4I';
    
    cy.window().then((win) => {
      win.localStorage.setItem('authToken', token);
      win.localStorage.setItem('role', 'ROLE_ADMIN');
    });
  });

  it('admin can view users', () => {
    cy.fixture('customers.json').then((data) => {
      cy.intercept('GET', 'http://localhost:8080/api/admin/users', {
        statusCode: 200,
        body: data.customers
      }).as('getUsers');
    });

    cy.visit('/admin');
    cy.get('.admin-nav').contains('Manage Users').click();
    cy.wait('@getUsers');

    cy.get('.users-list').should('be.visible');
    cy.get('table tbody tr').should('have.length.at.least', 1);
  });
}); 