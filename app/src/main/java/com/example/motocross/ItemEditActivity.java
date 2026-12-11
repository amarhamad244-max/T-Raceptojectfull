package com.example.motocross;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.motocross.databinding.ActivityItemEditBinding;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

// Admin screen: add a new item, or edit an existing one
public class ItemEditActivity extends AppCompatActivity {

    private ActivityItemEditBinding b;
    private final CollectionReference col = FirebaseFirestore.getInstance().collection("items");
    private String id = null;   // null = we are adding a new item
    private String type = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityItemEditBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        Utils.fadeIn(b.getRoot());
        Utils.pressEffect(b.btnSave);
        Utils.pressEffect(b.btnReturn);
        b.btnReturn.setOnClickListener(v -> finish());

        id = getIntent().getStringExtra("id");
        String t = getIntent().getStringExtra("type");
        if (t != null) type = t;

        // Editing? Fill the boxes with the current data.
        if (id != null) {
            b.txtHeader.setText("Edit");
            col.document(id).get().addOnSuccessListener(doc -> {
                Item item = doc.toObject(Item.class);
                if (item == null) return;
                type = item.type;
                b.edtName.setText(item.name);
                b.edtPrice.setText(String.valueOf(item.price));
                b.edtImageUrl.setText(item.imageUrl);
                b.edtDescription.setText(item.description);
            });
        }

        b.btnSave.setOnClickListener(v -> save());
    }

    private void save() {
        String name = b.edtName.getText().toString().trim();
        if (name.isEmpty()) {
            Utils.toast(this, "Please enter a name");
            return;
        }

        double price = 0;
        try {
            price = Double.parseDouble(b.edtPrice.getText().toString().trim());
        } catch (NumberFormatException e) {
            // leave the price as 0
        }

        // New item gets a new id, existing item keeps its id
        DocumentReference ref = (id == null) ? col.document() : col.document(id);

        Item item = new Item(
                ref.getId(),
                type,
                name,
                price,
                b.edtDescription.getText().toString().trim(),
                b.edtImageUrl.getText().toString().trim());

        ref.set(item)
                .addOnSuccessListener(unused -> {
                    Utils.toast(this, "Saved");
                    finish();
                })
                .addOnFailureListener(e -> Utils.toast(this, "Error: " + e.getMessage()));
    }
}
