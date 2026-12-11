package com.example.motocross;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.motocross.databinding.ItemRowBinding;

import java.util.List;

// Shows the list of bikes / parts / cleaning products
public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.VH> {

    public interface OnItemClick {
        void onClick(Item item);
    }

    private final List<Item> items;
    private final OnItemClick listener;

    public ItemAdapter(List<Item> items, OnItemClick listener) {
        this.items = items;
        this.listener = listener;
    }

    static class VH extends RecyclerView.ViewHolder {
        final ItemRowBinding b;

        VH(ItemRowBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemRowBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Item item = items.get(position);
        h.b.txtName.setText(item.name);
        h.b.txtType.setText(item.type);
        h.b.txtPrice.setText(Utils.price(item.price));
        Glide.with(h.b.imgItem).load(item.imageUrl)
                .placeholder(android.R.drawable.ic_menu_gallery).into(h.b.imgItem);
        h.b.getRoot().setOnClickListener(v -> listener.onClick(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }
}
