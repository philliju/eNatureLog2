package com.example.enaturelog2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class EventDetailActivity extends AppCompatActivity {
    private AppDatabase db;
    private TextView detailText;
    private Button viewGalleryBtn;
    private int eventId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_detail);

        detailText = findViewById(R.id.detailText);
        viewGalleryBtn = findViewById(R.id.viewGalleryBtn);

        db = AppDatabase.getDatabase(this);
        eventId = getIntent().getIntExtra("eventId", -1);

        if (eventId != -1) {
            new Thread(() -> {
                Event event = db.eventDao().getEventById(eventId);
                runOnUiThread(() -> {
                    if (event != null) {
                        detailText.setText(
                                "Event: " + event.getName() +
                                        "\nLocation: " + event.getLocation() +
                                        "\nDescription: " + event.getDescription() +
                                        "\nNotes: " + event.getNotes()
                        );
                    } else {
                        detailText.setText("Event not found.");
                    }
                });
            }).start();
        } else {
            detailText.setText("No event ID provided.");
        }

        // Launch GalleryActivity with eventId
        viewGalleryBtn.setOnClickListener(v -> {
            Intent intent = new Intent(EventDetailActivity.this, GalleryActivity.class);
            intent.putExtra("eventId", eventId);
            startActivity(intent);
        });
    }
}
