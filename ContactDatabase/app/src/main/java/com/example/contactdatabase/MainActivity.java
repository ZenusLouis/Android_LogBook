package com.example.contactdatabase;

import android.os.Bundle;
import android.widget.Button;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.contactdatabase.data.Contact;
import com.example.contactdatabase.ui.AddContactDialog;
import com.example.contactdatabase.ui.ContactAdapter;

import java.util.Collections;

public class MainActivity extends AppCompatActivity {

    private MainViewModel vm;
    private ContactAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        vm = new ViewModelProvider(this).get(MainViewModel.class);

        RecyclerView recycler = findViewById(R.id.recycler);
        Button btnAdd = findViewById(R.id.btnAdd);

        adapter = new ContactAdapter(
                Collections.emptyList(),
                contact -> vm.delete(contact)
        );
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);

        vm.getContacts().observe(this, adapter::submit);

        btnAdd.setOnClickListener(v -> openAddDialog());
    }

    private void openAddDialog() {
        AddContactDialog dialog = new AddContactDialog((name, phone, avatar) -> {
            Contact c = new Contact(name, phone, avatar);
            vm.add(c);
        });
        dialog.show(getSupportFragmentManager(), "add");
    }
}
