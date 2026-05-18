package mta.computers.taskmanagerapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

public class TipsAdapter extends ArrayAdapter<TipsActivity.Tip> {

    public TipsAdapter(Context context, List<TipsActivity.Tip> tips) {
        super(context, 0, tips);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_tip, parent, false);
        }
        TipsActivity.Tip tip = getItem(position);
        if (tip != null) {
            ((TextView) convertView.findViewById(R.id.idTVTipTitle)).setText(tip.title);
            ((TextView) convertView.findViewById(R.id.idTVTipBody)).setText(tip.body);
        }
        return convertView;
    }
}
