package com.example.motocross;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AnimationUtils;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.motocross.R;
import com.example.motocross.databinding.ActivityItemListBinding;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

// One screen used for bikes, parts AND cleaning products.
public class ItemListActivity extends AppCompatActivity {

    private ActivityItemListBinding b;
    private String type = "bike";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityItemListBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        Utils.fadeIn(b.getRoot());

        String t = getIntent().getStringExtra("type");
        if (t != null) type = t;
        b.txtTitle.setText(getIntent().getStringExtra("title"));

        b.recycler.setLayoutManager(new LinearLayoutManager(this));
        // EFFECT 3: list items slide up one by one
        b.recycler.setLayoutAnimation(
                AnimationUtils.loadLayoutAnimation(this, R.anim.layout_slide_up));

        // The "+" button is only for the admin
        Utils.pressEffect(b.fabAdd);
        Utils.pressEffect(b.btnReturn);
        b.btnReturn.setOnClickListener(v -> finish());
        Utils.checkAdmin(isAdmin ->
                b.fabAdd.setVisibility(isAdmin ? View.VISIBLE : View.GONE));

        b.fabAdd.setOnClickListener(v ->
                startActivity(new Intent(this, ItemEditActivity.class).putExtra("type", type)));
    }

    // Reload every time we come back to this screen (after adding / editing)
    @Override
    protected void onResume() {
        super.onResume();
        loadItems();
    }

    private void loadItems() {
        FirebaseFirestore.getInstance().collection("items")
                .whereEqualTo("type", type).get()
                .addOnSuccessListener(result -> {
                    List<Item> list = new ArrayList<>();
                    for (DocumentSnapshot d : result.getDocuments()) {
                        Item item = d.toObject(Item.class);
                        if (item != null) {
                            item.id = d.getId();
                            list.add(item);
                        }
                    }
                    b.txtEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
                    b.recycler.setAdapter(new ItemAdapter(list, item ->
                            startActivity(new Intent(this, ItemDetailActivity.class)
                                    .putExtra("id", item.id))));
                    b.recycler.scheduleLayoutAnimation();
                })
                .addOnFailureListener(e -> Utils.toast(this, "Error: " + e.getMessage()));
    }
}
