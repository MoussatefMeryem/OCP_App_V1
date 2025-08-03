package com.ocp.maintenance_backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Set;

public class RegisterRequestDTO {
    private String username;
    private String email;
    private String password;
    
    @JsonProperty("roles")
    private Set<String> roles;// par exemple: ["ADMIN", "TECHNICIEN"]

    // Constructeur par défaut
    public RegisterRequestDTO() {}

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

    public Set<String> getRoles() {
        return roles;
    }

    public void setRoles(Set<String> roles) {
        this.roles = roles;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    @Override
    public String toString() {
        return "RegisterRequestDTO{" +
                "username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", password='[HIDDEN]'" +
                ", roles=" + roles +
                '}';
    }
}
