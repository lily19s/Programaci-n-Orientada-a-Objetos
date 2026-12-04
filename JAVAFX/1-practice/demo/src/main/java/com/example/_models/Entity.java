package com.example._models;

public abstract class Entity implements Persistable {

    private int id;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    @Override
    public abstract String toRecord();
}