package com.example.enaturelog2;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class JoinEventActivity extends AppCompatActivity {

    private ListView eventListView;
    private Button backBtn;
    private AppDatabase db;
    private List<Event> events = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_join_event);

        eventListView = findViewById(R.id.eventListView);
        backBtn = findViewById(R.id.backBtn);
        db = AppDatabase.getDatabase(this);

        loadEvents();

        backBtn.setOnClickListener(v -> goBackToMain());
    }

    private void loadEvents() {
        new Thread(() -> {
            try {
                events = db.eventDao().getAllEvents();
                Log.d("JoinEventActivity", "Loaded events: " + events.size());
            } catch (Exception e) {
                Log.e("JoinEventActivity", "Error loading events", e);
                events = new ArrayList<>();
            }

            runOnUiThread(() -> {
                if (events.isEmpty()) {
                    String[] placeholder = {"No events available"};
                    eventListView.setAdapter(new ArrayAdapter<>(
                            this,
                            android.R.layout.simple_list_item_1,
                            placeholder
                    ));
                } else {
                    List<String> eventNames = new ArrayList<>();
                    for (Event e : events) {
                        eventNames.add(e.getName() + " @ " + e.getLocation());
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            this,
                            android.R.layout.simple_list_item_1,
                            eventNames
                    );
                    eventListView.setAdapter(adapter);

                    eventListView.setOnItemClickListener((parent, view, position, id) -> {
                        if (position < events.size()) {
                            Event selectedEvent = events.get(position);
                            if (selectedEvent != null) {
                                int eventId = selectedEvent.getId();
                                Log.d("JoinEventActivity", "Selected event ID: " + eventId);
                                Intent intent = new Intent(this, EventRoomActivity.class);
                                intent.putExtra("eventId", eventId);
                                startActivity(intent);
                            } else {
                                Toast.makeText(this, "Invalid event selected", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
                }
            });
        }).start();
    }

    private void goBackToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}