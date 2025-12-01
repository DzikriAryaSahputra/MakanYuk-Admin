package activities; // Pastikan package name Anda benar

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.makanyukadmin.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class AdminLoginActivity extends AppCompatActivity {

    private EditText editTextEmail, editTextPassword;
    private Button buttonLoginAdmin;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_login);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        editTextEmail = findViewById(R.id.editTextEmailAdmin);
        editTextPassword = findViewById(R.id.editTextPasswordAdmin);
        buttonLoginAdmin = findViewById(R.id.buttonLoginAdmin);

        buttonLoginAdmin.setOnClickListener(v -> loginAdmin());
    }

    private void loginAdmin() {
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        if (email.isEmpty()) {
            editTextEmail.setError("Email tidak boleh kosong");
            editTextEmail.requestFocus();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            editTextEmail.setError("Format email tidak valid");
            editTextEmail.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            editTextPassword.setError("Password tidak boleh kosong");
            editTextPassword.requestFocus();
            return;
        }

        // 1. Lakukan login seperti biasa
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // 2. Jika login berhasil, cek rolenya di Firestore
                        checkAdminRole(mAuth.getCurrentUser().getUid());
                    } else {
                        // Jika login gagal (email/password salah)
                        Toast.makeText(AdminLoginActivity.this, "Login Gagal: Email atau Password salah.", Toast.LENGTH_LONG).show();
                    }
                });
    }

    // Di dalam file AdminLoginActivity.java

    private void checkAdminRole(String userId) {
        db.collection("users").document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String role = documentSnapshot.getString("role");

                        if ("admin".equals(role)) {
                            // 1. Tampilkan "Login Berhasil"
                            Toast.makeText(AdminLoginActivity.this, "Login Admin Berhasil!", Toast.LENGTH_SHORT).show();

                            // --- TAMBAHKAN 3 BARIS KODE INI ---
                            // 2. Buat perintah pindah halaman
                            Intent intent = new Intent(AdminLoginActivity.this, AdminMainActivity.class);
                            // 3. Mulai halaman baru
                            startActivity(intent);
                            // 4. Tutup halaman login agar tidak bisa kembali
                            finish();
                            // ---------------------------------

                        } else {
                            // Jika rolenya "pelanggan"
                            Toast.makeText(AdminLoginActivity.this, "Gagal: Anda tidak memiliki hak akses Admin.", Toast.LENGTH_LONG).show();
                            mAuth.signOut();
                        }
                    } else {
                        // Jika dokumen user tidak ditemukan
                        Toast.makeText(AdminLoginActivity.this, "Gagal: Data pengguna tidak ditemukan.", Toast.LENGTH_LONG).show();
                        mAuth.signOut();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(AdminLoginActivity.this, "Error: Gagal memverifikasi data.", Toast.LENGTH_SHORT).show();
                    mAuth.signOut();
                });
    }
}