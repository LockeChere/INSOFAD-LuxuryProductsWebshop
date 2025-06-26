import { UserData, Product, ProductData, OrderItem, OrderResponse } from '../support/interfaces';

describe('Order and Return Test', () => {
  
  let userData: UserData;
  let productData: ProductData;
  let orderData: any;
  
  before(() => {
    cy.fixture('user.json').then((data) => {
      userData = data;
    });
    cy.fixture('products.json').then((data) => {
      productData = data;
    });
    cy.fixture('order-response.json').then((data) => {
      orderData = data;
    }).then(() => {
      setupMockResponses();
    });
  });

  it('should login, place an order, and request a return', () => {
  
    cy.visit('/login');

    performLogin();

    addProductToCartAndCheckout();

    fillShippingDetailsAndPlaceOrder();

    requestReturn();

    verifyReturnStatus();
  });

  
  function setupMockResponses() {
    // Mock login response
    cy.intercept('POST', 'http://localhost:8080/api/auth/login', {
      statusCode: 200,
      body: {
        userId: userData.userId,
        email: userData.email,
        token: 'eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIyIiwicm9sZSI6IlJPTEVfVVNFUiIsImlhdCI6MTUxNjIzOTAyMn0.abc123',
        role: userData.role
      }
    }).as('login');

    cy.intercept('GET', `http://localhost:8080/api/users/${userData.userId}`, {
      statusCode: 200,
      body: {
        id: userData.userId,
        email: userData.email,
        role: userData.role
      }
    }).as('getUserDetails');

    cy.intercept('GET', 'http://localhost:8080/api/products', {
      statusCode: 200,
      body: productData.products
    }).as('getProducts');

    cy.intercept('GET', 'http://localhost:8080/api/categories', {
      statusCode: 200,
      body: []
    }).as('getCategories');

    let hasReturned = false;

    cy.intercept('GET', 'http://localhost:8080/api/orders/2', (req) => {
      const orderResponse: OrderResponse = {
        ...orderData.order,
        orderDate: new Date().toISOString()
      };

      if (hasReturned) {
        orderResponse.returnStatus = 'PENDING';
      }

      req.reply({
        statusCode: 200,
        body: [orderResponse]
      });
    }).as('getUserOrders');

    cy.intercept('POST', 'http://localhost:8080/api/orders/create', {
      statusCode: 201,
      body: {
        ...orderData.order,
        orderDate: new Date().toISOString()
      }
    }).as('createOrder');

    // Mock return request
    cy.intercept('POST', 'http://localhost:8080/api/orders/1/return', (req) => {
      hasReturned = true;  // Set flag when return is completed
      req.reply({
        statusCode: 201,
        body: orderData.returnResponse
      });
    }).as('createReturn');

    // Mock return reasons
    cy.intercept('GET', 'http://localhost:8080/api/orders/return-reasons', {
      statusCode: 200,
      body: [
        { value: 'SIZE_NOT_FITTING', label: 'Wrong size' },
        { value: 'DAMAGED_ON_ARRIVAL', label: 'Damaged on arrival' },
        { value: 'QUALITY_ISSUE', label: 'Not satisfied' },
        { value: 'NOT_AS_DESCRIBED', label: 'Differs from description' },
        { value: 'WRONG_ITEM', label: 'Wrong delivery' },
        { value: 'COLOR_NOT_MATCHING', label: 'Wrong color' },
        { value: 'DEFECTIVE_PRODUCT', label: 'Damaged packaging' },
        { value: 'OTHER', label: 'Other' }
      ]
    }).as('getReturnReasons');
  }

  // Helper function to perform login
  function performLogin() {
    // Wait for login form and fill in credentials
    cy.get('form').should('exist');
    
    // Type email
    cy.get('input[formControlName="email"]')
      .should('be.enabled')
      .type(userData.email);
    
    // Type password
    cy.get('input[formControlName="password"]')
      .should('be.enabled')
      .type('User123!');

    // Click login button
    cy.get('button[type="submit"]')
      .should('be.enabled')
      .click();

    // Wait for login and user details to complete
    cy.wait('@login');
    cy.wait('@getUserDetails');

    // Check if we're on the products page
    cy.url().should('include', '/products');
    cy.wait('@getProducts');
  }

  // Helper function to add product to cart and go to checkout
  function addProductToCartAndCheckout() {
    // Click buy button on first product
    cy.get('.product').first().within(() => {
      cy.get('button').contains('Buy').click();
    });

    // Go to cart and start checkout
    cy.get('a').contains('Cart').click();
    cy.url().should('include', '/cart');
    cy.get('button').contains('Checkout').click();
  }

  // Helper function to fill shipping details and place order
  function fillShippingDetailsAndPlaceOrder() {
    // Wait for shipping form and fill in details
    cy.get('form').should('exist');
    
    // Fill in street
    const address = orderData.order.shippingAddress.split(' ');
    const street = address.slice(0, -3).join(' ');
    
    // Fill in city
    const city = address[address.length - 3];
    
    // Fill in zip code
    const zipCode = address.slice(-2).join(' ');

    cy.get('input[formControlName="street"]')
      .should('be.visible')
      .should('be.enabled')
      .type(street);
    
    cy.get('input[formControlName="city"]')
      .should('be.visible')
      .should('be.enabled')
      .type(city);
    
    cy.get('input[formControlName="zip_code"]')
      .should('be.visible')
      .should('be.enabled')
      .type(zipCode);

    // Submit order
    cy.get('button[type="submit"]').click();
    cy.wait('@createOrder');

    // Check if we're on the user page
    cy.url().should('include', '/user/2');
    cy.wait('@getUserOrders');
  }

  // Helper function to request return
  function requestReturn() {
    // Click return button
    cy.get('.return-button').should('be.visible').first().click();
    cy.url().should('include', '/user/2/return/1');

    // Fill in return form
    cy.get('form').should('exist');
    cy.get('select[formControlName="reason"]').select('QUALITY_ISSUE');

    cy.get('textarea[formControlName="additionalInfo"]')
      .should('be.visible')
      .should('be.enabled')
      .type('Product voldoet niet aan verwachtingen');

    // Submit return request
    cy.get('button[type="submit"]')
      .should('be.visible')
      .should('be.enabled')
      .click();

    // Wait for return request to complete
    cy.wait('@createReturn');
    cy.url().should('include', '/user/2');
    cy.wait('@getUserOrders');
  }

  // Helper function to verify return status
  function verifyReturnStatus() {
    // Check if return status is visible and return button is gone
    cy.get('.order-item', { timeout: 10000 }).should('exist').within(() => {
      // Check return status
      cy.get('.return-status', { timeout: 10000 })
        .should('exist')
        .and('be.visible')
        .and('have.class', 'pending')
        .and('have.text', ' Return Pending ');

      // Verify return button is gone
      cy.get('.return-button').should('not.exist');
    });
  }
}); 