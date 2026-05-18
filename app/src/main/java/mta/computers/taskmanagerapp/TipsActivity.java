package mta.computers.taskmanagerapp;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TipsActivity extends AppCompatActivity {

    private static final String JSON_URL = "https://jsonplaceholder.typicode.com/posts?_limit=12";

    public static class Tip {
        public final String title;
        public final String body;
        public Tip(String title, String body) {
            this.title = title;
            this.body = body;
        }
    }

    private ListView listView;
    private ProgressBar progressBar;
    private TextView tvError;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tips);

        MaterialToolbar toolbar = findViewById(R.id.idToolbarTips);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        listView = findViewById(R.id.idLVTips);
        progressBar = findViewById(R.id.idPBTips);
        tvError = findViewById(R.id.idTVTipsError);

        fetchTips();
    }

    private void fetchTips() {
        executor.execute(() -> {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(JSON_URL).openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
                reader.close();
                conn.disconnect();

                List<Tip> tips = parseJson(sb.toString());
                handler.post(() -> showTips(tips));
            } catch (Exception e) {
                handler.post(() -> showError("Could not load tips. Check your connection."));
            }
        });
    }

    private List<Tip> parseJson(String json) throws Exception {
        List<Tip> tips = new ArrayList<>();
        JSONArray array = new JSONArray(json);
        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = array.getJSONObject(i);
            String rawTitle = obj.getString("title");
            String rawBody = obj.getString("body");
            // Capitalize first letter of title
            String title = rawTitle.substring(0, 1).toUpperCase() + rawTitle.substring(1);
            tips.add(new Tip("Tip #" + (i + 1) + ": " + title, rawBody));
        }
        return tips;
    }

    private void showTips(List<Tip> tips) {
        progressBar.setVisibility(View.GONE);
        listView.setVisibility(View.VISIBLE);
        listView.setAdapter(new TipsAdapter(this, tips));
    }

    private void showError(String msg) {
        progressBar.setVisibility(View.GONE);
        tvError.setVisibility(View.VISIBLE);
        tvError.setText(msg);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
