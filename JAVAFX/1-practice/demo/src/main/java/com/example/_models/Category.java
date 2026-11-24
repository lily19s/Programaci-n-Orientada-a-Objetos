package com.example._models;

public class Category {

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
    public String toString(){
        return name;
    }
    
}
