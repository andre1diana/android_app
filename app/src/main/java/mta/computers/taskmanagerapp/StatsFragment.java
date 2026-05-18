package mta.computers.taskmanagerapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.parse.ParseQuery;
import com.parse.ParseUser;

public class StatsFragment extends Fragment {

    private PieChartView pieChart;
    private TextView tvTotal, tvFake, tvReal;
    private ScanDbHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_stats, container, false);

        pieChart = view.findViewById(R.id.idPieChart);
        tvTotal = view.findViewById(R.id.idTVTotalCount);
        tvFake = view.findViewById(R.id.idTVFakeCount);
        tvReal = view.findViewById(R.id.idTVRealCount);
        dbHelper = new ScanDbHelper(requireContext());

        view.findViewById(R.id.idBtnTips).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), TipsActivity.class)));

        loadStatsFromCache();
        fetchStatsFromServer();

        return view;
    }

    private void loadStatsFromCache() {
        int[] stats = dbHelper.getStats();
        updateUI(stats[0], stats[1]);
    }

    private void fetchStatsFromServer() {
        ParseUser currentUser = ParseUser.getCurrentUser();
        if (currentUser == null) return;

        ParseQuery<Scan> fakeQuery = ParseQuery.getQuery(Scan.class);
        fakeQuery.whereEqualTo(Scan.KEY_USER, currentUser);
        fakeQuery.whereEqualTo(Scan.KEY_RESULT, "FAKE");

        fakeQuery.countInBackground((fakeCount, e1) -> {
            ParseQuery<Scan> realQuery = ParseQuery.getQuery(Scan.class);
            realQuery.whereEqualTo(Scan.KEY_USER, currentUser);
            realQuery.whereEqualTo(Scan.KEY_RESULT, "REAL");

            realQuery.countInBackground((realCount, e2) -> {
                if (!isAdded()) return;
                if (e1 == null && e2 == null) {
                    dbHelper.saveStats(fakeCount, realCount);
                    updateUI(fakeCount, realCount);
                }
            });
        });
    }

    private void updateUI(int fakeCount, int realCount) {
        int total = fakeCount + realCount;
        tvTotal.setText(String.valueOf(total));
        tvFake.setText(String.valueOf(fakeCount));
        tvReal.setText(String.valueOf(realCount));
        pieChart.setData(fakeCount, realCount);
    }
}
