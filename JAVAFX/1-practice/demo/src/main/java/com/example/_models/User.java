package com.example._models;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import com.example._core.RecordUtil;
import com.example._enums.Role;


public class User extends Person {

    private String username;
    private String passwordHash;
    private Role role;
    private boolean principal;

    public User(String name, String email, String username, String plainPassword, Role role) {
        super(name, email);
        this.username = username;
        this.passwordHash = hash(plainPassword);
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    
    public void changePassword(String plainPassword) {
        this.passwordHash = hash(plainPassword);
    }

    public Role getRole() {
        return role;
    }

  
    public boolean isPrincipal() {
        return principal;
    }

    public void setPrincipal(boolean principal) {
        this.principal = principal;
    }

    public boolean isAdmin() {
        return role.canAdminister();
    }

    public boolean checkPassword(String plainPassword) {
        return passwordHash.equals(hash(plainPassword));
    }

    private static String hash(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : bytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public String toRecord() {
        return RecordUtil.join(getId(), username, passwordHash, role.name(), getName(), getEmail(), principal);
    }

    public static User fromRecord(String[] f) {
        User user = new User(f[4], f[5], f[1], "", Role.valueOf(f[3]));
        user.passwordHash = f[2];
        user.principal = f.length > 6 && Boolean.parseBoolean(f[6]);
        user.setId(Integer.parseInt(f[0]));
        return user;
    }

    @Override
    public String toString() {
        return getName() + " (" + role + ")";
    }
}