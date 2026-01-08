package com.example.demo3;

public class Interment {
    private final int id;
    private final String fullName;
    private final String dateOfBirth;
    private final String dateOfDeath;

    public Interment(int id, String fullName, String dateOfBirth, String dateOfDeath) {
        this.id = id;
        this.fullName = fullName;
        this.dateOfBirth = dateOfBirth;
        this.dateOfDeath = dateOfDeath;
    }

    public int getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public String getDateOfDeath() {
        return dateOfDeath;
    }
}