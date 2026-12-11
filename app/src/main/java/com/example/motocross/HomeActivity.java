package com.example.motocross;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.example.motocross.databinding.ActivityHomeBinding;
import com.google.firebase.auth.FirebaseAuth;

public class HomeActivity extends AppCompatActivity {

    private ActivityHomeBinding b;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        Utils.fadeIn(b.getRoot());

        View[] buttons = {b.btnBikes, b.btnParts, b.btnCleaning, b.btnBook,
                b.btnMyBookings, b.btnAllBookings, b.btnLogout, b.btnReturn};
        for (View button : buttons) {
            Utils.pressEffect(button);
        }

        b.btnReturn.setOnClickListener(v -> finish());

        b.btnBikes.setOnClickListener(v -> openList("bike", "Motocross Bikes"));
        b.btnParts.setOnClickListener(v -> openList("part", "Bike Parts"));
        b.btnCleaning.setOnClickListener(v -> openList("cleaning", "Cleaning Products"));

        b.btnBook.setOnClickListener(v ->
                startActivity(new Intent(this, BookingActivity.class)));

        b.btnMyBookings.setOnClickListener(v ->
                startActivity(new Intent(this, BookingsActivity.class).putExtra("all", false)));

        b.btnAllBookings.setOnClickListener(v ->
                startActivity(new Intent(this, BookingsActivity.class).putExtra("all", true)));

        b.btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        // Only the admin sees the extra button
        Utils.checkAdmin(isAdmin -> {
            if (isAdmin) {
                b.btnAllBookings.setVisibility(View.VISIBLE);
                b.txtRole.setText("Logged in as ADMIN");
            }
        });
    }

    private void openList(String type, String title) {
        startActivity(new Intent(this, ItemListActivity.class)
                .putExtra("type", type)
                .putExtra("title", title));
    }
}
