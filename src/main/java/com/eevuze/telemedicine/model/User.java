package com.eevuze.telemedicine.model;

public class User {
    private final int id;
    private final String username;
    private final Role role;
    private final String fullName;
    private final String specialization;

    public User(int id, String username, Role role, String fullName, String specialization) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.fullName = fullName;
        this.specialization = specialization;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public Role getRole() {
        return role;
    }

    public String getFullName() {
        return fullName;
    }

    public String getSpecialization() {
        return specialization;
    }
}
