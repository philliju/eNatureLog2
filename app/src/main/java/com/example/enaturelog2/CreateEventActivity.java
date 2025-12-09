package com.example.enaturelog2;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class CreateEventActivity extends AppCompatActivity {
    private EditText nameField, locationField, descriptionField, notesField;
    private TextView startDateText, endDateText;
    private Button saveBtn, backBtn, pickStartBtn, pickEndBtn;
    private AppDatabase db;

    private int startYear = -1, startMonth = -1, startDay = -1;
    private int endYear = -1, endMonth = -1, endDay = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_event);

        nameField = findViewById(R.id.nameField);
        locationField = findViewById(R.id.locationField);
        descriptionField = findViewById(R.id.descriptionField);
        notesField = findViewById(R.id.notesField);

        startDateText = findViewById(R.id.startDateText);
        endDateText = findViewById(R.id.endDateText);
        pickStartBtn = findViewById(R.id.pickStartBtn);
        pickEndBtn = findViewById(R.id.pickEndBtn);

        saveBtn = findViewById(R.id.saveBtn);
        backBtn = findViewById(R.id.backBtn);

        db = AppDatabase.getDatabase(this);

        // Pick start date
        pickStartBtn.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                startYear = year;
                startMonth = month;
                startDay = dayOfMonth;
                startDateText.setText(dayOfMonth + "/" + (month + 1) + "/" + year);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        // Pick end date
        pickEndBtn.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                endYear = year;
                endMonth = month;
                endDay = dayOfMonth;
                endDateText.setText(dayOfMonth + "/" + (month + 1) + "/" + year);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        // Save event
        saveBtn.setOnClickListener(v -> {
            String name = nameField.getText().toString().trim();
            String location = locationField.getText().toString().trim();
            String description = descriptionField.getText().toString().trim();
            String notes = notesField.getText().toString().trim();

            if (name.isEmpty() || location.isEmpty()) {
                Toast.makeText(this, "Name and location are required", Toast.LENGTH_SHORT).show();
                return;
            }

            // Format dates safely
            String startDate = (startYear != -1) ? startDay + "/" + (startMonth + 1) + "/" + startYear : "";
            String endDate = (endYear != -1) ? endDay + "/" + (endMonth + 1) + "/" + endYear : "";

            Event event = new Event(name, location, description, notes);
            // If you want to store start/end dates, add fields to Event entity
            // event.setStartDate(startDate);
            // event.setEndDate(endDate);

            // Insert on background thread
            new Thread(() -> db.eventDao().insert(event)).start();

            Toast.makeText(this, "Event saved!", Toast.LENGTH_SHORT).show();
            finish();
        });

        backBtn.setOnClickListener(v -> finish());
    }
}
