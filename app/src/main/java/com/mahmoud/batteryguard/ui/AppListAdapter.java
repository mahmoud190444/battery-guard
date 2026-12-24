package com.mahmoud.batteryguard.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.mahmoud.batteryguard.R;
import com.mahmoud.batteryguard.util.UsageHelper;

import java.util.ArrayList;
import java.util.List;

public class AppListAdapter extends RecyclerView.Adapter<AppListAdapter.VH> {

    public interface Listener {
        void onStop(UsageHelper.AppUsage item);
    }

    private final List<UsageHelper.AppUsage> items = new ArrayList<>();
    private final Listener listener;

    public AppListAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<UsageHelper.AppUsage> list) {
        items.clear();
        if (list != null) {
            items.addAll(list);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cleanup, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        UsageHelper.AppUsage item = items.get(position);
        holder.label.setText(item.label);
        holder.icon.setImageDrawable(item.icon);
        long minutes = item.fgMillis / 60000L;
        String sub;
        if (minutes >= 60) {
            sub = (minutes / 60) + " س " + (minutes % 60) + " د في المقدمة · " + item.launches + " فتحة";
        } else {
            sub = minutes + " دقيقة في المقدمة · " + item.launches + " فتحة";
        }
        holder.sub.setText(sub);
        holder.stop.setOnClickListener(v -> {
            if (listener != null) {
                listener.onStop(item);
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
        final TextView sub;
        final MaterialButton stop;

        VH(View v) {
            super(v);
            icon = v.findViewById(R.id.iv_icon);
            label = v.findViewById(R.id.tv_label);
            sub = v.findViewById(R.id.tv_sub);
            stop = v.findViewById(R.id.btn_stop);
        }
    }
}
