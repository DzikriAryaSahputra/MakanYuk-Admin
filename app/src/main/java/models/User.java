package models;

import com.google.firebase.firestore.DocumentId;

public class User {

    @DocumentId // Otomatis mengambil ID dokumen dari Firestore
    private String uid;

    private String name;
    private String email;
    private String phone; // Pastikan di database namanya "phone" atau "phoneNumber"

    // Constructor Kosong (Wajib untuk Firestore)
    public User() {
    }

    public User(String uid, String name, String email, String phone) {
        this.uid = uid;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    // Getter & Setter
    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone != null ? phone : "-";
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}