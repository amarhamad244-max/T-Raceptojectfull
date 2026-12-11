package com.example.motocross;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

import com.example.motocross.databinding.ActivityLoginBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding b;
    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private boolean signUpMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Already logged in? Skip this screen.
        if (auth.getCurrentUser() != null) {
            goHome();
            return;
        }

        b = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        Utils.fadeIn(b.getRoot());
        Utils.pressEffect(b.btnMain);

        // Switch between Login and Sign Up
        b.txtSwitch.setOnClickListener(v -> {
            signUpMode = !signUpMode;
            b.btnMain.setText(signUpMode ? "Sign Up" : "Login");
            b.txtSwitch.setText(signUpMode ? "Already have an account? Login" : "No account? Sign Up");
        });

        b.btnMain.setOnClickListener(v -> {
            String email = b.edtEmail.getText().toString().trim();
            String pass = b.edtPassword.getText().toString();
            if (email.isEmpty() || pass.length() < 6) {
                Utils.toast(this, "Enter an email and a password with 6+ characters");
                return;
            }
            if (signUpMode) signUp(email, pass);
            else login(email, pass);
        });
    }

    private void login(String email, String pass) {
        auth.signInWithEmailAndPassword(email, pass)
                .addOnSuccessListener(result -> goHome())
                .addOnFailureListener(e -> {
                    Log.e("LoginActivity", "Login failed: " + e.getMessage(), e);
                    Utils.toast(this, "Login failed: " + e.getLocalizedMessage());
                });
    }

    private void signUp(String email, String pass) {
        auth.createUserWithEmailAndPassword(email, pass)
                .addOnSuccessListener(result -> {
                    if (result.getUser() == null) return;
                    String uid = result.getUser().getUid();
                    HashMap<String, Object> data = new HashMap<>();
                    data.put("email", email);
                    data.put("isAdmin", false);
                    FirebaseFirestore.getInstance().collection("users").document(uid).set(data)
                            .addOnSuccessListener(v -> goHome())
                            .addOnFailureListener(e -> {
                                Log.e("LoginActivity", "Firestore user save failed: " + e.getMessage(), e);
                                goHome();
                            });
                })
                .addOnFailureListener(e -> {
                    Log.e("LoginActivity", "Sign up failed: " + e.getMessage(), e);
                    if (e instanceof FirebaseAuthUserCollisionException) {
                        login(email, pass);
                    } else {
                        Utils.toast(this, "Sign up failed: " + e.getLocalizedMessage());
                    }
                });
    }

    private void goHome() {
        startActivity(new Intent(this, HomeActivity.class));
        finish();
    }
}
