package com.example._core;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

import com.example._models.Persistable;

public class DataFile {

    public static final String USERS = "users.txt";
    public static final String CATEGORIES = "categories.txt";
    public static final String MEMBERS = "members.txt";
    public static final String TASKS = "tasks.txt";

    private static File folder() {
        File projectFolder = new File("pom.xml").exists() ? new File(".") : new File("demo");
        return new File(projectFolder, "data");
    }

    public static void save(String fileName, List<? extends Persistable> items) throws IOException {
        File folder = folder();
        folder.mkdirs();

        List<String> lines = new ArrayList<>();
        for (Persistable item : items) {
            lines.add(item.toRecord());
        }

        File file = new File(folder, fileName);
        File temp = new File(folder, fileName + ".tmp");
        Files.write(temp.toPath(), lines, StandardCharsets.UTF_8);
        Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    public static List<String[]> read(String fileName) throws IOException {
        List<String[]> records = new ArrayList<>();
        File file = new File(folder(), fileName);
        if (!file.exists()) {
            return records;
        }
        for (String line : Files.readAllLines(file.toPath(), StandardCharsets.UTF_8)) {
            if (!line.trim().isEmpty()) {
                records.add(RecordUtil.split(line));
            }
        }
        return records;
    }
}