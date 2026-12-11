package com.example.motocross;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.motocross.databinding.RowBookingBinding;

import java.util.List;

// Shows the list of bookings (the admin also gets the status buttons)
public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.VH> {

    public interface OnStatusChange {
        void onChange(Booking booking, String newStatus);
    }

    private final List<Booking> items;
    private final boolean isAdmin;
    private final OnStatusChange listener;

    public BookingAdapter(List<Booking> items, boolean isAdmin, OnStatusChange listener) {
        this.items = items;
        this.isAdmin = isAdmin;
        this.listener = listener;
    }

    static class VH extends RecyclerView.ViewHolder {
        final RowBookingBinding b;

        VH(RowBookingBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(RowBookingBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Booking x = items.get(position);

        String text = x.service + "\nBike: " + x.bike + "\nDate: " + x.date + "\nNote: " + x.note;
        if (isAdmin) text += "\nUser: " + x.userEmail;
        h.b.txtInfo.setText(text);
        h.b.txtStatus.setText("● " + x.status);

        h.b.layoutAdmin.setVisibility(isAdmin ? View.VISIBLE : View.GONE);
        h.b.btnAccept.setOnClickListener(v -> listener.onChange(x, "Accepted"));
        h.b.btnDone.setOnClickListener(v -> listener.onChange(x, "Done"));
        h.b.btnReject.setOnClickListener(v -> listener.onChange(x, "Rejected"));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }
}
