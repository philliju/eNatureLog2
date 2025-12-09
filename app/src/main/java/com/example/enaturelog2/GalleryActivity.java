package com.example.enaturelog2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class GalleryActivity extends AppCompatActivity {

    private RecyclerView galleryRecyclerView;
    private Button backBtn;
    private TextView emptyText;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gallery);

        galleryRecyclerView = findViewById(R.id.galleryRecyclerView);
        backBtn = findViewById(R.id.backBtn);
        emptyText = findViewById(R.id.emptyText);

        db = AppDatabase.getDatabase(this);

        // Load photos on a background thread
        new Thread(() -> {
            List<Photo> photos = db.photoDao().getAllPhotos();
            runOnUiThread(() -> {
                if (photos == null || photos.isEmpty()) {
                    emptyText.setText("No photos available");
                    emptyText.setVisibility(TextView.VISIBLE);
                    galleryRecyclerView.setVisibility(RecyclerView.GONE);
                } else {
                    emptyText.setVisibility(TextView.GONE);
                    galleryRecyclerView.setVisibility(RecyclerView.VISIBLE);

                    // Use RecyclerView adapter
                    PhotoRecyclerAdapter adapter = new PhotoRecyclerAdapter(GalleryActivity.this, photos);
                    galleryRecyclerView.setAdapter(adapter);

                    // Show in grid (2 columns)
                    int numberOfColumns = 2; // change to 3 if you want tighter grid
                    galleryRecyclerView.setLayoutManager(new GridLayoutManager(GalleryActivity.this, numberOfColumns));
                }
            });
        }).start();

        backBtn.setOnClickListener(v -> goBackToMain());
    }

    private void goBackToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
