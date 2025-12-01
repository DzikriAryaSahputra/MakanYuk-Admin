package activities;

import android.os.Bundle;
import android.util.Log;
import android.widget.ImageButton;
import android.widget.Toast;
import android.content.Intent;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.makanyukadmin.R;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

// Ganti com.example.deliveryfood.admin.Menu dengan path Menu.java Anda
import adapters.ProductAdminAdapter;
import models.Menu;

import java.util.ArrayList;
import java.util.List;

// Implementasikan interface OnProductListener dari Adapter
public class ProductListActivity extends AppCompatActivity implements ProductAdminAdapter.OnProductListener {

    private RecyclerView adminProductRecyclerView;
    private ProductAdminAdapter productAdminAdapter;
    private List<Menu> productList;
    private FirebaseFirestore db;

    private ImageButton backButton;
    private static final String TAG = "ProductListActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_list);

        db = FirebaseFirestore.getInstance();

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbarProductList);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);

        backButton = findViewById(R.id.backButtonProductList);
        backButton.setOnClickListener(v -> finish()); // Tombol kembali

        // Setup RecyclerView
        adminProductRecyclerView = findViewById(R.id.adminProductRecyclerView);
        adminProductRecyclerView.setHasFixedSize(true);
        adminProductRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Inisialisasi List dan Adapter
        productList = new ArrayList<>();
        // 'this' merujuk ke Activity ini, yang mengimplementasikan OnProductListener
        productAdminAdapter = new ProductAdminAdapter(this, productList, this);
        adminProductRecyclerView.setAdapter(productAdminAdapter);

        // Muat data produk dari Firestore
        loadProducts();
    }

    private void loadProducts() {
        db.collection("products")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        productList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Menu product = document.toObject(Menu.class);
                            product.setProductId(document.getId()); // Simpan ID dokumen
                            productList.add(product);
                        }
                        productAdminAdapter.notifyDataSetChanged(); // Perbarui tampilan
                    } else {
                        Log.w(TAG, "Error getting documents.", task.getException());
                        Toast.makeText(ProductListActivity.this, "Gagal memuat produk.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // --- Implementasi dari Interface OnProductListener ---

    @Override
    public void onEditClick(Menu product) {
        // --- UBAH BAGIAN INI ---
        // Buka AddEditProductActivity dan kirim ID produk
        Intent intent = new Intent(this, AddEditProductActivity.class);
        intent.putExtra("PRODUCT_ID", product.getProductId());
        startActivity(intent);
        // -------------------------
    }

    @Override
    public void onDeleteClick(Menu product) {
        // Tampilkan dialog konfirmasi
        new AlertDialog.Builder(this)
                .setTitle("Hapus Produk")
                .setMessage("Apakah Anda yakin ingin menghapus \"" + product.getName() + "\"? Aksi ini tidak bisa dibatalkan.")
                .setIcon(R.drawable.ic_delete) // Opsional: tambahkan ikon hapus
                .setPositiveButton("Ya, Hapus", (dialog, which) -> {
                    // Jika admin klik "Ya", jalankan fungsi hapus
                    deleteProductFromFirestore(product);
                })
                .setNegativeButton("Batal", (dialog, which) -> {
                    // Jika admin klik "Batal", tutup dialog
                    dialog.dismiss();
                })
                .create()
                .show();
    }

    private void deleteProductFromFirestore(Menu product) {
        if (product.getProductId() == null || product.getProductId().isEmpty()) {
            Toast.makeText(this, "Error: Product ID tidak ada", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("products").document(product.getProductId())
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(ProductListActivity.this, product.getName() + " berhasil dihapus", Toast.LENGTH_SHORT).show();
                    // Muat ulang daftar produk untuk menampilkan perubahan
                    loadProducts();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(ProductListActivity.this, "Gagal menghapus produk", Toast.LENGTH_SHORT).show();
                    Log.w(TAG, "Error deleting document", e);
                });
    }
    @Override
    protected void onResume() {
        super.onResume();
        loadProducts(); // Muat ulang data setiap kali kembali ke halaman ini
    }
}