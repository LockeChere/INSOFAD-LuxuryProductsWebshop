describe('Admin test', () => {
  it('admin can view orders', () => {
    cy.visit('/admin', {
      onBeforeLoad(win) {
        win.localStorage.setItem('authToken', 'eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJVc2VyIERldGFpbHMiLCJpc3MiOiJEdWNrIFN0dWRpb3MiLCJleHAiOjE3NTI3Mjc0OTcsImlhdCI6MTc1MDkyNzQ5NywiZW1haWwiOiJhZG1pbkBib2IubmwifQ.xU6Byq3Zq3u5m4H_Kw04CtVeXSz8BxckIpw_OLPG2yM');
        win.localStorage.setItem('role', 'ROLE_ADMIN');
      }
    });

    // Klik op de knop "Manage Returns"
    cy.contains('button', 'Manage Returns').click();

    // Klik op de "Orders" tab
    cy.contains('button', 'Orders').click();

    // Controleer of de orders-lijst zichtbaar is
    cy.get('.orders-list').should('be.visible');
  });
}); 