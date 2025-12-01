package adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.makanyukadmin.R;

import java.util.List;

import models.User;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    private Context context;
    private List<User> userList;
    private OnUserActionListener listener;

    // Interface untuk menangani klik tombol Hapus
    public interface OnUserActionListener {
        void onDelete(User user);
    }

    public UserAdapter(Context context, List<User> userList, OnUserActionListener listener) {
        this.context = context;
        this.userList = userList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = userList.get(position);

        // Set Data ke Tampilan
        holder.tvName.setText(user.getName() != null ? user.getName() : "Tanpa Nama");
        holder.tvEmail.setText(user.getEmail() != null ? user.getEmail() : "-");
        holder.tvPhone.setText(user.getPhone());

        // Logika Tombol Hapus
        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDelete(user);
            }
        });
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }
    public void filterList(List<User> filteredList) {
        this.userList = filteredList;
        notifyDataSetChanged();
    }
    public static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvEmail, tvPhone;
        ImageView btnDelete;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            // Hubungkan dengan ID di item_user.xml
            tvName = itemView.findViewById(R.id.userItemName);
            tvEmail = itemView.findViewById(R.id.userItemEmail);
            tvPhone = itemView.findViewById(R.id.userItemPhone);
            btnDelete = itemView.findViewById(R.id.userItemDeleteBtn);
        }
    }
}