package mta.computers.taskmanagerapp;

import android.content.Context;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.parse.ParseFile;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ScanAdapter extends RecyclerView.Adapter<ScanAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Scan scan);
    }

    private final Context context;
    private final List<Scan> scanList;
    private OnItemClickListener clickListener;

    public ScanAdapter(Context context, List<Scan> scanList) {
        this.context = context;
        this.scanList = scanList;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.clickListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_scan, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Scan scan = scanList.get(position);
        holder.tvResult.setText(scan.getResult());
        holder.tvConfidence.setText(String.format(Locale.getDefault(), "Confidence: %.1f%%", scan.getConfidence()));
        
        Date createdAt = scan.getCreatedAt();
        if (createdAt == null) {
            createdAt = new Date();
        }
        
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
        holder.tvDate.setText(sdf.format(createdAt));

        // Fix: Încărcare imagine chiar și pentru fișierele locale nesincronizate
        ParseFile image = scan.getImage();
        if (image != null && image.getUrl() != null) {
            Glide.with(context)
                    .load(image.getUrl())
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_gallery)
                    .into(holder.ivImage);
        }

        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) clickListener.onItemClick(scan);
        });

        // UI Feedback pentru rezultat
        if ("REAL".equalsIgnoreCase(scan.getResult())) {
            holder.tvResult.setTextColor(Color.parseColor("#2E7D32")); // Green
            holder.statusIndicator.setBackgroundColor(Color.parseColor("#2E7D32"));
        } else {
            holder.tvResult.setTextColor(Color.parseColor("#C62828")); // Red
            holder.statusIndicator.setBackgroundColor(Color.parseColor("#C62828"));
        }
    }

    @Override
    public int getItemCount() {
        return scanList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvResult, tvConfidence, tvDate;
        View statusIndicator;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.idIVScanImage);
            tvResult = itemView.findViewById(R.id.idTVScanResult);
            tvConfidence = itemView.findViewById(R.id.idTVScanConfidence);
            tvDate = itemView.findViewById(R.id.idTVScanDate);
            statusIndicator = itemView.findViewById(R.id.idViewStatusIndicator);
        }
    }
}
