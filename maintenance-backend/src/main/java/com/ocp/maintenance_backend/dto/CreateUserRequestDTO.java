package com.ocp.maintenance_backend.dto;

public class CreateUserRequestDTO {
    private String username;
    private String email;
    private String password;
    private String role; // Rôle sous forme de string (ex: "TECHNICIAN", "ADMIN")

    // Constructeur par défaut
    public CreateUserRequestDTO() {}

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return "CreateUserRequestDTO{" +
                "username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", password='[HIDDEN]'" +
                ", role='" + role + '\'' +
                '}';
    }
} 