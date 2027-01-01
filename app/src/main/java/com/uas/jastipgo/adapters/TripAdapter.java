package com.uas.jastipgo.adapters;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.uas.jastipgo.R;
import com.uas.jastipgo.models.TripModel;
import com.uas.jastipgo.utils.LocalImageStorage;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class TripAdapter extends RecyclerView.Adapter<TripAdapter.TripViewHolder> {

    private List<TripModel> tripList;
    private OnTripClickListener listener;

    public interface OnTripClickListener {
        void onTripClick(TripModel trip);
    }

    public TripAdapter(List<TripModel> tripList, OnTripClickListener listener) {
        this.tripList = tripList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TripViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.home_trip_layout, parent, false);
        return new TripViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TripViewHolder holder, int position) {
        TripModel trip = tripList.get(position);
        holder.tvDestination.setText(trip.getDestination());
        holder.tvCountry.setText(trip.getCountry());
        holder.tvQuotaCurrent.setText(String.valueOf(trip.getQuotaCurrent()));
        holder.tvQuotaMax.setText(String.valueOf(trip.getQuotaMax()));
        holder.tvTimeRemaining.setText(getRemainingTime(trip.getJastipDeadline()));
        holder.tvInfo.setText(formatDate(trip.getDepartureDate()) + " - " + formatDate(trip.getReturnDate()));

        if (holder.ivTripImage != null) {
            java.io.File file = LocalImageStorage.file(holder.itemView.getContext(), trip.getImagePath());
            if (file != null && file.isFile()) {
                holder.ivTripImage.setImageURI(Uri.fromFile(file));
            } else {
                holder.ivTripImage.setImageResource(R.drawable.ic_launcher_background);
            }
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTripClick(trip);
            }
        });
    }

    @Override
    public int getItemCount() {
        return tripList.size();
    }

    public static class TripViewHolder extends RecyclerView.ViewHolder {
        ImageView ivTripImage;
        TextView tvDestination, tvCountry, tvTimeRemaining, tvInfo, tvQuotaCurrent, tvQuotaMax;

        public TripViewHolder(@NonNull View itemView) {
            super(itemView);
            ivTripImage = itemView.findViewById(R.id.ivTripImage);
            tvDestination = itemView.findViewById(R.id.textView19);
            tvCountry = itemView.findViewById(R.id.textView24);
            tvTimeRemaining = itemView.findViewById(R.id.tvCountdown);
            tvInfo = itemView.findViewById(R.id.textView21);
            tvQuotaCurrent = itemView.findViewById(R.id.textView22);
            tvQuotaMax = itemView.findViewById(R.id.textView25);
        }
    }

    private String getRemainingTime(String deadlineDbDate) {
        if (deadlineDbDate == null || deadlineDbDate.isEmpty()) {
            return "-";
        }

        // Gabungkan tanggal dari DB dengan jam tutup akhir hari (23:59:59)
        SimpleDateFormat fullFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);

        try {
            Date deadlineDate = fullFormat.parse(deadlineDbDate + " 23:59:59");
            if (deadlineDate == null) return "-";

            long nowMillis = System.currentTimeMillis();
            long diffMillis = deadlineDate.getTime() - nowMillis;

            // Jika waktu sekarang sudah melewati deadline
            if (diffMillis <= 0) {
                return "Sudah ditutup";
            }

            // Hitung total jam dan sisa menitnya
            long hours = TimeUnit.MILLISECONDS.toHours(diffMillis);
            long minutes = TimeUnit.MILLISECONDS.toMinutes(diffMillis) % 60;

            return String.format(Locale.getDefault(), "%d jam %d menit", hours, minutes);

        } catch (ParseException e) {
            return "-";
        }
    }

    private String formatDate(String value) {
        if (value == null) return "-";
        try {
            Date date = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(value);
            return date == null ? value : new SimpleDateFormat("dd MMM yyyy", new Locale("id", "ID")).format(date);
        } catch (ParseException exception) {
            return value;
        }
    }
}
