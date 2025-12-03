package com.example.contactdatabase;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.contactdatabase.data.AppDatabase;
import com.example.contactdatabase.data.Contact;
import com.example.contactdatabase.data.ContactDao;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class MainViewModel extends AndroidViewModel {

    private final ContactDao dao;
    private final LiveData<List<Contact>> contacts;
    private final Executor executor = Executors.newSingleThreadExecutor();

    public MainViewModel(@NonNull Application app) {
        super(app);
        dao = AppDatabase.get(app).contactDao();
        contacts = dao.getAll();
    }

    public LiveData<List<Contact>> getContacts() {
        return contacts;
    }

    public void add(Contact c) {
        executor.execute(() -> dao.insert(c));
    }

    public void delete(Contact c) {
        executor.execute(() -> dao.delete(c));
    }
}
