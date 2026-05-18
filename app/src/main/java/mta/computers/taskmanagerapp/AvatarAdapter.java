package mta.computers.taskmanagerapp;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class AvatarAdapter extends RecyclerView.Adapter<AvatarAdapter.ViewHolder> {

    public interface OnAvatarClickListener {
        void onAvatarClick(int index);
    }

    private final Context context;
    private final String[] emojis;
    private final String[] colors;
    private int selectedIndex;
    private final OnAvatarClickListener listener;

    public AvatarAdapter(Context context, String[] emojis, String[] colors, int selectedIndex, OnAvatarClickListener listener) {
        this.context = context;
        this.emojis = emojis;
        this.colors = colors;
        this.selectedIndex = selectedIndex;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_avatar, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.tvEmoji.setText(emojis[position]);

        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(Color.parseColor(colors[position]));

        if (position == selectedIndex) {
            bg.setStroke(6, Color.parseColor("#6750A4"));
        } else {
            bg.setStroke(0, Color.TRANSPARENT);
        }
        holder.tvEmoji.setBackground(bg);

        holder.itemView.setOnClickListener(v -> {
            int old = selectedIndex;
            selectedIndex = holder.getAdapterPosition();
            notifyItemChanged(old);
            notifyItemChanged(selectedIndex);
            listener.onAvatarClick(selectedIndex);
        });
    }

    @Override
    public int getItemCount() {
        return emojis.length;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvEmoji;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEmoji = itemView.findViewById(R.id.idTVEmoji);
        }
    }
}
