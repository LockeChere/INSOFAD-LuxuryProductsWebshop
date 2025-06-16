package com.luxuryproductsholding.api.admin;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller for admin-specific operations.
 * All endpoints in this controller require ADMIN role.
 */
@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    /**
     * Get admin login information.
     * This endpoint is useful for developers to quickly access admin credentials.
     * In a production environment, this would not be exposed.
     * 
     * @return Admin login information
     */
    @GetMapping("/login-info")
    public ResponseEntity<AdminLoginInfo> getAdminLoginInfo() {
        AdminLoginInfo info = new AdminLoginInfo(
            AdminLogin.getAdminEmail(),
            AdminLogin.getAdminPassword(),
            AdminLogin.getAdminInfo()
        );
        return ResponseEntity.ok(info);
    }

    /**
     * Get admin dashboard information.
     * 
     * @return Admin dashboard information
     */
    @GetMapping("/dashboard")
    public ResponseEntity<String> getDashboard() {
        return ResponseEntity.ok("Welcome to the Admin Dashboard!");
    }

    /**
     * Inner class to represent admin login information.
     */
    private static class AdminLoginInfo {
        private final String email;
        private final String password;
        private final String privileges;

        public AdminLoginInfo(String email, String password, String privileges) {
            this.email = email;
            this.password = password;
            this.privileges = privileges;
        }

        public String getEmail() {
            return email;
        }

        public String getPassword() {
            return password;
        }

        public String getPrivileges() {
            return privileges;
        }
    }
}