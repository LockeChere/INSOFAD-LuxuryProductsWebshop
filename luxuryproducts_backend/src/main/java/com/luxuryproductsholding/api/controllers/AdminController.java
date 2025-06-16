package com.luxuryproductsholding.api.controllers;

import com.luxuryproductsholding.api.admin.AdminLogin;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @GetMapping("/login-info")
    public ResponseEntity<AdminLoginInfo> getAdminLoginInfo() {
        AdminLoginInfo info = new AdminLoginInfo(
            AdminLogin.getAdminEmail(),
            AdminLogin.getAdminPassword(),
            AdminLogin.getAdminInfo()
        );
        return ResponseEntity.ok(info);
    }

    @GetMapping("/dashboard")
    public ResponseEntity<String> getDashboard() {
        return ResponseEntity.ok("Welcome to the Admin Dashboard!");
    }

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