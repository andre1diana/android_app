package mta.computers.taskmanagerapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.parse.ParseGeoPoint;
import com.parse.ParseQuery;
import com.parse.ParseUser;

public class MapFragment extends Fragment implements OnMapReadyCallback {

    private GoogleMap mMap;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_map, container, false);

        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager()
                .findFragmentById(R.id.idMap);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        return view;
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        fetchScansLocations();
    }

    private void fetchScansLocations() {
        ParseQuery<Scan> query = ParseQuery.getQuery(Scan.class);
        // Showing all scans globally as requested ("Global Scans")
        query.whereExists(Scan.KEY_LOCATION);
        query.setLimit(100);

        query.findInBackground((scans, e) -> {
            if (e == null && mMap != null) {
                for (Scan scan : scans) {
                    ParseGeoPoint location = scan.getLocation();
                    if (location != null) {
                        LatLng latLng = new LatLng(location.getLatitude(), location.getLongitude());
                        float markerColor = "REAL".equalsIgnoreCase(scan.getResult()) ? 
                                BitmapDescriptorFactory.HUE_GREEN : BitmapDescriptorFactory.HUE_RED;
                        
                        mMap.addMarker(new MarkerOptions()
                                .position(latLng)
                                .title(scan.getResult() + " (" + (int)scan.getConfidence() + "%)")
                                .icon(BitmapDescriptorFactory.defaultMarker(markerColor)));
                    }
                }
                if (!scans.isEmpty()) {
                    ParseGeoPoint lastLoc = scans.get(0).getLocation();
                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(
                            new LatLng(lastLoc.getLatitude(), lastLoc.getLongitude()), 2));
                }
            } else if (e != null) {
                Toast.makeText(getContext(), "Error fetching scan locations: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}