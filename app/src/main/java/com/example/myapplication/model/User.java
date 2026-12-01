package com.example.myapplication.model;

public final class User {
    public enum Role { USER, ADMIN }

    private final long id;
    private final String name;
    private final String email;
    private final String phone;
    private final Role role;

    public User(long id, String name, String email, String phone) {
        this(id, name, email, phone, Role.USER);
    }

    public User(long id, String name, String email, String phone, Role role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.role = role;
    }

    public long id() { return id; }
    public String name() { return name; }
    public String email() { return email; }
    public String phone() { return phone; }
    public boolean isAdmin() { return role == Role.ADMIN; }
}
