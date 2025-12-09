package com.example.enaturelog2;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface PhotoDao {
    // Insert a new photo
    @Insert
    void insert(Photo photo);

    // Update an existing photo
    @Update
    void update(Photo photo);

    // Delete a photo
    @Delete
    void delete(Photo photo);

    // Get all photos for a specific event
    @Query("SELECT * FROM Photo WHERE eventId = :eventId")
    List<Photo> getPhotosForEvent(int eventId);

    // Get all photos
    @Query("SELECT * FROM Photo")
    List<Photo> getAllPhotos();
}

