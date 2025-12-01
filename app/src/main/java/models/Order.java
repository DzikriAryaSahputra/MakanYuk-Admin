package models;

import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.PropertyName;
import com.google.firebase.firestore.ServerTimestamp;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class Order implements Serializable {

    private String orderId;
    private String status;
    @PropertyName("rejectionReason")
    private String rejectionReason;
    @PropertyName("total")
    private double totalPrice;

    @PropertyName("paymentMethod")
    private String paymentMethod;

    private List<CartItem> items;

    private String customerName;
    private String customerPhone;
    private double deliveryFee;

    @PropertyName("shippingAddress")
    private Map<String, Object> shippingAddress;

    // --- TAMBAHAN UNTUK RATING ---
    @PropertyName("rating")
    private double rating;

    @PropertyName("review")
    private String review;
    // -----------------------------

    @ServerTimestamp
    private Date orderTimestamp;

    public Order() {
    }

    // Constructor (Opsional, tidak wajib diubah jika tidak dipakai manual)
    // ...

    // --- GETTER & SETTER RATING ---
    @PropertyName("rating")
    public double getRating() { return rating; }
    @PropertyName("rating")
    public void setRating(double rating) { this.rating = rating; }

    @PropertyName("review")
    public String getReview() { return review; }
    @PropertyName("rejectionReason")
    public String getRejectionReason() { return rejectionReason; }
    @PropertyName("review")
    public void setReview(String review) { this.review = review; }

    // --- GETTER & SETTER LAINNYA (TETAP SAMA) ---
    @Exclude
    public String getShippingAddress() {
        if (shippingAddress == null) return "-";
        String alamatLengkap = "-";
        if (shippingAddress.containsKey("fullAddress") && shippingAddress.get("fullAddress") != null) {
            alamatLengkap = shippingAddress.get("fullAddress").toString();
        }
        String catatan = "";
        if (shippingAddress.containsKey("notes") && shippingAddress.get("notes") != null) {
            catatan = " (" + shippingAddress.get("notes").toString() + ")";
        }
        return alamatLengkap + catatan;
    }

    @PropertyName("shippingAddress")
    public Map<String, Object> getRawShippingAddress() { return shippingAddress; }
    @PropertyName("shippingAddress")
    public void setShippingAddress(Map<String, Object> shippingAddress) { this.shippingAddress = shippingAddress; }

    public String getCustomerName() {
        if (customerName != null && !customerName.isEmpty()) return customerName;
        if (shippingAddress != null && shippingAddress.containsKey("recipientName")) {
            return String.valueOf(shippingAddress.get("recipientName"));
        }
        return "Tanpa Nama";
    }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerPhone() {
        if (customerPhone != null && !customerPhone.isEmpty()) return customerPhone;
        if (shippingAddress != null && shippingAddress.containsKey("phoneNumber")) {
            return String.valueOf(shippingAddress.get("phoneNumber"));
        }
        return "-";
    }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }

    @PropertyName("total")
    public double getTotalPrice() { return totalPrice; }
    @PropertyName("total")
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
    @PropertyName("rejectionReason")
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public List<CartItem> getItems() { return items; }
    public void setItems(List<CartItem> items) { this.items = items; }

    public Date getOrderTimestamp() { return orderTimestamp; }
    public void setOrderTimestamp(Date orderTimestamp) { this.orderTimestamp = orderTimestamp; }

    public double getDeliveryFee() { return deliveryFee; }
    public void setDeliveryFee(double deliveryFee) { this.deliveryFee = deliveryFee; }

    @PropertyName("paymentMethod")
    public String getPaymentMethod() { return paymentMethod; }
    @PropertyName("paymentMethod")
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
}