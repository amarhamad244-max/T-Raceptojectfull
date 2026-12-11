package com.example.motocross;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;

import androidx.appcompat.app.AppCompatActivity;

import com.example.motocross.databinding.ActivityBookingBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Arrays;
import java.util.Calendar;
import java.util.List;

public class BookingActivity extends AppCompatActivity {

    private ActivityBookingBinding b;
    private String date = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityBookingBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        Utils.fadeIn(b.getRoot());
        Utils.pressEffect(b.btnDate);
        Utils.pressEffect(b.btnSubmit);
        Utils.pressEffect(b.btnReturn);
        b.btnReturn.setOnClickListener(v -> finish());

        // The services the user can pick from. Change this list if you want.
        List<String> services = Arrays.asList("Bike cleaning", "Install a part", "Tune my bike");
        b.spinService.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, services));

        b.btnDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            DatePickerDialog dialog = new DatePickerDialog(
                    this,
                    (view, year, month, day) -> {
                        date = day + "/" + (month + 1) + "/" + year;
                        b.btnDate.setText(date);
                    },
                    c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
            dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000); // no past dates
            dialog.show();
        });

        b.btnSubmit.setOnClickListener(v -> submit());
    }

    private void submit() {
        String bike = b.edtBike.getText().toString().trim();
        if (bike.isEmpty() || date.isEmpty()) {
            Utils.toast(this, "Please enter your bike and pick a date");
            return;
        }
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        DocumentReference ref = FirebaseFirestore.getInstance().collection("bookings").document();
        Booking booking = new Booking(
                ref.getId(),
                user.getUid(),
                user.getEmail() != null ? user.getEmail() : "",
                b.spinService.getSelectedItem().toString(),
                bike,
                date,
                b.edtNote.getText().toString().trim(),
                "Pending");

        ref.set(booking)
                .addOnSuccessListener(unused -> {
                    Utils.toast(this, "Booking sent!");
                    finish();
                })
                .addOnFailureListener(e -> Utils.toast(this, "Error: " + e.getMessage()));
    }
}
