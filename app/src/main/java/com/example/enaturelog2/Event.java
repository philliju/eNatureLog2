package com.example.enaturelog2;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.Ignore;

@Entity(tableName = "events")
public class Event {
    @PrimaryKey(autoGenerate = true)
    private int id;

    private String name;
    private String location;
    private String description;
    private String notes;

    // Default constructor required by Room
    public Event() {
    }

    // Convenience constructor for creating new events
    @Ignore
    public Event(String name, String location, String description, String notes) {
        this.name = name;
        this.location = location;
        this.description = description;
        this.notes = notes;
    }

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
