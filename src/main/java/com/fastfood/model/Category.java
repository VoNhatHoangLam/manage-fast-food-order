package com.fastfood.model;

public record Category(long id, String name, String description) {
    public long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
}
