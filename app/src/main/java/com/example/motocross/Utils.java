package com.example.motocross;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.Toast;

import com.example.motocross.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Objects;

public class Utils {

    public interface AdminCallback {
        void onResult(boolean isAdmin);
    }

    // Shows a small message at the bottom of the screen
    public static void toast(Context context, String msg) {
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
    }

    // Shows a price like "$699.99" (change "$" here if you use another currency)
    public static String price(double value) {
        return String.format(java.util.Locale.US, "$%.2f", value);
    }

    // Asks the database: is the logged in user an admin?
    public static void checkAdmin(AdminCallback callback) {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            callback.onResult(false);
            return;
        }
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        FirebaseFirestore.getInstance().collection("users").document(uid).get()
                .addOnSuccessListener(doc -> callback.onResult(Objects.equals(doc.getBoolean("isAdmin"), true)))
                .addOnFailureListener(e -> callback.onResult(false));
    }

    // EFFECT 1: screen fades in
    public static void fadeIn(View view) {
        view.startAnimation(AnimationUtils.loadAnimation(view.getContext(), R.anim.fade_in));
    }

    // EFFECT 2: button shrinks a little when you press it
    @SuppressLint("ClickableViewAccessibility")
    public static void pressEffect(View view) {
        view.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    v.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).start();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                    break;
            }
            return false; // false = the normal click still works
        });
    }
}
