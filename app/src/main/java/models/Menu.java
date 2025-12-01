package models;

import java.io.Serializable;
import java.util.List;

public class Menu implements Serializable {
    // Sesuaikan nama field ini dengan nama field di Firestore Anda
    private String productId;
    private String name;
    private String description;
    private boolean isPilihanHariIni;
    private double price;
    private String imageUrl; // URL gambar dari Firebase Storage
    private String estimation; // Estimasi waktu, misal "25 mins"
    private List<String> variants;

    // --- DATA RATING (PENTING) ---
    private double rating;
    private int ratingCount; // Tambahan wajib untuk rumus rata-rata

    // Constructor kosong ini WAJIB ada untuk Firestore
    public Menu() {
    }

    // --- Tambahkan getter & setter untuk productId ---
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    // Getters (juga WAJIB ada untuk Firestore)
    public String getName() { return name; }
    public void setName(String name) { this.name = name; } // Tambahkan Setter agar Firestore bisa isi data

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public boolean isIsPilihanHariIni() { return isPilihanHariIni; }
    public void setIsPilihanHariIni(boolean isPilihanHariIni) { this.isPilihanHariIni = isPilihanHariIni; }

    public String getEstimation() { return estimation; }
    public void setEstimation(String estimation) { this.estimation = estimation; }

    public List<String> getVariants() { return variants; }
    public void setVariants(List<String> variants) { this.variants = variants; }

    // --- GETTER & SETTER RATING ---
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public int getRatingCount() { return ratingCount; }
    public void setRatingCount(int ratingCount) { this.ratingCount = ratingCount; }
}