package com.example.enaturelog2;

import androidx.room.Embedded;
import androidx.room.Relation;

import java.util.List;

public class EventWithPhotos {
    @Embedded
    public Event event;

    @Relation(
            parentColumn = "id",          // Event's primary key
            entityColumn = "eventId"      // Photo's foreign key
    )
    public List<Photo> photos;
}
