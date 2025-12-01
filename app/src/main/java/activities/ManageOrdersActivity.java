package activities;

import android.os.Bundle;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.example.makanyukadmin.R;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import fragments.OrderFragment;

public class ManageOrdersActivity extends AppCompatActivity {

    private ImageView backBtn;
    private TabLayout tabLayout;
    private ViewPager2 viewPager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_orders);

        // 1. Inisialisasi View
        backBtn = findViewById(R.id.backButtonManageOrders);
        tabLayout = findViewById(R.id.orderTabLayout);
        viewPager = findViewById(R.id.orderViewPager);

        // 2. Tombol Kembali
        backBtn.setOnClickListener(v -> finish());

        // 3. Setup Tab dan ViewPager
        setupTabs();
    }

    private void setupTabs() {
        // Adapter ini mengatur Fragment mana yang muncul saat Tab diklik
        ViewPagerAdapter adapter = new ViewPagerAdapter(this);
        viewPager.setAdapter(adapter);

        // Menghubungkan Tab (Judul) dengan ViewPager (Isi)
        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> {
                    switch (position) {
                        case 0:
                            tab.setText("Aktif"); // Tab Kiri
                            break;
                        case 1:
                            tab.setText("Riwayat"); // Tab Kanan
                            break;
                    }
                }).attach();
    }

    // Inner Class: Adapter untuk ViewPager2
    // Ini bertugas membuat Fragment berdasarkan posisi tab
    class ViewPagerAdapter extends FragmentStateAdapter {

        public ViewPagerAdapter(@NonNull AppCompatActivity fragmentActivity) {
            super(fragmentActivity);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            if (position == 0) {
                // Jika Tab 0 (Aktif) -> Kirim sinyal "active" ke Fragment
                return OrderFragment.newInstance("active");
            } else {
                // Jika Tab 1 (Riwayat) -> Kirim sinyal "completed" ke Fragment
                return OrderFragment.newInstance("completed");
            }
        }

        @Override
        public int getItemCount() {
            return 2; // Karena kita cuma punya 2 Tab (Aktif & Riwayat)
        }
    }
}