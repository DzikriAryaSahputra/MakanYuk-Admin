package activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView; // Import SearchView
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.makanyukadmin.R;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

import adapters.UserAdapter;
import models.User;

public class ManageUsersActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private UserAdapter adapter;
    private List<User> userList; // List Utama (Semua Data)
    private FirebaseFirestore db;

    private ProgressBar progressBar;
    private TextView emptyView;
    private ImageView btnBack;
    private SearchView searchView; // Variabel Search

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_users);

        // 1. Inisialisasi Firebase & UI
        db = FirebaseFirestore.getInstance();

        recyclerView = findViewById(R.id.usersRecyclerView);
        progressBar = findViewById(R.id.usersProgressBar);
        emptyView = findViewById(R.id.emptyView);
        btnBack = findViewById(R.id.manageUsersBackBtn);
        searchView = findViewById(R.id.userSearchView); // Hubungkan Search Bar

        // 2. Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        userList = new ArrayList<>();

        adapter = new UserAdapter(this, userList, user -> showDeleteConfirmation(user));
        recyclerView.setAdapter(adapter);

        // 3. Tombol Kembali
        btnBack.setOnClickListener(v -> finish());

        // 4. Ambil Data User
        fetchUsers();

        // 5. LOGIKA SEARCH (PENCARIAN)
        setupSearchListener();
    }

    private void setupSearchListener() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                // Setiap huruf diketik, jalankan filter
                filter(newText);
                return true;
            }
        });
    }

    private void filter(String text) {
        List<User> filteredList = new ArrayList<>();

        for (User item : userList) {
            // Cek apakah Nama ATAU Email mengandung teks yang diketik
            if (item.getName().toLowerCase().contains(text.toLowerCase()) ||
                    item.getEmail().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(item);
            }
        }

        if (filteredList.isEmpty()) {
            // Jika tidak ada hasil pencarian
            // Kita kosongkan adapter tapi jangan tampilkan "emptyView" database kosong
            // Cukup beri tahu adapter list kosong
            adapter.filterList(filteredList);
        } else {
            adapter.filterList(filteredList);
        }
    }

    private void fetchUsers() {
        progressBar.setVisibility(View.VISIBLE);

        db.collection("users")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    progressBar.setVisibility(View.GONE);
                    userList.clear(); // Bersihkan list utama

                    if (!queryDocumentSnapshots.isEmpty()) {
                        List<DocumentSnapshot> list = queryDocumentSnapshots.getDocuments();
                        for (DocumentSnapshot d : list) {
                            User user = d.toObject(User.class);
                            if (user != null) {
                                user.setUid(d.getId());
                                // Cek Role: Jangan tampilkan Admin di list pengguna biasa (Opsional)
                                String role = d.getString("role");
                                if (role == null || !role.equals("admin")) {
                                    userList.add(user);
                                }
                            }
                        }
                        adapter.notifyDataSetChanged();
                        emptyView.setVisibility(View.GONE);
                    } else {
                        emptyView.setVisibility(View.VISIBLE);
                    }
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Gagal mengambil data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void showDeleteConfirmation(User user) {
        new AlertDialog.Builder(this)
                .setTitle("Hapus Pengguna")
                .setMessage("Apakah Anda yakin ingin menghapus pengguna " + user.getName() + "?")
                .setPositiveButton("Hapus", (dialog, which) -> deleteUserFromDatabase(user))
                .setNegativeButton("Batal", null)
                .show();
    }

    private void deleteUserFromDatabase(User user) {
        if (user.getUid() == null) return;

        db.collection("users").document(user.getUid())
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Pengguna berhasil dihapus", Toast.LENGTH_SHORT).show();
                    fetchUsers(); // Refresh data
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Gagal menghapus: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}