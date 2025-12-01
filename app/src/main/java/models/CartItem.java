package models; // Pastikan nama package ini sesuai dengan folder project kamu

import com.google.firebase.firestore.PropertyName;
import java.io.Serializable;

public class CartItem implements Serializable {

    // --- 1. DEKLARASI VARIABEL ---
    // Kita beritahu Firebase: "Isi variabel foodName ini ambil dari field 'name' di database"
    @PropertyName("name")
    private String foodName;

    private int quantity;
    private double price;
    private String variant;  // Tambahan (sesuai screenshot database kamu)
    private String imageUrl; // Tambahan (sesuai screenshot database kamu)
    private String productId; // Tambahan (sesuai screenshot database kamu)

    // --- 2. CONSTRUCTOR KOSONG (WAJIB ADA) ---
    // Firebase butuh ini untuk membaca data tanpa error
    public CartItem() {
    }

    // --- 3. CONSTRUCTOR LENGKAP ---
    public CartItem(String foodName, int quantity, double price, String variant, String imageUrl, String productId) {
        this.foodName = foodName;
        this.quantity = quantity;
        this.price = price;
        this.variant = variant;
        this.imageUrl = imageUrl;
        this.productId = productId;
    }

    // --- 4. GETTER & SETTER (PERHATIKAN BAGIAN INI) ---

    // PENTING: Gunakan @PropertyName("name") agar data tidak NULL
    // PENTING: Jangan buat method bernama getName(), gunakan getFoodName() saja agar tidak CRASH
    @PropertyName("name")
    public String getFoodName() {
        return foodName;
    }

    @PropertyName("name")
    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    // --- Getter Setter Standar Lainnya ---

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getVariant() {
        return variant;
    }

    public void setVariant(String variant) {
        this.variant = variant;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }
}