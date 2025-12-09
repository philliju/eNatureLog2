package com.example.enaturelog2;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class EventRoomActivity extends AppCompatActivity {
    private AppDatabase db;
    private TextView roomText;
    private RecyclerView photoRecyclerView;
    private Button backBtn;
    private int eventId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_room2);

        roomText = findViewById(R.id.roomText);
        photoRecyclerView = findViewById(R.id.photoRecyclerView); // <-- RecyclerView in XML
        backBtn = findViewById(R.id.backBtn);

        db = AppDatabase.getDatabase(this);
        eventId = getIntent().getIntExtra("eventId", -1);

        if (eventId != -1) {
            new Thread(() -> {
                Event event = db.eventDao().getEventById(eventId);
                List<Photo> photos = db.photoDao().getPhotosForEvent(eventId);
                runOnUiThread(() -> {
                    if (event != null) {
                        roomText.setText(
                                event.getName() + "\n" +
                                        event.getLocation() + "\n" +
                                        event.getDescription() + "\n" +
                                        event.getNotes()
                        );
                    }

                    // Set up RecyclerView with grid
                    PhotoRecyclerAdapter adapter = new PhotoRecyclerAdapter(EventRoomActivity.this, photos);
                    photoRecyclerView.setAdapter(adapter);

                    int numberOfColumns = 2; // change to 3 for tighter grid
                    photoRecyclerView.setLayoutManager(new GridLayoutManager(EventRoomActivity.this, numberOfColumns));
                });
            }).start();
        }

        backBtn.setOnClickListener(v -> finish());
    }
}
