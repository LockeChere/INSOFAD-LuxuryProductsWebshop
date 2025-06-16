# Admin Module

This module contains all admin-related functionality for the Luxury Products Holding API.

## Admin Login Credentials

The default admin credentials are stored in the `AdminLogin.java` file:

- **Email**: admin@example.com
- **Password**: admin123

These credentials are automatically seeded into the database when the application starts.

## How to Login as Admin

1. Use the `/auth/login` endpoint with the admin credentials:

```json
{
  "email": "admin@example.com",
  "password": "admin123"
}
```

2. The response will include a JWT token that you can use for authenticated requests.

## Admin Endpoints

### Admin Dashboard

- **URL**: `/admin/dashboard`
- **Method**: GET
- **Auth Required**: Yes (Admin role)
- **Description**: Displays the admin dashboard welcome message

### Admin Login Info

- **URL**: `/admin/login-info`
- **Method**: GET
- **Auth Required**: Yes (Admin role)
- **Description**: Returns the admin login credentials and privileges

## Gift Card Management (Admin Only)

Admins have exclusive access to create and edit gift cards:

### Create Gift Card

- **URL**: `/giftcards/create`
- **Method**: POST
- **Auth Required**: Yes (Admin role)
- **Parameters**:
  - `value`: The value of the gift card (e.g., 50 for €50)
  - `productId` (optional): If provided, associates the gift card with a specific product

### Edit Gift Card

- **URL**: `/giftcards/{id}`
- **Method**: PUT
- **Auth Required**: Yes (Admin role)
- **Parameters**:
  - `value` (optional): The new value of the gift card
  - `used` (optional): Whether the gift card has been used

## Admin Role Assignment

The system automatically assigns the ADMIN role to any user with "admin" in their email address. This is handled in the `UserService.java` file.