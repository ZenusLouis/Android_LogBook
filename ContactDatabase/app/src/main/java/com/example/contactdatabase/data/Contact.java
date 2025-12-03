package com.example.contactdatabase.data;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "contacts")
public class Contact {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String name;
    private String phone;
    private int avatarResId;

    public Contact(int id, String name, String phone, int avatarResId) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.avatarResId = avatarResId;
    }

    @Ignore
    public Contact(String name, String phone, int avatarResId) {
        this(0, name, phone, avatarResId);
    }

    // Getters / Setters
    public int getId() {
        return id;
    }

    public void setId(int id) { // Room sẽ set lại sau khi insert
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public int getAvatarResId() {
        return avatarResId;
    }

    public void setAvatarResId(int avatarResId) {
        this.avatarResId = avatarResId;
    }
}
