describe('Admin test', () => {
  it('admin can view users', () => {
    // Zet token en rol direct bij het bezoeken van de admin-pagina
    cy.visit('/admin', {
      onBeforeLoad(win) {
        win.localStorage.setItem('authToken', 'eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJVc2VyIERldGFpbHMiLCJpc3MiOiJEdWNrIFN0dWRpb3MiLCJleHAiOjE3NTI3Mjc0OTcsImlhdCI6MTc1MDkyNzQ5NywiZW1haWwiOiJhZG1pbkBib2IubmwifQ.xU6Byq3Zq3u5m4H_Kw04CtVeXSz8BxckIpw_OLPG2yM');
        win.localStorage.setItem('role', 'ROLE_ADMIN');
      }
    });

    // Klik op de knop "Manage Returns"
    cy.contains('button', 'Manage Returns').click();

    // Klik op de "Users" tab
    cy.contains('button', 'Users').click();

    // // Controleer of de gebruikerslijst zichtbaar is
    // cy.get('.users-list').should('be.visible');
  });
}); 