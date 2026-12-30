package com.uas.jastipgo.jastiper.fragments;

import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ImageView;
import android.widget.TextView;

import com.uas.jastipgo.NotificationActivity;
import com.uas.jastipgo.R;
import com.uas.jastipgo.models.BuyerRequestModel;
import com.uas.jastipgo.repositories.BuyerRequestRepository;
import com.uas.jastipgo.models.TripModel;
import com.uas.jastipgo.database.DatabaseHelper;
import com.uas.jastipgo.repositories.TripRepository;
import com.uas.jastipgo.utils.SessionManager;
import com.uas.jastipgo.utils.LocalImageStorage;
import com.uas.jastipgo.jastiper.activities.JastiperCreateTripActivity;
import com.uas.jastipgo.jastiper.activities.JastiperEditTripActivity;
import com.uas.jastipgo.jastiper.activities.JastiperMyTripsActivity;
import com.uas.jastipgo.jastiper.activities.JastiperTripDetailActivity;
import com.uas.jastipgo.jastiper.activities.JastiperMainActivity;
import com.uas.jastipgo.jastiper.activities.JastiperRequestDetailActivity;
import com.uas.jastipgo.jastiper.activities.JastiperRequestDetailActivity;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link JastiperHomeFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class JastiperHomeFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public JastiperHomeFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment JastiperHomeFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static JastiperHomeFragment newInstance(String param1, String param2) {
        JastiperHomeFragment fragment = new JastiperHomeFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_jastiper_home, container, false);
        LinearLayout createTrip = view.findViewById(R.id.linearLayout4);
        createTrip.setOnClickListener(v -> startActivity(new Intent(requireContext(), JastiperCreateTripActivity.class)));
        View notifications = view.findViewById(R.id.imageView8);
        notifications.setOnClickListener(v -> startActivity(new Intent(requireContext(), NotificationActivity.class)));

        // Struk diunggah per pesanan, jadi kartu ini membuka tab Pesanan
        View cardUploadStruk = view.findViewById(R.id.cardUploadStruk);
        if (cardUploadStruk != null) {
            cardUploadStruk.setOnClickListener(v -> openOrderTab());
        }
        View cardReplyRequest = view.findViewById(R.id.cardReplyRequest);
        if (cardReplyRequest != null) {
            cardReplyRequest.setOnClickListener(v -> openRequestTab());
        }
        TextView btnMoreRequests = view.findViewById(R.id.textView17);
        if (btnMoreRequests != null) {
            btnMoreRequests.setOnClickListener(v -> openRequestTab());
        }
        TextView btnManageTrips = view.findViewById(R.id.textView16);
        if (btnManageTrips != null) {
            btnManageTrips.setOnClickListener(v -> startActivity(
                    new Intent(requireContext(), JastiperMyTripsActivity.class)));
        }

        SessionManager session = new SessionManager(requireContext());
        List<TripModel> trips = session.isJastiper()
                ? new TripRepository(new DatabaseHelper(requireContext())).getTripsByJastiper(session.getUserId())
                : java.util.Collections.emptyList();
        LinearLayout tripsContainer = view.findViewById(R.id.containerTrips);
//        tripsContainer.removeAllViews();

        int limit = Math.min(trips.size(), 3);
        for (int i = 0; i < limit; i ++) {
            TripModel trip = trips.get(i);
            String JastipDepartureReturn = dateFormatInterface(trip.getDepartureDate()) + " — " + dateFormatInterface(trip.getReturnDate());

            View item = getLayoutInflater().inflate(R.layout.jastiper_home_trip_layout, tripsContainer, false);
            ((TextView) item.findViewById(R.id.tvDestination)).setText(trip.getDestination());
            ImageView tripImage = item.findViewById(R.id.imageView21);
            java.io.File imageFile = LocalImageStorage.file(requireContext(), trip.getImagePath());
            if (imageFile != null && imageFile.isFile()) tripImage.setImageURI(Uri.fromFile(imageFile));
            else tripImage.setImageDrawable(null);
            ((TextView) item.findViewById(R.id.tvCountry)).setText(trip.getCountry());
            ((TextView) item.findViewById(R.id.tvDuration)).setText(JastipDepartureReturn);
            ((TextView) item.findViewById(R.id.tvDeadline)).setText(getRemainingTime(trip.getJastipDeadline()));
            ((TextView) item.findViewById(R.id.textView22)).setText(String.valueOf(trip.getQuotaCurrent()));
            ((TextView) item.findViewById(R.id.textView25)).setText(String.valueOf(trip.getQuotaMax()));
            item.setOnClickListener(v -> startActivity(new Intent(requireContext(), JastiperTripDetailActivity.class)
                    .putExtra(JastiperTripDetailActivity.EXTRA_TRIP_ID, trip.getId())));
            tripsContainer.addView(item);
        }

        List<BuyerRequestModel> requests = BuyerRequestRepository.getDummyRequests();
        LinearLayout requestsContainer = view.findViewById(R.id.containerRequests);
        for (int i = 0; i < Math.min(3, requests.size()); i++) {
            BuyerRequestModel request = requests.get(i);
            View item = getLayoutInflater().inflate(R.layout.jastiper_home_request_layout, requestsContainer, false);
            ((TextView) item.findViewById(R.id.textView162)).setText(request.getProductName());
            ((TextView) item.findViewById(R.id.textView163)).setText(request.getBuyerName());
            ((TextView) item.findViewById(R.id.textView165)).setText(request.getCity());
            item.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), JastiperRequestDetailActivity.class);
                intent.putExtra(JastiperRequestDetailActivity.EXTRA_PRODUCT_NAME, request.getProductName());
                intent.putExtra(JastiperRequestDetailActivity.EXTRA_BUYER_NAME, request.getBuyerName());
                intent.putExtra(JastiperRequestDetailActivity.EXTRA_CITY, request.getCity());
                startActivity(intent);
            });
            requestsContainer.addView(item);
        }
        ((TextView) view.findViewById(R.id.textView153)).setText(String.valueOf(requests.size()));
        return view;
    }

    private String dateFormatInterface(String dbDate) {
        if (dbDate == null || dbDate.isEmpty()) {
            return "";
        }

        // ke db format dlu supaya dari string jadi Date
        SimpleDateFormat dbFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        SimpleDateFormat uiFormat = new SimpleDateFormat("dd MMM yyyy", new Locale("id", "ID")); // pakai "dd MMMM yyyy" kalau mau "Desember"

        try {
            Date date = dbFormat.parse(dbDate);
            return date != null ? uiFormat.format(date) : dbDate;
        } catch (ParseException e) {
            return dbDate; // fallback kalau formatnya ternyata sudah beda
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

    private void openOrderTab() {
        if (getActivity() instanceof JastiperMainActivity) {
            ((JastiperMainActivity) getActivity()).openOrderTab();
        }
    }

    private void openRequestTab() {
        if (getActivity() instanceof JastiperMainActivity) {
            ((JastiperMainActivity) getActivity()).openRequestTab();
        }
    }
}
