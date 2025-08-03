package com.ocp.maintenance_backend.entity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "roles")
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;

    @ManyToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
        name = "role_permissions",
        joinColumns = @JoinColumn(name = "role_id"),
        inverseJoinColumns = @JoinColumn(name = "permission_id")
    )
    private Set<Permission> permissions = new HashSet<>();

    // Constructeur par défaut
    public Role() {
        this.permissions = new HashSet<>();
    }

    // Constructeur avec nom
    public Role(String name) {
        this.name = name;
        this.permissions = new HashSet<>();
    }

    // Getters & setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public Set<Permission> getPermissions() { 
        if (permissions == null) {
            permissions = new HashSet<>();
        }
        return permissions; 
    }
    
    public void setPermissions(Set<Permission> permissions) { 
        this.permissions = permissions != null ? permissions : new HashSet<>(); 
    }
    
    @Override
    public String toString() {
        return "Role{id=" + id + ", name='" + name + "'}";
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Role role = (Role) obj;
        return id != null && id.equals(role.getId());
    }
    
    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}
