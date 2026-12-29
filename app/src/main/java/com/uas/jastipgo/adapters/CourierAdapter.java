package com.uas.jastipgo.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.uas.jastipgo.models.CourierModel;
import com.uas.jastipgo.R;

import java.util.List;

public class CourierAdapter extends BaseAdapter {

    private Context context;
    private List<CourierModel> courierList;
    private int selectedPosition = 0;

    public CourierAdapter(Context context, List<CourierModel> courierList) {
        this.context = context;
        this.courierList = courierList;
    }

    public void setSelectedPosition(int position) {
        this.selectedPosition = position;
        notifyDataSetChanged();
    }

    public int getSelectedPosition() {
        return selectedPosition;
    }

    @Override
    public int getCount() {
        return courierList.size();
    }

    @Override
    public Object getItem(int position) {
        return courierList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        CourierModel courier = courierList.get(position);
        boolean isSelected = (position == selectedPosition);

        int layoutRes = isSelected ? R.layout.selected_courier_layout : R.layout.unselected_courier_layout;
        View view = LayoutInflater.from(context).inflate(layoutRes, parent, false);

        TextView tvName = view.findViewById(R.id.textView121);
        TextView tvDays = view.findViewById(R.id.textView123);
        TextView tvPrice = view.findViewById(R.id.textView120);

        if (tvName != null) tvName.setText(courier.getName());
        if (tvDays != null) tvDays.setText(courier.getEstimation());
        if (tvPrice != null) tvPrice.setText(courier.getPrice());

        return view;
    }
}
