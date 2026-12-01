package vn.rikkei.cinemabox.booking;

import java.time.LocalDateTime;

public class BookingCreateResponse {
    private Long id;
    private Long customerId;
    private Long showtimeId;
    private Integer quantity;
    private Long totalAmount;
    private String status;
    private String paymentRef;
    private LocalDateTime createdAt;

    public BookingCreateResponse() {}

    public BookingCreateResponse(Long id, Long customerId, Long showtimeId, Integer quantity,
                                 Long totalAmount, String status, String paymentRef,
                                 LocalDateTime createdAt) {
        this.id = id;
        this.customerId = customerId;
        this.showtimeId = showtimeId;
        this.quantity = quantity;
        this.totalAmount = totalAmount;
        this.status = status;
        this.paymentRef = paymentRef;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public Long getShowtimeId() { return showtimeId; }
    public void setShowtimeId(Long showtimeId) { this.showtimeId = showtimeId; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public Long getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Long totalAmount) { this.totalAmount = totalAmount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getPaymentRef() { return paymentRef; }
    public void setPaymentRef(String paymentRef) { this.paymentRef = paymentRef; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static BookingCreateResponse fromEntity(Booking booking) {
        return new BookingCreateResponse(
                booking.getId(),
                booking.getCustomer().getId(),
                booking.getShowtime().getId(),
                booking.getQuantity(),
                booking.getTotalAmount(),
                booking.getStatus(),
                booking.getPaymentRef(),
                booking.getCreatedAt());
    }
}
