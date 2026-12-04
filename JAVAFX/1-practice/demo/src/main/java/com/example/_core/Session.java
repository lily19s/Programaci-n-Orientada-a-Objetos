package com.example._core;

import java.util.ArrayList;

import com.example._models.DashboardTask;
import com.example._models.TeamMember;
import com.example._models.User;

public final class Session {

    private static User currentUser;

    private Session() {
    }

    public static boolean login(String username, String password) {
        for (User user : Data.users) {
            if (user.getUsername().equalsIgnoreCase(username) && user.checkPassword(password)) {
                currentUser = user;
                return true;
            }
        }
        return false;
    }

    public static boolean verifyPrincipal(String password) {
        User principal = Data.getPrincipal();
        return principal != null && principal.checkPassword(password);
    }

    public static void logout() {
        currentUser = null;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static TeamMember getCurrentMember() {
        for (TeamMember member : Data.members) {
            if (member.getUser() != null && member.getUser() == currentUser) {
                return member;
            }
        }
        return null;
    }

    public static ArrayList<DashboardTask> visibleTasks() {
        if (isAdmin()) {
            return new ArrayList<>(Data.tasks);
        }

        ArrayList<DashboardTask> own = new ArrayList<>();
        TeamMember me = getCurrentMember();
        for (DashboardTask task : Data.tasks) {
            if (me != null && task.getAssignee() == me) {
                own.add(task);
            }
        }
        return own;
    }

    public static boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }
}