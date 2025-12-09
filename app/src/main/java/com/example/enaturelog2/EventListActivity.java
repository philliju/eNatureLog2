package com.example.enaturelog2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class EventListActivity extends AppCompatActivity {
    private AppDatabase db;
    private ListView eventListView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_room2);

        eventListView = findViewById(R.id.eventListView);

        db = AppDatabase.getDatabase(this);

        // Load all events from DB
        List<Event> events = db.eventDao().getAllEvents();

        // Simple ArrayAdapter to show event names
        ArrayAdapter<Event> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                events
        );
        eventListView.setAdapter(adapter);

        // Handle click on event
        eventListView.setOnItemClickListener((AdapterView<?> parent, android.view.View view, int position, long id) -> {
            Event selectedEvent = events.get(position);


            Intent intent = new Intent(this, EventRoomActivity.class);
            intent.putExtra("eventId", selectedEvent.getId());
            startActivity(intent);
        });
    }
}
