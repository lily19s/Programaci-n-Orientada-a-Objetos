package com.example._models;

import java.util.List;

import com.example._core.RecordUtil;

public class TeamMember extends Person {

    private String role;
    private User user;

    public TeamMember(String role, String name, String email) {
        super(name, email);
        this.role = role;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public boolean hasAccess() {
        return user != null;
    }

    @Override
    public String toRecord() {
        return RecordUtil.join(getId(), role, getName(), getEmail(), user == null ? 0 : user.getId());
    }

    public static TeamMember fromRecord(String[] f, List<User> users) {
        TeamMember member = new TeamMember(f[1], f[2], f[3]);
        member.setId(Integer.parseInt(f[0]));

        int userId = f.length > 4 ? Integer.parseInt(f[4]) : 0;
        for (User candidate : users) {
            if (candidate.getId() == userId) {
                member.setUser(candidate);
            }
        }
        return member;
    }

    @Override
    public String toString() {
        return getName() + "( " + role + ")";
    }

}