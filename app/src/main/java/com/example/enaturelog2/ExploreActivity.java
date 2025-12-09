package com.example.enaturelog2;

import android.Manifest;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.label.ImageLabel;
import com.google.mlkit.vision.label.ImageLabeler;
import com.google.mlkit.vision.label.ImageLabeling;
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions;

import java.io.InputStream;

public class ExploreActivity extends AppCompatActivity {

    private static final int REQ_CAMERA = 100;
    private static final int REQ_LOCATION = 200;

    private Button takePictureBtn, backBtn;
    private ImageView previewImage;
    private EditText userNameInput;

    private AppDatabase db;
    private int currentEventId;
    private Uri imageUri;

    private FusedLocationProviderClient fusedLocationClient;
    private ActivityResultLauncher<Uri> takePictureLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_explore);

        takePictureBtn = findViewById(R.id.takePictureBtn);
        backBtn = findViewById(R.id.backBtn);
        previewImage = findViewById(R.id.previewImage);
        userNameInput = findViewById(R.id.userNameInput);

        db = AppDatabase.getDatabase(this);
        currentEventId = getIntent().getIntExtra("eventId", -1);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        takePictureLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                success -> {
                    if (success) {
                        previewImage.setImageURI(imageUri);
                        savePhotoWithLocation(imageUri);
                    }
                });

        takePictureBtn.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.CAMERA}, REQ_CAMERA);
            } else {
                openCamera();
            }
        });

        backBtn.setOnClickListener(v -> finish());
    }

    private void openCamera() {
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.TITLE, "EventPhoto_" + System.currentTimeMillis());
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
        imageUri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        if (imageUri != null) {
            takePictureLauncher.launch(imageUri);
        }
    }

    private void savePhotoWithLocation(Uri uri) {
        boolean hasFine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;

        if (!hasFine) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQ_LOCATION);
            insertPhoto(uri.toString(), null, null);
            return;
        }

        LocationRequest request = LocationRequest.create()
                .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
                .setInterval(1000)
                .setNumUpdates(1);

        fusedLocationClient.requestLocationUpdates(request, new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult locationResult) {
                Double lat = null, lng = null;
                if (locationResult != null && locationResult.getLastLocation() != null) {
                    lat = locationResult.getLastLocation().getLatitude();
                    lng = locationResult.getLastLocation().getLongitude();
                }
                Log.d("ExploreActivity", "Got location lat=" + lat + ", lng=" + lng);
                insertPhoto(uri.toString(), lat, lng);
                fusedLocationClient.removeLocationUpdates(this);
            }
        }, Looper.getMainLooper());
    }

    private void insertPhoto(String filePath, Double lat, Double lng) {
        new Thread(() -> {
            Photo photo = new Photo();
            photo.setEventId(currentEventId);
            photo.setFilePath(filePath);

            if (lat != null) photo.setLatitude(lat);
            if (lng != null) photo.setLongitude(lng);

            String enteredName = userNameInput.getText().toString().trim();
            if (!enteredName.isEmpty()) {
                photo.setUserName(enteredName);
            }

            try {
                Uri uri = Uri.parse(filePath);
                InputStream inputStream = getContentResolver().openInputStream(uri);
                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);

                if (bitmap != null) {
                    InputImage image = InputImage.fromBitmap(bitmap, 0);
                    ImageLabeler labeler = ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS);

                    labeler.process(image)
                            .addOnSuccessListener(labels -> {
                                StringBuilder labelString = new StringBuilder();
                                for (ImageLabel label : labels) {
                                    labelString.append(label.getText()).append(", ");
                                }
                                String labelsResult = labelString.toString().replaceAll(", $", "");
                                photo.setLabels(labelsResult);

                                new Thread(() -> db.photoDao().insert(photo)).start();
                            })
                            .addOnFailureListener(e -> {
                                e.printStackTrace();
                                new Thread(() -> db.photoDao().insert(photo)).start();
                            });
                } else {
                    db.photoDao().insert(photo);
                }
            } catch (Exception e) {
                e.printStackTrace();
                db.photoDao().insert(photo);
            }
        }).start();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_CAMERA) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            }
        }
    }
}
