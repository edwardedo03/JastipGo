package com.uas.jastipgo.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.uas.jastipgo.models.HaulModel;
import com.uas.jastipgo.R;

import java.util.List;

public class HaulAdapter {
    private final List<HaulModel> haulList;

    public HaulAdapter(List<HaulModel> haulList) {
        this.haulList = haulList;
    }

    public void attachTo(LinearLayout container) {
        LayoutInflater inflater = LayoutInflater.from(container.getContext());
        container.removeAllViews();
        for (HaulModel haul : haulList) {
            View item = inflater.inflate(R.layout.haul_item_layout, container, false);
            ((TextView) item.findViewById(R.id.tvHaulTitle)).setText(haul.getTitle());
            ((TextView) item.findViewById(R.id.tvHaulDescription)).setText(haul.getDescription());
            ((TextView) item.findViewById(R.id.tvHaulLocation)).setText(haul.getLocation());
            ((TextView) item.findViewById(R.id.tvHaulItems)).setText(haul.getItemCount());
            container.addView(item);
        }
    }
}
