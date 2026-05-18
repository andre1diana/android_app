package mta.computers.taskmanagerapp;

import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class HomeActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        bottomNavigationView = findViewById(R.id.idBottomNavigation);
        View rootLayout = findViewById(R.id.idHomeRoot);

        // Handle Window Insets for dynamic layout (status bar, navigation bar, notches)
        ViewCompat.setOnApplyWindowInsetsListener(rootLayout, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, 0);
            
            View appBar = findViewById(R.id.idAppBarLayout);
            if (appBar != null) {
                appBar.setPadding(0, systemBars.top, 0, 0);
            }

            bottomNavigationView.setPadding(0, 0, 0, systemBars.bottom);
            return insets;
        });

        // Set default fragment to DetectFragment (Main feature of the app)
        if (savedInstanceState == null) {
            loadFragment(new DetectFragment());
            bottomNavigationView.setSelectedItemId(R.id.nav_detect);
        }

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_detect) {
                loadFragment(new DetectFragment());
                return true;
            } else if (id == R.id.nav_history) {
                loadFragment(new HistoryFragment());
                return true;
            } else if (id == R.id.nav_map) {
                loadFragment(new MapFragment());
                return true;
            } else if (id == R.id.nav_stats) {
                loadFragment(new StatsFragment());
                return true;
            } else if (id == R.id.nav_profile) {
                loadFragment(new ProfileFragment());
                return true;
            }
            return false;
        });
    }

    private void loadFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(R.id.idFragmentContainer, fragment);
        transaction.commit();
    }
}
