package com.example.enaturelog2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button createEventBtn = findViewById(R.id.createEventBtn);
        Button joinEventBtn = findViewById(R.id.joinEventBtn);
        Button viewGalleryBtn = findViewById(R.id.viewGalleryBtn);
        Button exploreBtn = findViewById(R.id.exploreBtn);

        createEventBtn.setOnClickListener(v ->
                startActivity(new Intent(this, CreateEventActivity.class)));

        joinEventBtn.setOnClickListener(v ->
                startActivity(new Intent(this, EventListActivity.class)));

        viewGalleryBtn.setOnClickListener(v ->
                startActivity(new Intent(this, GalleryActivity.class)));

        exploreBtn.setOnClickListener(v ->
                startActivity(new Intent(this, ExploreActivity.class)));
    }
}
