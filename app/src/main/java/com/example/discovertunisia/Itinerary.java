package com.example.discovertunisia;

public class Itinerary {
    private long id;
    private String name;

    public Itinerary(long id, String name) {
        this.id = id;
        this.name = name;
    }

    public long getId() { return id; }
    public String getName() { return name; }

    @Override
    public String toString() {
        return name;
    }
}