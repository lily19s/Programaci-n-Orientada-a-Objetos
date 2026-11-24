package com.example._core;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

import com.example._models.DashboardTask;

public class DataFile {

    public static void saveTask(ArrayList<DashboardTask> tasks) throws IOException {

        File projectFolder = new File("pom.xml").exists() ? new File(".") : new File("demo");
        File file = new File(projectFolder, "src/main/java/com/example/_data/tasks.txt");
        file.getParentFile().mkdirs();
        try (java.io.FileWriter writer = new java.io.FileWriter(file)) {
            for (DashboardTask task : tasks) {
                writer.write(
                        task.getTitle() + "|"
                        + task.getDescription() + "|"
                        + task.getPriority() + "|"
                        + task.getDate() + "|"
                        + task.getStatus() + "|"
                        + task.getCategoryID() + "|"
                        + task.getUserID()
                );
                writer.write(System.lineSeparator());
            }
        }
    }

}
