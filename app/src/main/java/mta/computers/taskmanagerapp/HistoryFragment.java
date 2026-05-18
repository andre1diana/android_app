package mta.computers.taskmanagerapp;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;
import com.parse.ParseObject;
import com.parse.ParseQuery;
import com.parse.ParseUser;

import android.content.Intent;

import java.util.ArrayList;
import java.util.List;

public class HistoryFragment extends Fragment {

    private static final String TAG = "HistoryFragment";
    private RecyclerView historyRV;
    private ScanAdapter adapter;
    private List<Scan> scanList;
    private ProgressBar progressBar;
    private TextView noDataTV;
    private Button btnDeleteAll;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history, container, false);

        historyRV = view.findViewById(R.id.idRVHistory);
        progressBar = view.findViewById(R.id.idPBHistory);
        noDataTV = view.findViewById(R.id.idTVNoData);
        btnDeleteAll = view.findViewById(R.id.idBtnDeleteAll);

        scanList = new ArrayList<>();
        adapter = new ScanAdapter(getContext(), scanList);
        historyRV.setLayoutManager(new LinearLayoutManager(getContext()));
        historyRV.setAdapter(adapter);

        adapter.setOnItemClickListener(scan -> {
            Intent intent = new Intent(requireContext(), ScanDetailActivity.class);
            intent.putExtra(ScanDetailActivity.EXTRA_SCAN_ID, scan.getObjectId());
            startActivity(intent);
        });

        setupSwipeToDelete();

        btnDeleteAll.setOnClickListener(v -> showDeleteAllDialog());

        fetchScanHistory();

        return view;
    }

    private void fetchScanHistory() {
        ParseUser currentUser = ParseUser.getCurrentUser();
        if (currentUser == null) {
            progressBar.setVisibility(View.GONE);
            noDataTV.setVisibility(View.VISIBLE);
            noDataTV.setText("Please login to see history.");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        noDataTV.setVisibility(View.GONE);
        historyRV.setVisibility(View.GONE);
        btnDeleteAll.setVisibility(View.GONE);

        ParseQuery<Scan> query = ParseQuery.getQuery(Scan.class);
        query.whereEqualTo(Scan.KEY_USER, currentUser);
        query.addDescendingOrder("createdAt");
        query.setLimit(50);

        query.findInBackground((scans, e) -> {
            if (!isAdded()) return;

            progressBar.setVisibility(View.GONE);

            if (e != null) {
                Log.e(TAG, "Error fetching history: " + e.getMessage());
                noDataTV.setVisibility(View.VISIBLE);
                noDataTV.setText("Error loading history. Check connection.");
                return;
            }

            if (scans == null || scans.isEmpty()) {
                noDataTV.setVisibility(View.VISIBLE);
                historyRV.setVisibility(View.GONE);
                btnDeleteAll.setVisibility(View.GONE);
            } else {
                Log.d(TAG, "Scans loaded: " + scans.size());
                scanList.clear();
                scanList.addAll(scans);
                adapter.notifyDataSetChanged();
                historyRV.setVisibility(View.VISIBLE);
                noDataTV.setVisibility(View.GONE);
                btnDeleteAll.setVisibility(View.VISIBLE);
            }
        });
    }

    private void setupSwipeToDelete() {
        ItemTouchHelper.SimpleCallback callback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {

            @Override
            public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                Scan deletedScan = scanList.get(position);

                scanList.remove(position);
                adapter.notifyItemRemoved(position);

                if (scanList.isEmpty()) {
                    historyRV.setVisibility(View.GONE);
                    noDataTV.setVisibility(View.VISIBLE);
                    btnDeleteAll.setVisibility(View.GONE);
                }

                Snackbar snackbar = Snackbar.make(historyRV, "Scan șters", Snackbar.LENGTH_LONG)
                        .setAction("Anulează", v -> {
                            scanList.add(position, deletedScan);
                            adapter.notifyItemInserted(position);
                            historyRV.setVisibility(View.VISIBLE);
                            noDataTV.setVisibility(View.GONE);
                            btnDeleteAll.setVisibility(View.VISIBLE);
                        });

                snackbar.addCallback(new Snackbar.Callback() {
                    @Override
                    public void onDismissed(Snackbar sb, int event) {
                        if (event != DISMISS_EVENT_ACTION) {
                            deletedScan.deleteInBackground(e -> {
                                if (e != null) Log.e(TAG, "Delete error: " + e.getMessage());
                            });
                        }
                    }
                });

                snackbar.show();
            }

            @Override
            public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView recyclerView,
                                    @NonNull RecyclerView.ViewHolder viewHolder, float dX, float dY,
                                    int actionState, boolean isCurrentlyActive) {
                View itemView = viewHolder.itemView;

                Paint paint = new Paint();
                paint.setColor(Color.parseColor("#EF5350"));
                c.drawRect(itemView.getRight() + dX, itemView.getTop(),
                        itemView.getRight(), itemView.getBottom(), paint);

                Drawable icon = ContextCompat.getDrawable(requireContext(), android.R.drawable.ic_menu_delete);
                if (icon != null) {
                    int iconMargin = (itemView.getHeight() - icon.getIntrinsicHeight()) / 2;
                    int iconTop = itemView.getTop() + iconMargin;
                    int iconLeft = itemView.getRight() - iconMargin - icon.getIntrinsicWidth();
                    icon.setBounds(iconLeft, iconTop, iconLeft + icon.getIntrinsicWidth(), iconTop + icon.getIntrinsicHeight());
                    icon.setTint(Color.WHITE);
                    icon.draw(c);
                }

                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
            }
        };

        new ItemTouchHelper(callback).attachToRecyclerView(historyRV);
    }

    private void showDeleteAllDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Șterge tot istoricul")
                .setMessage("Ești sigur că vrei să ștergi toate scanările? Această acțiune nu poate fi anulată.")
                .setPositiveButton("Șterge tot", (dialog, which) -> deleteAll())
                .setNegativeButton("Anulează", null)
                .show();
    }

    private void deleteAll() {
        List<Scan> toDelete = new ArrayList<>(scanList);

        scanList.clear();
        adapter.notifyDataSetChanged();
        historyRV.setVisibility(View.GONE);
        noDataTV.setVisibility(View.VISIBLE);
        btnDeleteAll.setVisibility(View.GONE);

        ParseObject.deleteAllInBackground(toDelete, e -> {
            if (!isAdded()) return;
            if (e != null) {
                Log.e(TAG, "Delete all error: " + e.getMessage());
                Snackbar.make(requireView(), "Eroare la ștergere. Încearcă din nou.", Snackbar.LENGTH_SHORT).show();
            }
        });
    }
}
