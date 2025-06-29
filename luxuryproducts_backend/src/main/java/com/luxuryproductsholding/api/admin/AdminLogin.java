package com.luxuryproductsholding.api.admin;


public class AdminLogin {

    public static final String ADMIN_EMAIL = "admin@example.com";
    public static final String ADMIN_PASSWORD = "Admin123!";
    

    public static String getAdminEmail() {
        return ADMIN_EMAIL;
    }
    

    public static String getAdminPassword() {
        return ADMIN_PASSWORD;
    }

    public static String getAdminInfo() {
        return "Admin users have the following privileges:\n" +
               "1. Create new gift cards\n" +
               "2. Edit existing gift cards\n" +
               "3. Access admin-only endpoints\n" +
               "4. Register new admin users";
    }
}