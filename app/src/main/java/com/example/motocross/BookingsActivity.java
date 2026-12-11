package com.example.motocross;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.motocross.databinding.ActivityBookingsBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

// Users see their own bookings. The admin (opening "All Bookings")
// sees everyone's and can change the status.
public class BookingsActivity extends AppCompatActivity {

    private ActivityBookingsBinding b;
    private final CollectionReference col = FirebaseFirestore.getInstance().collection("bookings");
    private boolean showAll = false;
    private boolean isAdmin = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityBookingsBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        Utils.fadeIn(b.getRoot());

        Utils.pressEffect(b.btnReturn);
        b.btnReturn.setOnClickListener(v -> finish());

        showAll = getIntent().getBooleanExtra("all", false);
        b.txtTitle.setText(showAll ? "All Bookings" : "My Bookings");
        b.recycler.setLayoutManager(new LinearLayoutManager(this));

        Utils.checkAdmin(admin -> {
            isAdmin = admin && showAll;
            load();
        });
    }

    private void load() {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) return;
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        Query query;
        if (isAdmin) query = col;
        else query = col.whereEqualTo("userId", uid);

        query.get()
                .addOnSuccessListener(result -> {
                    List<Booking> list = new ArrayList<>();
                    for (DocumentSnapshot d : result.getDocuments()) {
                        Booking booking = d.toObject(Booking.class);
                        if (booking != null) {
                            booking.id = d.getId();
                            list.add(booking);
                        }
                    }
                    b.txtEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
                    b.recycler.setAdapter(new BookingAdapter(list, isAdmin, (booking, status) ->
                            col.document(booking.id).update("status", status)
                                    .addOnSuccessListener(unused -> load())));
                })
                .addOnFailureListener(e -> Utils.toast(this, "Error: " + e.getMessage()));
    }
}
