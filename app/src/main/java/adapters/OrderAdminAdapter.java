package adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.makanyukadmin.R;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

import models.CartItem;
import models.Order;

public class OrderAdminAdapter extends RecyclerView.Adapter<OrderAdminAdapter.OrderViewHolder> {

    private Context context;
    private List<Order> orderList;
    private OnItemClickListener itemClickListener; // Hanya butuh listener untuk klik kartu

    // Interface untuk Klik Kartu (Navigasi ke Detail)
    public interface OnItemClickListener {
        void onItemClick(Order order);
    }

    // Constructor (Listener tombol dihapus karena sudah tidak dipakai)
    public OrderAdminAdapter(Context context, List<Order> orderList) {
        this.context = context;
        this.orderList = orderList;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.itemClickListener = listener;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orderList.get(position);

        // 1. Set Data
        if (order.getOrderId() != null) {
            holder.orderIdText.setText("Order #" + order.getOrderId().substring(0, 8).toUpperCase());
        } else {
            holder.orderIdText.setText("Order #???");
        }

        holder.orderStatusText.setText(order.getStatus());

        if (order.getOrderTimestamp() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault());
            holder.orderDateText.setText(sdf.format(order.getOrderTimestamp()));
        }

        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("in", "ID"));
        holder.orderTotalText.setText("Total: " + formatRupiah.format(order.getTotalPrice()));

        // Tampilkan Items
        StringBuilder summaryBuilder = new StringBuilder();
        if (order.getItems() != null) {
            for (CartItem item : order.getItems()) {
                summaryBuilder.append(item.getQuantity())
                        .append("x ")
                        .append(item.getFoodName())
                        .append(", ");
            }
        }
        if (summaryBuilder.length() > 2) {
            summaryBuilder.setLength(summaryBuilder.length() - 2);
        }
        holder.orderItemsText.setText(summaryBuilder.toString());

        // Warna Status
        String status = order.getStatus();
        if (status.equals("Selesai")) {
            holder.orderStatusText.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));
            holder.orderStatusText.setBackgroundColor(0xFFE8F5E9); // Hijau muda
        } else if (status.equals("Dibatalkan")) {
            holder.orderStatusText.setTextColor(context.getResources().getColor(android.R.color.holo_red_dark));
            holder.orderStatusText.setBackgroundColor(0xFFFFEBEE); // Merah muda
        } else {
            holder.orderStatusText.setTextColor(context.getResources().getColor(android.R.color.holo_orange_dark));
            holder.orderStatusText.setBackgroundColor(0xFFFFF3E0); // Oranye muda
        }

        // Klik Kartu -> Pindah ke Detail
        holder.itemView.setOnClickListener(v -> {
            if (itemClickListener != null) {
                itemClickListener.onItemClick(order);
            }
        });
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView orderIdText, orderDateText, orderStatusText;
        TextView orderItemsText, orderTotalText;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            orderIdText = itemView.findViewById(R.id.orderIdText);
            orderDateText = itemView.findViewById(R.id.orderDateText);
            orderStatusText = itemView.findViewById(R.id.orderStatusText);
            orderItemsText = itemView.findViewById(R.id.orderItemsText);
            orderTotalText = itemView.findViewById(R.id.orderTotalText);
        }
    }
}