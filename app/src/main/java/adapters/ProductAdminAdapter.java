package adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.makanyukadmin.R;

import models.Menu;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class ProductAdminAdapter extends RecyclerView.Adapter<ProductAdminAdapter.ProductViewHolder> {

    private Context context;
    private List<Menu> productList;
    private OnProductListener listener;

    // Interface untuk mengirim aksi klik kembali ke Activity
    public interface OnProductListener {
        void onEditClick(Menu product);
        void onDeleteClick(Menu product);
    }

    public ProductAdminAdapter(Context context, List<Menu> productList, OnProductListener listener) {
        this.context = context;
        this.productList = productList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Menu product = productList.get(position);

        holder.productName.setText(product.getName());

        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("in", "ID"));
        holder.productPrice.setText(formatRupiah.format(product.getPrice()));

        Glide.with(context)
                .load(product.getImageUrl())
                .placeholder(R.drawable.makanyukicon)
                .into(holder.productImage);

        // --- TAMBAHAN BARU: MENAMPILKAN RATING ---
        // Pastikan di XML item_admin_product sudah ada TextView dengan ID productRatingTextView
        if (holder.productRating != null) {
            if (product.getRatingCount() > 0) {
                // Format: ⭐ 4.5 (10)
                String ratingText = String.format(Locale.getDefault(), "⭐ %.1f (%d)", product.getRating(), product.getRatingCount());
                holder.productRating.setText(ratingText);
                holder.productRating.setVisibility(View.VISIBLE);
            } else {
                // Jika belum ada rating, sembunyikan atau tampilkan "Baru"
                holder.productRating.setVisibility(View.GONE);
            }
        }

        // Atur listener untuk tombol edit dan hapus
        holder.editButton.setOnClickListener(v -> listener.onEditClick(product));
        holder.deleteButton.setOnClickListener(v -> listener.onDeleteClick(product));
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView productImage;
        TextView productName, productPrice, productRating; // Tambahkan productRating
        ImageButton editButton, deleteButton;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            productImage = itemView.findViewById(R.id.productImageView);
            productName = itemView.findViewById(R.id.productNameTextView);
            productPrice = itemView.findViewById(R.id.productPriceTextView);

            // Hubungkan ID XML Rating
            productRating = itemView.findViewById(R.id.productRatingTextView);

            editButton = itemView.findViewById(R.id.editButton);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }
    }
}