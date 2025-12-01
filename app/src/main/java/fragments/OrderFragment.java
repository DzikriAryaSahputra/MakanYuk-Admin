package fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import activities.AdminOrderDetailActivity;
import com.example.makanyukadmin.R;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

import adapters.OrderAdminAdapter;
import models.Order;

public class OrderFragment extends Fragment {

    private RecyclerView recyclerView;
    private OrderAdminAdapter adapter;
    private List<Order> orderList;
    private FirebaseFirestore db;
    private TextView emptyView;

    // Variabel untuk menyimpan status mana yang mau ditampilkan
    private String filterStatus;

    public OrderFragment() {
        // Constructor kosong wajib
    }

    // Method untuk membuat Fragment dengan parameter status
    public static OrderFragment newInstance(String status) {
        OrderFragment fragment = new OrderFragment();
        Bundle args = new Bundle();
        args.putString("STATUS_FILTER", status);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            filterStatus = getArguments().getString("STATUS_FILTER");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_order_list, container, false);

        db = FirebaseFirestore.getInstance();
        recyclerView = view.findViewById(R.id.ordersRecyclerView);
        emptyView = view.findViewById(R.id.emptyView);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        orderList = new ArrayList<>();

        // --- PERBAIKAN UTAMA DI SINI ---
        // Gunakan Constructor BARU (hanya 2 parameter: Context & List)
        // Jangan masukkan listener tombol lagi di sini
        adapter = new OrderAdminAdapter(getContext(), orderList);

        // Pasang Listener Klik Kartu (untuk masuk ke Detail)
        adapter.setOnItemClickListener(order -> {
            Intent intent = new Intent(getContext(), AdminOrderDetailActivity.class);
            intent.putExtra("ORDER_DATA", order);
            startActivity(intent);
        });

        recyclerView.setAdapter(adapter);

        // Panggil data dari Firebase
        loadOrdersRealtime();

        return view;
    }

    private void loadOrdersRealtime() {
        Query query = db.collection("orders");

        if (filterStatus != null && filterStatus.equals("active")) {
            // Tampilkan order yang sedang berjalan
            // PERBAIKAN BUG 2: Tambahkan "Menunggu Pembayaran" untuk order VA
            List<String> activeStatuses = new ArrayList<>();
            activeStatuses.add("Menunggu Pembayaran");
            activeStatuses.add("Menunggu Konfirmasi");
            activeStatuses.add("Sedang Dimasak");
            activeStatuses.add("Sedang Diantar");

            query = query.whereIn("status", activeStatuses);

        } else if (filterStatus != null && filterStatus.equals("completed")) {
            // Tampilkan order riwayat
            List<String> historyStatuses = new ArrayList<>();
            historyStatuses.add("Selesai");
            historyStatuses.add("Dibatalkan");

            query = query.whereIn("status", historyStatuses);
        }

        // Urutkan berdasarkan waktu (Terbaru diatas)
        query.orderBy("orderTimestamp", Query.Direction.DESCENDING)
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                        if (error != null) {
                            // Jika error permission/koneksi, biarkan saja agar tidak crash
                            return;
                        }

                        if (value != null) {
                            orderList.clear();
                            for (DocumentSnapshot doc : value.getDocuments()) {
                                Order order = doc.toObject(Order.class);
                                if (order != null) {
                                    order.setOrderId(doc.getId());
                                    orderList.add(order);
                                }
                            }
                            adapter.notifyDataSetChanged();

                            // Tampilkan pesan kosong jika tidak ada data
                            if (orderList.isEmpty()) {
                                emptyView.setVisibility(View.VISIBLE);
                                recyclerView.setVisibility(View.GONE);
                            } else {
                                emptyView.setVisibility(View.GONE);
                                recyclerView.setVisibility(View.VISIBLE);
                            }
                        }
                    }
                });
    }
}