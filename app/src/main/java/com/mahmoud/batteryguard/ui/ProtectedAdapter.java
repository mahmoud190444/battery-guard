package com.mahmoud.batteryguard.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.mahmoud.batteryguard.R;

import java.util.ArrayList;
import java.util.List;

public class ProtectedAdapter extends RecyclerView.Adapter<ProtectedAdapter.VH> {

    public interface Listener {
        void onToggle(String pkg, boolean on);
    }

    public static class Row {
        public final String pkg;
        public final String label;
        public final android.graphics.drawable.Drawable icon;
        public boolean on;

        public Row(String pkg, String label, android.graphics.drawable.Drawable icon, boolean on) {
            this.pkg = pkg;
            this.label = label;
            this.icon = icon;
            this.on = on;
        }
    }

    private final List<Row> items = new ArrayList<>();
    private final Listener listener;

    public ProtectedAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<Row> rows) {
        items.clear();
        if (rows != null) {
            items.addAll(rows);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_protected, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Row row = items.get(position);
        holder.label.setText(row.label);
        holder.icon.setImageDrawable(row.icon);
        holder.switchView.setOnCheckedChangeListener(null);
        holder.switchView.setChecked(row.on);
        holder.switchView.setOnCheckedChangeListener((buttonView, isChecked) -> {
            row.on = isChecked;
            if (listener != null) {
                listener.onToggle(row.pkg, isChecked);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final ImageView icon;
        final TextView label;
        final SwitchMaterial switchView;

        VH(View v) {
            super(v);
            icon = v.findViewById(R.id.iv_icon);
            label = v.findViewById(R.id.tv_label);
            switchView = v.findViewById(R.id.switch_protect);
        }
    }
}
