package com.example._models;

import com.example._core.RecordUtil;

public class Category extends Entity {

    private String name;
    private String color;

    //constructor
    public Category(String name, String color) {
        this.color = color;
        this.name = name;
    }

    //getters and setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    @Override
    public String toRecord() {
        return RecordUtil.join(getId(), name, color);
    }

    public static Category fromRecord(String[] f) {
        Category category = new Category(f[1], f[2]);
        category.setId(Integer.parseInt(f[0]));
        return category;
    }

    @Override 
    public String toString(){
        return name;
    }
    
}