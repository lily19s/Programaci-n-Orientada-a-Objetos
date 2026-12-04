package com.example._enums;

public enum Role {

    ADMIN("Administrador", true),
    USER("Usuario", false);

    private final String label;
    private final boolean canAdminister;

    private Role(String label, boolean canAdminister) {
        this.label = label;
        this.canAdminister = canAdminister;
    }

    public boolean canAdminister() {
        return canAdminister;
    }

    @Override
    public String toString() {
        return label;
    }

}
