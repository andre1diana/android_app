package mta.computers.taskmanagerapp;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;

import com.bumptech.glide.Glide;
import com.parse.ParseGeoPoint;
import com.parse.ParseQuery;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ScanDetailActivity extends AppCompatActivity {

    public static final String EXTRA_SCAN_ID = "scan_object_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan_detail);

        MaterialToolbar toolbar = findViewById(R.id.idToolbarDetail);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        String objectId = getIntent().getStringExtra(EXTRA_SCAN_ID);
        if (objectId != null) {
            fetchScan(objectId);
        }
    }

    private void fetchScan(String objectId) {
        ParseQuery<Scan> query = ParseQuery.getQuery(Scan.class);
        query.getInBackground(objectId, (scan, e) -> {
            if (e == null && scan != null) {
                bindScan(scan);
            }
        });
    }

    private void bindScan(Scan scan) {
        ImageView ivImage = findViewById(R.id.idIVDetailImage);
        TextView tvResult = findViewById(R.id.idTVDetailResult);
        TextView tvConfidence = findViewById(R.id.idTVDetailConfidence);
        TextView tvDate = findViewById(R.id.idTVDetailDate);
        TextView tvLocation = findViewById(R.id.idTVDetailLocation);
        RatingBar ratingBar = findViewById(R.id.idRBScanRating);

        // Image
        if (scan.getImage() != null && scan.getImage().getUrl() != null) {
            Glide.with(this).load(scan.getImage().getUrl())
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .into(ivImage);
        }

        // Result
        String result = scan.getResult();
        tvResult.setText(result);
        tvResult.setBackgroundColor("FAKE".equalsIgnoreCase(result)
                ? Color.parseColor("#EF5350") : Color.parseColor("#4CAF50"));

        // Confidence
        tvConfidence.setText(String.format(Locale.getDefault(), "%.1f%%", scan.getConfidence()));

        // Date
        Date createdAt = scan.getCreatedAt();
        if (createdAt != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());
            tvDate.setText(sdf.format(createdAt));
        }

        // Location
        ParseGeoPoint loc = scan.getLocation();
        if (loc != null) {
            tvLocation.setText(String.format(Locale.getDefault(), "%.4f, %.4f",
                    loc.getLatitude(), loc.getLongitude()));
        }

        // Rating - load saved rating
        SharedPreferences prefs = getSharedPreferences("ScanRatings", MODE_PRIVATE);
        float savedRating = prefs.getFloat(scan.getObjectId(), 3f);
        ratingBar.setRating(savedRating);

        ratingBar.setOnRatingBarChangeListener((rb, rating, fromUser) -> {
            if (fromUser) {
                prefs.edit().putFloat(scan.getObjectId(), rating).apply();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
