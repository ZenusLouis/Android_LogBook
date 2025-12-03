package com.example.contactdatabase.ui;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import com.example.contactdatabase.R;

public class AddContactDialog extends DialogFragment {

    public interface OnSaveListener {
        void onSave(String name, String phone, int avatarResId);
    }

    private final OnSaveListener onSaveListener;

    private final String[] avatarNames = new String[]{
            "Red", "Purple", "Blue", "Green", "Amber"
    };

    private final int[] avatarResIds = new int[]{
            R.drawable.avatar1,
            R.drawable.avatar2,
            R.drawable.avatar3,
            R.drawable.avatar4,
            R.drawable.avatar5
    };

    public AddContactDialog(OnSaveListener onSaveListener) {
        this.onSaveListener = onSaveListener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Context ctx = requireContext();
        LayoutInflater inflater = LayoutInflater.from(ctx);
        View v = inflater.inflate(R.layout.dialog_add_contact, null, false);

        EditText edtName = v.findViewById(R.id.edtName);
        EditText edtPhone = v.findViewById(R.id.edtPhone);
        Spinner spn = v.findViewById(R.id.spnAvatar);
        Button btnCancel = v.findViewById(R.id.btnCancel);
        Button btnSave = v.findViewById(R.id.btnSave);

        // Spinner avatar
        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(ctx,
                        android.R.layout.simple_spinner_dropdown_item,
                        avatarNames);
        spn.setAdapter(adapter);

        AlertDialog dialog = new AlertDialog.Builder(ctx)
                .setTitle(R.string.add_contact)
                .setView(v)
                .create();

        btnCancel.setOnClickListener(view -> dialog.dismiss());

        btnSave.setOnClickListener(view -> {
            String name = edtName.getText().toString().trim();
            String phone = edtPhone.getText().toString().trim();
            int pos = spn.getSelectedItemPosition();
            if (pos < 0 || pos >= avatarResIds.length) {
                pos = 0;
            }
            int avatarResId = avatarResIds[pos];

            boolean valid = true;

            // Validate name
            if (name.isEmpty()) {
                edtName.setError("Please enter full name");
                valid = false;
            } else {
                edtName.setError(null);
            }

            // Validate phone: không rỗng + 9–11 chữ số, bắt đầu bằng 0
            if (phone.isEmpty()) {
                edtPhone.setError("Please enter phone number");
                valid = false;
            } else if (!phone.matches("0\\d{8,10}")) {
                edtPhone.setError("Invalid phone number");
                valid = false;
            } else {
                edtPhone.setError(null);
            }

            if (!valid) {
                return;
            }

            if (onSaveListener != null) {
                onSaveListener.onSave(name, phone, avatarResId);
            }
            dialog.dismiss();
        });

        return dialog;
    }
}
