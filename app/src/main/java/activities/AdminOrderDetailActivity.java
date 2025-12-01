package activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView; // Untuk tombol back
import android.widget.TextView;
import android.widget.Toast;
import android.view.LayoutInflater;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.makanyukadmin.R;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import adapters.AdminOrderItemAdapter;
import models.Order;

public class AdminOrderDetailActivity extends AppCompatActivity {

    // 1. Deklarasi Variabel UI
    private TextView tvOrderId, tvOrderDate, tvOrderStatus;
    private TextView tvCustomerName, tvCustomerPhone, tvCustomerAddress;
    private TextView tvTotalElement, tvDeliveryFee, tvPaymentMethod;
    private RecyclerView rvItems;

    // Tombol Aksi
    private Button btnAction; // Tombol Oranye
    private Button btnReject; // Tombol Merah
    private ImageView btnBack;

    // Variabel Data & Firebase
    private FirebaseFirestore db;
    private Order currentOrder;
    private AdminOrderItemAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_order_detail);

        // 2. Inisialisasi Firebase
        db = FirebaseFirestore.getInstance();

        // 3. Hubungkan Variabel dengan XML
        tvOrderId = findViewById(R.id.detailOrderId);
        tvOrderDate = findViewById(R.id.detailOrderDate);
        tvOrderStatus = findViewById(R.id.detailOrderStatus);

        tvCustomerName = findViewById(R.id.detailCustomerName);
        tvCustomerPhone = findViewById(R.id.detailCustomerPhone);
        tvCustomerAddress = findViewById(R.id.detailCustomerAddress);

        rvItems = findViewById(R.id.detailItemsRecyclerView);
        tvTotalElement = findViewById(R.id.detailTotal);
        tvDeliveryFee = findViewById(R.id.detailDeliveryFee);
        tvPaymentMethod = findViewById(R.id.detailPaymentMethod);

        btnAction = findViewById(R.id.detailBtnAccept);
        btnReject = findViewById(R.id.detailBtnReject);
        btnBack = findViewById(R.id.detailBackButton);

        // 4. Ambil Data dari Intent
        if (getIntent() != null && getIntent().hasExtra("ORDER_DATA")) {
            currentOrder = (Order) getIntent().getSerializableExtra("ORDER_DATA");
        }

        if (currentOrder != null) {
            setupUI();
            setupRecyclerView();
            updateUIBasedOnStatus(currentOrder.getStatus());
        } else {
            Toast.makeText(this, "Data pesanan tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
        }

        // 5. Setup Listeners
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // --- TOMBOL UTAMA (Terima/Antar/Selesai) ---
        btnAction.setOnClickListener(v -> {
            String status = currentOrder.getStatus();

            // Kirim null sebagai alasan karena ini proses terima/lanjut
            if (status.equals("Menunggu Pembayaran")) {
                updateOrderStatus("Menunggu Konfirmasi", null);
            } else if (status.equals("Menunggu Konfirmasi")) {
                updateOrderStatus("Sedang Dimasak", null);
            } else if (status.equals("Sedang Dimasak")) {
                updateOrderStatus("Sedang Diantar", null);
            } else if (status.equals("Sedang Diantar")) {
                updateOrderStatus("Selesai", null);
            }
        });

        // --- TOMBOL TOLAK (Panggil Dialog Alasan) ---
        btnReject.setOnClickListener(v -> {
            String status = currentOrder.getStatus();
            if (status.equals("Menunggu Konfirmasi") || status.equals("Menunggu Pembayaran")) {
                showRejectDialog(); // <--- PANGGIL DIALOG
            } else {
                Toast.makeText(this, "Pesanan yang sudah diproses tidak bisa ditolak", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // --- Method 1: Tampilkan Data ---
    private void setupUI() {
        tvOrderId.setText("Order #" + currentOrder.getOrderId());
        tvOrderStatus.setText(currentOrder.getStatus());

        if (currentOrder.getOrderTimestamp() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());
            tvOrderDate.setText(sdf.format(currentOrder.getOrderTimestamp()));
        } else {
            tvOrderDate.setText("-");
        }

        tvCustomerName.setText(currentOrder.getCustomerName());
        tvCustomerPhone.setText(currentOrder.getCustomerPhone());
        tvCustomerAddress.setText(currentOrder.getShippingAddress());

        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("in", "ID"));
        tvTotalElement.setText(formatRupiah.format(currentOrder.getTotalPrice()));

        double ongkir = currentOrder.getDeliveryFee();
        tvDeliveryFee.setText(formatRupiah.format(ongkir));

        String payment = currentOrder.getPaymentMethod();
        tvPaymentMethod.setText(payment != null ? payment.toUpperCase() : "COD");
    }

    // --- Method 2: RecyclerView ---
    private void setupRecyclerView() {
        adapter = new AdminOrderItemAdapter(this, currentOrder.getItems());
        rvItems.setLayoutManager(new LinearLayoutManager(this));
        rvItems.setAdapter(adapter);
    }

    // --- Method 3: Update UI Tombol ---
    private void updateUIBasedOnStatus(String status) {
        tvOrderStatus.setText(status);

        switch (status) {
            case "Menunggu Pembayaran":
                btnAction.setText("Verifikasi Pembayaran");
                btnAction.setVisibility(View.VISIBLE);
                btnReject.setVisibility(View.VISIBLE);
                break;
            case "Menunggu Konfirmasi":
                btnAction.setText("Terima Pesanan");
                btnAction.setVisibility(View.VISIBLE);
                btnReject.setVisibility(View.VISIBLE);
                break;
            case "Sedang Dimasak":
                btnAction.setText("Antar Pesanan");
                btnAction.setVisibility(View.VISIBLE);
                btnReject.setVisibility(View.GONE);
                break;
            case "Sedang Diantar":
                btnAction.setText("Selesaikan Pesanan");
                btnAction.setVisibility(View.VISIBLE);
                btnReject.setVisibility(View.GONE);
                break;
            default:
                btnAction.setVisibility(View.GONE);
                btnReject.setVisibility(View.GONE);
        }
    }

    // --- Method 4: Tampilkan Dialog Alasan Penolakan (BARU) ---
    private void showRejectDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        // Pastikan file layout 'dialog_reject_reason.xml' sudah dibuat
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_reject_reason, null);
        builder.setView(view);

        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        EditText etReason = view.findViewById(R.id.etRejectReason);
        Button btnSubmit = view.findViewById(R.id.btnSubmitReject);
        Button btnCancel = view.findViewById(R.id.btnCancelReject); // Bisa Button atau AppCompatButton

        // Tombol Batal di Dialog
        btnCancel.setOnClickListener(v -> dialog.dismiss());

        // Tombol Tolak di Dialog
        btnSubmit.setOnClickListener(v -> {
            String reason = etReason.getText().toString().trim();

            if (reason.isEmpty()) {
                Toast.makeText(this, "Mohon isi alasan penolakan", Toast.LENGTH_SHORT).show();
                return;
            }

            // Update status dengan alasan
            updateOrderStatus("Dibatalkan", reason);
            dialog.dismiss();
        });

        dialog.show();
    }

    // --- Method 5: Update ke Firebase (MODIFIKASI) ---
    private void updateOrderStatus(String newStatus, String reason) {
        if (currentOrder == null || currentOrder.getOrderId() == null) return;

        // Gunakan Map untuk update beberapa field sekaligus
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", newStatus);

        // Jika ada alasan (hanya saat tolak), masukkan ke map
        if (reason != null && !reason.isEmpty()) {
            updates.put("rejectionReason", reason);
        }

        db.collection("orders").document(currentOrder.getOrderId())
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Status update: " + newStatus, Toast.LENGTH_SHORT).show();

                    // Update data lokal
                    currentOrder.setStatus(newStatus);

                    // Pastikan Order.java punya setRejectionReason
                    // currentOrder.setRejectionReason(reason);

                    updateUIBasedOnStatus(newStatus);

                    // Jika Dibatalkan atau Selesai, tutup halaman agar list refresh
                    if (newStatus.equals("Dibatalkan") || newStatus.equals("Selesai")) {
                        finish();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Gagal update: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}