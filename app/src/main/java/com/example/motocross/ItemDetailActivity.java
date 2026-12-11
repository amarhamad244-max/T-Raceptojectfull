package com.example.motocross;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.motocross.databinding.ActivityItemDetailBinding;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class ItemDetailActivity extends AppCompatActivity {

    private ActivityItemDetailBinding b;
    private final CollectionReference col = FirebaseFirestore.getInstance().collection("items");
    private String id = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityItemDetailBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        Utils.fadeIn(b.getRoot());

        String extra = getIntent().getStringExtra("id");
        if (extra != null) id = extra;

        Utils.pressEffect(b.btnEdit);
        Utils.pressEffect(b.btnDelete);
        Utils.pressEffect(b.btnReturn);
        b.btnReturn.setOnClickListener(v -> finish());

        // Edit / Delete buttons are only for the admin
        Utils.checkAdmin(isAdmin ->
                b.layoutAdmin.setVisibility(isAdmin ? View.VISIBLE : View.GONE));

        b.btnEdit.setOnClickListener(v ->
                startActivity(new Intent(this, ItemEditActivity.class).putExtra("id", id)));

        b.btnDelete.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Delete this?")
                        .setMessage("This cannot be undone.")
                        .setPositiveButton("Delete", (dialog, which) ->
                                col.document(id).delete().addOnSuccessListener(unused -> {
                                    Utils.toast(this, "Deleted");
                                    finish();
                                }))
                        .setNegativeButton("Cancel", null)
                        .show());
    }

    @Override
    protected void onResume() {
        super.onResume();
        col.document(id).get().addOnSuccessListener(doc -> {
            Item item = doc.toObject(Item.class);
            if (item == null) return;
            b.txtName.setText(item.name);
            b.txtPrice.setText(Utils.price(item.price));
            b.txtDescription.setText(item.description);
            Glide.with(this).load(item.imageUrl)
                    .placeholder(android.R.drawable.ic_menu_gallery).into(b.imgItem);
        });
    }
}
