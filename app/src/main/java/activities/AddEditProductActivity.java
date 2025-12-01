package activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.appcompat.widget.Toolbar;

import com.example.makanyukadmin.R;
import com.google.firebase.firestore.FirebaseFirestore;
import models.Menu; // Menggunakan Menu.java

import java.util.HashMap;
import java.util.Map;

public class AddEditProductActivity extends AppCompatActivity {

    private EditText editProductName, editProductDescription, editProductPrice, editProductImageUrl, editProductEstimation;
    private SwitchCompat switchPilihanHariIni;
    private Button buttonSaveProduct;
    private ImageButton backButtonAddEdit;
    private TextView toolbarTitleAddEdit;

    private FirebaseFirestore db;
    private static final String TAG = "AddEditProductActivity";

    private String currentProductId = null;
    private Menu currentProduct = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_product);

        db = FirebaseFirestore.getInstance();

        // Inisialisasi UI
        editProductName = findViewById(R.id.editProductName);
        editProductDescription = findViewById(R.id.editProductDescription);
        editProductPrice = findViewById(R.id.editProductPrice);
        editProductImageUrl = findViewById(R.id.editProductImageUrl);
        editProductEstimation = findViewById(R.id.editProductEstimation);
        switchPilihanHariIni = findViewById(R.id.switchPilihanHariIni);
        buttonSaveProduct = findViewById(R.id.buttonSaveProduct);
        backButtonAddEdit = findViewById(R.id.backButtonAddEdit);
        toolbarTitleAddEdit = findViewById(R.id.toolbarTitleAddEdit);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbarAddEdit);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        if (getIntent().hasExtra("PRODUCT_ID")) {
            currentProductId = getIntent().getStringExtra("PRODUCT_ID");
            setupEditMode();
        } else {
            setupAddMode();
        }

        backButtonAddEdit.setOnClickListener(v -> finish());
        buttonSaveProduct.setOnClickListener(v -> saveProduct());
    }

    private void setupAddMode() {
        toolbarTitleAddEdit.setText("Tambah Menu");
        buttonSaveProduct.setText("Simpan Menu");
    }

    private void setupEditMode() {
        toolbarTitleAddEdit.setText("Edit Menu");
        buttonSaveProduct.setText("Update Menu");

        db.collection("products").document(currentProductId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        currentProduct = documentSnapshot.toObject(Menu.class);
                        if (currentProduct != null) {
                            editProductName.setText(currentProduct.getName());
                            editProductDescription.setText(currentProduct.getDescription());
                            editProductPrice.setText(String.valueOf(currentProduct.getPrice()));
                            editProductImageUrl.setText(currentProduct.getImageUrl());
                            editProductEstimation.setText(currentProduct.getEstimation());
                            switchPilihanHariIni.setChecked(currentProduct.isIsPilihanHariIni());
                        }
                    } else {
                        Toast.makeText(this, "Produk tidak ditemukan.", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Gagal memuat data produk.", Toast.LENGTH_SHORT).show();
                    finish();
                });
    }

    private void saveProduct() {
        String name = editProductName.getText().toString().trim();
        String description = editProductDescription.getText().toString().trim();
        String priceStr = editProductPrice.getText().toString().trim();
        String imageUrl = editProductImageUrl.getText().toString().trim();
        String estimation = editProductEstimation.getText().toString().trim();
        boolean isPilihanHariIni = switchPilihanHariIni.isChecked();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(priceStr)) {
            Toast.makeText(this, "Nama dan Harga tidak boleh kosong", Toast.LENGTH_SHORT).show();
            return;
        }

        double price = Double.parseDouble(priceStr);

        // --- BAGIAN PENTING: MENYALIN RATING LAMA ---
        double currentRating = 0.0;
        int currentCount = 0;

        // Jika sedang Edit, ambil data rating yang sudah ada
        if (currentProduct != null) {
            currentRating = currentProduct.getRating();
            currentCount = currentProduct.getRatingCount();
        }
        // ---------------------------------------------

        Map<String, Object> product = new HashMap<>();
        product.put("name", name);
        product.put("description", description);
        product.put("price", price);
        product.put("imageUrl", imageUrl);
        product.put("estimation", estimation);
        product.put("isPilihanHariIni", isPilihanHariIni);

        // Masukkan kembali rating lama ke data baru
        product.put("rating", currentRating);
        product.put("ratingCount", currentCount);

        if (currentProductId != null) {
            // UPDATE
            db.collection("products").document(currentProductId)
                    .update(product)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(AddEditProductActivity.this, "Menu berhasil di-update", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(AddEditProductActivity.this, "Gagal meng-update menu", Toast.LENGTH_SHORT).show();
                        Log.w(TAG, "Error updating document", e);
                    });
        } else {
            // CREATE
            db.collection("products")
                    .add(product)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(AddEditProductActivity.this, "Menu berhasil disimpan", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(AddEditProductActivity.this, "Error: Gagal menyimpan menu", Toast.LENGTH_SHORT).show();
                        Log.w(TAG, "Error adding document", e);
                    });
        }
    }
}