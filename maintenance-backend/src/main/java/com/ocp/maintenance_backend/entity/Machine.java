package com.ocp.maintenance_backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "machines")
public class Machine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;
    private String location;

    @Enumerated(EnumType.STRING)
    private Status status;

    public enum Status {
        EN_SERVICE,
        EN_PANNE,
        MAINTENANCE
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    // Setter tolérant pour Jackson
    public void setStatus(String status) {
        if (status != null) {
            this.status = Status.valueOf(status.toUpperCase());
        }
    }
} 