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
import java.util.List;
import java.util.Locale;

import models.CartItem;

// Pastikan CartItem sudah disalin ke package admin
public class AdminOrderItemAdapter extends RecyclerView.Adapter<AdminOrderItemAdapter.ItemViewHolder> {

    private Context context;
    private List<CartItem> itemList;

    public AdminOrderItemAdapter(Context context, List<CartItem> itemList) {
        this.context = context;
        this.itemList = itemList;
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Kita gunakan layout item_checkout.xml yang sudah ada/disalin
        View view = LayoutInflater.from(context).inflate(R.layout.item_checkout, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        CartItem item = itemList.get(position);

        holder.itemName.setText(item.getFoodName());

        // Tampilkan varian jika ada
        if (item.getVariant() != null && !item.getVariant().isEmpty()) {
            holder.itemName.append(" (" + item.getVariant() + ")");
        }

        holder.itemQuantity.setText(item.getQuantity() + "x");

        double totalItemPrice = item.getPrice() * item.getQuantity();
        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("in", "ID"));
        holder.itemPrice.setText(formatRupiah.format(totalItemPrice));
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public static class ItemViewHolder extends RecyclerView.ViewHolder {
        TextView itemQuantity, itemName, itemPrice;

        public ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            // Pastikan ID ini sesuai dengan item_checkout.xml
            itemQuantity = itemView.findViewById(R.id.checkoutItemQuantity);
            itemName = itemView.findViewById(R.id.checkoutItemName);
            itemPrice = itemView.findViewById(R.id.checkoutItemPrice);
        }
    }
}
