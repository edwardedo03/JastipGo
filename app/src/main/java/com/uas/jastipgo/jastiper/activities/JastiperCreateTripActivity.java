package com.uas.jastipgo.jastiper.activities;

import android.os.Bundle;
import android.app.DatePickerDialog;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.uas.jastipgo.R;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class JastiperCreateTripActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_jastiper_create_trip);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        findViewById(R.id.btnBack).setOnClickListener(view -> finish());

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy", new Locale("id", "ID"));
        for (int id : new int[]{R.id.etDepartureDate, R.id.etReturnDate, R.id.etJastipDeadline}) {
            EditText dateField = findViewById(id);
            dateField.setOnClickListener(view -> {
                Calendar date = Calendar.getInstance();
                new DatePickerDialog(this, (picker, year, month, day) -> {
                    date.set(year, month, day);
                    dateField.setText(dateFormat.format(date.getTime()));
                }, date.get(Calendar.YEAR), date.get(Calendar.MONTH), date.get(Calendar.DAY_OF_MONTH)).show();
            });
        }

        findViewById(R.id.btnNext).setOnClickListener(view ->
                startActivity(new android.content.Intent(this, JastiperCreateTripAddProductsActivity.class)));
    }
}
