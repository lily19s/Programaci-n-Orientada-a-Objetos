package com.example._core;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.example._enums.Role;
import com.example._models.Category;
import com.example._models.DashboardTask;
import com.example._models.Entity;
import com.example._models.TeamMember;
import com.example._models.User;

public class Data {

   public static ArrayList<DashboardTask> tasks = new ArrayList<>();

   public static ArrayList<TeamMember> members = new ArrayList<>();

   public static ArrayList<Category> categories = new ArrayList<>();

   public static ArrayList<User> users = new ArrayList<>();

   public static final int MAX_ADMINS = 3;

   public static void load() {
      users.clear();
      categories.clear();
      members.clear();
      tasks.clear();

      try {
         for (String[] f : DataFile.read(DataFile.USERS)) {
            try {
               users.add(User.fromRecord(f));
            } catch (RuntimeException e) {
               System.out.println("Registro de usuario inválido, se omite: " + e);
            }
         }
         for (String[] f : DataFile.read(DataFile.CATEGORIES)) {
            try {
               categories.add(Category.fromRecord(f));
            } catch (RuntimeException e) {
               System.out.println("Registro de categoría inválido, se omite: " + e);
            }
         }
         for (String[] f : DataFile.read(DataFile.MEMBERS)) {
            try {
               members.add(TeamMember.fromRecord(f, users));
            } catch (RuntimeException e) {
               System.out.println("Registro de miembro inválido, se omite: " + e);
            }
         }

         for (String[] f : DataFile.read(DataFile.TASKS)) {
            try {
               tasks.add(DashboardTask.fromRecord(f, categories, members));
            } catch (RuntimeException e) {
               System.out.println("Registro de tarea inválido, se omite: " + e);
            }
         }
      } catch (IOException e) {
         System.out.println("Error al leer los datos: " + e.getMessage());
      }

      if (getPrincipal() == null) {
         for (User user : users) {
            if (user.isAdmin()) {
               user.setPrincipal(true);
               break;
            }
         }
      }
   }

   public static void save() {
      try {
         DataFile.save(DataFile.USERS, users);
         DataFile.save(DataFile.CATEGORIES, categories);
         DataFile.save(DataFile.MEMBERS, members);
         DataFile.save(DataFile.TASKS, tasks);
      } catch (IOException e) {
         System.out.println("Error al guardar los datos: " + e.getMessage());
      }
   }

   public static boolean needsSetup() {
      return getPrincipal() == null;
   }

   public static User getPrincipal() {
      for (User user : users) {
         if (user.isPrincipal()) {
            return user;
         }
      }
      return null;
   }

   public static int countAdmins() {
      int total = 0;
      for (User user : users) {
         if (user.getRole() == Role.ADMIN) {
            total++;
         }
      }
      return total;
   }

   public static boolean canCreateAdmin() {
      return countAdmins() < MAX_ADMINS;
   }

   public static boolean usernameExists(String username) {
      for (User user : users) {
         if (user.getUsername().equalsIgnoreCase(username)) {
            return true;
         }
      }
      return false;
   }

   private static int nextId(List<? extends Entity> list) {
      int max = 0;
      for (Entity item : list) {
         max = Math.max(max, item.getId());
      }
      return max + 1;
   }

   public static void addUser(User user) {
      user.setId(nextId(users));
      users.add(user);
      save();
   }

   public static void addTask(DashboardTask task) {
      task.setId(nextId(tasks));
      tasks.add(task);
      save();
   }

   public static void addMember(TeamMember member) {
      member.setId(nextId(members));
      members.add(member);
      save();
   }

   public static void addCategory(Category category) {
      category.setId(nextId(categories));
      categories.add(category);
      save();
   }

   public static void removeTask(DashboardTask task) {
      tasks.remove(task);
      save();
   }

   public static boolean emailExists(String email, TeamMember ignore) {
      for (TeamMember member : members) {
         if (member != ignore && member.getEmail().equalsIgnoreCase(email)) {
            return true;
         }
      }
      return false;
   }

   public static int countTasksOf(TeamMember member) {
      int total = 0;
      for (DashboardTask task : tasks) {
         if (task.getAssignee() == member) {
            total++;
         }
      }
      return total;
   }

   public static void removeMember(TeamMember member) {
      for (DashboardTask task : tasks) {
         if (task.getAssignee() == member) {
            task.setAssignee(null);
         }
      }

      if (member.getUser() != null && !member.getUser().isPrincipal()) {
         users.remove(member.getUser());
      }
      members.remove(member);
      save();
   }

   public static boolean categoryNameExists(String name, Category ignore) {
      for (Category category : categories) {
         if (category != ignore && category.getName().equalsIgnoreCase(name)) {
            return true;
         }
      }
      return false;
   }

   public static int countTasksOf(Category category) {
      int total = 0;
      for (DashboardTask task : tasks) {
         if (task.getCategory() == category) {
            total++;
         }
      }
      return total;
   }

   public static void removeCategory(Category category) {
      for (DashboardTask task : tasks) {
         if (task.getCategory() == category) {
            task.setCategory(null);
         }
      }
      categories.remove(category);
      save();
   }
}