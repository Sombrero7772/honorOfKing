package com.hok.model;

public class Admin extends Person {
    private String adminLevel;

    public Admin() {
    }

    public Admin(String id, String username, String passwordHash, String displayName, String adminLevel) {
        super(id, username, passwordHash, displayName, Role.ADMIN);
        this.adminLevel = adminLevel;
    }

    public String getAdminLevel() {
        return adminLevel;
    }

}
