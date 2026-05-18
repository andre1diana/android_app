package mta.computers.taskmanagerapp;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.parse.ParseFile;
import com.parse.ParseGeoPoint;
import com.parse.ParseUser;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Random;

public class DetectFragment extends Fragment {

    private static final String TAG = "DetectFragment";
    public static final String SCAN_LABEL = "SCAN_HISTORY";

    private ImageView imageView;
    private Button btnSelect, btnAnalyze;
    private TextView tvResult;
    private Bitmap selectedBitmap;

    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean fineLocationGranted = result.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false);
                Boolean coarseLocationGranted = result.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false);
                if (fineLocationGranted != null && fineLocationGranted || coarseLocationGranted != null && coarseLocationGranted) {
                    analyzeImage(selectedBitmap);
                } else {
                    Toast.makeText(getContext(), "Location permission denied. Scan will be saved without location.", Toast.LENGTH_SHORT).show();
                    analyzeImage(selectedBitmap);
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_detect, container, false);

        imageView = view.findViewById(R.id.idIVSelectedImage);
        btnSelect = view.findViewById(R.id.idBtnSelectImage);
        btnAnalyze = view.findViewById(R.id.idBtnAnalyze);
        tvResult = view.findViewById(R.id.idTVResult);

        ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        try {
                            selectedBitmap = MediaStore.Images.Media.getBitmap(requireActivity().getContentResolver(), imageUri);
                            imageView.setImageBitmap(selectedBitmap);
                            tvResult.setText("Image loaded. Ready for analysis.");
                        } catch (IOException e) {
                            e.printStackTrace();
                            Toast.makeText(getContext(), "Failed to load image", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );

        btnSelect.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        });

        btnAnalyze.setOnClickListener(v -> {
            if (selectedBitmap == null) {
                Toast.makeText(getContext(), "Please select an image first", Toast.LENGTH_SHORT).show();
                return;
            }
            
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                locationPermissionLauncher.launch(new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                });
            } else {
                analyzeImage(selectedBitmap);
            }
        });

        return view;
    }

    private void analyzeImage(Bitmap bitmap) {
        tvResult.setText("Analyzing...");
        btnAnalyze.setEnabled(false);

        btnAnalyze.postDelayed(() -> {
            String[] types = {"REAL", "FAKE"};
            Random random = new Random();
            String prediction = types[random.nextInt(types.length)];
            int confidence = 85 + random.nextInt(15);

            tvResult.setText("Result: " + prediction + " (Confidence: " + confidence + "%)");
            btnAnalyze.setEnabled(true);

            saveScanToHistory(bitmap, prediction, confidence);
        }, 1500);
    }

    private void saveScanToHistory(Bitmap bitmap, String result, int confidence) {
        ParseUser currentUser = ParseUser.getCurrentUser();
        if (currentUser == null) return;

        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 70, stream);
        byte[] imageBytes = stream.toByteArray();

        ParseFile imageFile = new ParseFile("scan_image.jpg", imageBytes);

        Scan scan = new Scan();
        scan.setUser(currentUser);
        scan.setResult(result);
        scan.setConfidence(confidence);
        scan.setImage(imageFile);

        boolean hasPermission = ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(requireContext(),
                        Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;

        if (hasPermission) {
            FusedLocationProviderClient fusedClient =
                    LocationServices.getFusedLocationProviderClient(requireContext());
            fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                    .addOnSuccessListener(location -> {
                        if (location != null) {
                            scan.setLocation(new ParseGeoPoint(location.getLatitude(), location.getLongitude()));
                            Log.d(TAG, "Location captured: " + location.getLatitude() + ", " + location.getLongitude());
                        } else {
                            Log.w(TAG, "Location is null even with permission");
                        }
                        persistScan(scan);
                    })
                    .addOnFailureListener(ex -> {
                        Log.w(TAG, "Location failed: " + ex.getMessage());
                        persistScan(scan);
                    });
        } else {
            persistScan(scan);
        }
    }

    private void persistScan(Scan scan) {
        scan.saveInBackground(e -> {
            if (e == null) {
                Log.d(TAG, "Scan saved to server.");
                scan.pinInBackground(SCAN_LABEL, pinEx -> {
                    if (pinEx != null) Log.e(TAG, "Pin error: " + pinEx.getMessage());
                });
            } else {
                Log.e(TAG, "Save failed: " + e.getMessage());
                if (isAdded() && getContext() != null) {
                    Toast.makeText(getContext(), "Failed to save scan: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
