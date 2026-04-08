package com.agrilink.backend.domain;

public enum Role {
    FARMER,
    ADMIN,
    EXPERT,
    PUBLIC;

    public String authority() {
        return "ROLE_" + name();
    }
}
