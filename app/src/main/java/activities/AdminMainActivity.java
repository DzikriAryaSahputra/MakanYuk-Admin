package activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button; // Atau AppCompatButton
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.makanyukadmin.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QuerySnapshot;

import java.text.NumberFormat;
import java.util.Locale;

public class AdminMainActivity extends AppCompatActivity {

    // 1. Deklarasi Variabel UI
    private TextView adminWelcomeText;
    private TextView adminTotalOrdersText, adminPendingOrdersText, adminCanceledOrdersText, adminTotalRevenueText;
    private RelativeLayout adminAddMenuButton, adminAllItemsButton, adminOrdersButton, adminManageUsersButton;
    private Button adminLogoutButton; // Jika di XML pakai AppCompatButton, di sini Button tetap aman (Parent class)

    // Firebase
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_main);

        // 2. Inisialisasi Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        currentUser = mAuth.getCurrentUser();

        // Cek keamanan: Jika tidak login, lempar ke halaman login
        if (currentUser == null) {
            goToLoginActivity();
            return;
        }

        // 3. Hubungkan ID dengan XML
        adminWelcomeText = findViewById(R.id.adminWelcomeText);

        // Statistik
        adminTotalOrdersText = findViewById(R.id.adminTotalOrdersText);
        adminPendingOrdersText = findViewById(R.id.adminPendingOrdersText);
        adminCanceledOrdersText = findViewById(R.id.adminCanceledOrdersText);
        adminTotalRevenueText = findViewById(R.id.adminTotalRevenueText);

        // Tombol Navigasi
        adminAddMenuButton = findViewById(R.id.adminAddMenuButton);
        adminAllItemsButton = findViewById(R.id.adminAllItemsButton);
        adminOrdersButton = findViewById(R.id.adminOrdersButton);
        adminManageUsersButton = findViewById(R.id.adminManageUsersButton);
        adminLogoutButton = findViewById(R.id.adminLogoutButton);

        // 4. Jalankan Fungsi Utama
        loadAdminProfile();    // Agar teks sapaan tidak hilang
        fetchDashboardData();  // Agar angka statistik Real-time
        setupButtonListeners(); // Agar tombol bisa diklik
    }

    // --- LOGIKA SAPAAN ADMIN (Agar text tidak hilang) ---
    private void loadAdminProfile() {
        if (currentUser == null) return;

        db.collection("users").document(currentUser.getUid()).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String name = documentSnapshot.getString("name");
                        // Jika punya nama, tampilkan nama. Jika tidak, tampilkan email/Admin
                        if (name != null && !name.isEmpty()) {
                            adminWelcomeText.setText("Hi, " + name + ". Welcome back!");
                        } else {
                            String email = currentUser.getEmail();
                            adminWelcomeText.setText("Hi, " + (email != null ? email : "Admin") + ". Welcome back!");
                        }
                    } else {
                        // Fallback jika dokumen user tidak ada
                        adminWelcomeText.setText("Hi, Admin MakanYuk. Welcome back!");
                    }
                })
                .addOnFailureListener(e -> {
                    adminWelcomeText.setText("Hi, Admin. Welcome back!");
                });
    }

    // --- LOGIKA STATISTIK REAL-TIME (PENGGANTI loadStatistics) ---
    private void fetchDashboardData() {
        // Menggunakan addSnapshotListener agar data update otomatis tanpa refresh
        db.collection("orders")
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                        if (error != null) {
                            Toast.makeText(AdminMainActivity.this, "Gagal memuat data: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (value != null) {
                            int countTotal = 0;
                            int countPending = 0;
                            int countCanceled = 0;
                            double totalRevenue = 0;

                            // Loop semua pesanan
                            for (DocumentSnapshot doc : value.getDocuments()) {
                                countTotal++; // Hitung semua order

                                String status = doc.getString("status");
                                // Pastikan nama field harga di database kamu "total" (sesuai Order.java)
                                Double price = doc.getDouble("total");

                                // Mencegah crash jika data null
                                if (status == null) status = "";
                                if (price == null) price = 0.0;

                                // Hitung per kategori
                                if (status.equals("Menunggu Konfirmasi")) {
                                    countPending++;
                                } else if (status.equals("Dibatalkan")) {
                                    countCanceled++;
                                } else if (status.equals("Selesai")) {
                                    totalRevenue += price; // Hanya hitung duit jika sudah Selesai
                                }
                            }

                            // Tampilkan ke layar
                            updateUI(countTotal, countPending, countCanceled, totalRevenue);
                        }
                    }
                });
    }

    private void updateUI(int total, int pending, int canceled, double revenue) {
        adminTotalOrdersText.setText(String.valueOf(total));
        adminPendingOrdersText.setText(String.valueOf(pending));
        adminCanceledOrdersText.setText(String.valueOf(canceled));

        // Format Rupiah
        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("in", "ID"));
        String formattedRevenue = formatRupiah.format(revenue);

        // Singkat jika jutaan (Opsional, agar muat di kotak)
        if (revenue >= 1000000) {
            double revenueInMillion = revenue / 1000000;
            adminTotalRevenueText.setText(String.format("Rp%.1fM", revenueInMillion));
        } else {
            adminTotalRevenueText.setText(formattedRevenue);
        }
    }

    // --- LOGIKA TOMBOL ---
    private void setupButtonListeners() {
        adminAddMenuButton.setOnClickListener(v -> {
            startActivity(new Intent(AdminMainActivity.this, AddEditProductActivity.class));
        });

        adminAllItemsButton.setOnClickListener(v -> {
            startActivity(new Intent(AdminMainActivity.this, ProductListActivity.class));
        });

        adminOrdersButton.setOnClickListener(v -> {
            startActivity(new Intent(AdminMainActivity.this, ManageOrdersActivity.class));
        });

        adminManageUsersButton.setOnClickListener(v -> {
            startActivity(new Intent(AdminMainActivity.this, ManageUsersActivity.class));
        });

        adminLogoutButton.setOnClickListener(v -> {
            showLogoutConfirmation();
        });
    }
    private void showLogoutConfirmation() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Konfirmasi Keluar")
                .setMessage("Apakah Anda yakin ingin keluar dari aplikasi?")
                .setPositiveButton("Ya, Keluar", (dialog, which) -> {
                    // Proses Logout
                    mAuth.signOut();
                    goToLoginActivity();
                })
                .setNegativeButton("Batal", (dialog, which) -> {
                    dialog.dismiss();
                })
                .show();
    }
    private void goToLoginActivity() {
        Intent intent = new Intent(AdminMainActivity.this, AdminLoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}