package com.example.contactdatabase.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.contactdatabase.R;
import com.example.contactdatabase.data.Contact;

import java.util.ArrayList;
import java.util.List;

public class ContactAdapter extends RecyclerView.Adapter<ContactAdapter.VH> {

    public interface OnDeleteListener {
        void onDelete(Contact contact);
    }

    private List<Contact> items;
    private final OnDeleteListener onDeleteListener;

    public ContactAdapter(List<Contact> items, OnDeleteListener onDeleteListener) {
        this.items = (items != null) ? items : new ArrayList<>();
        this.onDeleteListener = onDeleteListener;
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView img;
        TextView name;
        TextView phone;
        ImageView btnDelete;

        VH(@NonNull View v) {
            super(v);
            img = v.findViewById(R.id.imgAvatar);
            name = v.findViewById(R.id.txtName);
            phone = v.findViewById(R.id.txtPhone);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_contact, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Contact c = items.get(position);
        holder.img.setImageResource(c.getAvatarResId());
        holder.name.setText(c.getName());
        holder.phone.setText(c.getPhone());
        holder.btnDelete.setOnClickListener(view -> {
            if (onDeleteListener != null) {
                onDeleteListener.onDelete(c);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public void submit(List<Contact> list) {
        this.items = (list != null) ? list : new ArrayList<>();
        notifyDataSetChanged();
    }
}
