package vn.rikkei.cinemabox.booking;

import java.time.LocalDateTime;

public class BookingResponseDTO {
    private Long id;
    private String customerName;
    private String movieTitle;
    private LocalDateTime startTime;
    private Integer quantity;
    private Long totalAmount;
    private String status;

    public BookingResponseDTO() {
    }

    public BookingResponseDTO(Long id, String customerName, String movieTitle, LocalDateTime startTime, Integer quantity, Long totalAmount, String status) {
        this.id = id;
        this.customerName = customerName;
        this.movieTitle = movieTitle;
        this.startTime = startTime;
        this.quantity = quantity;
        this.totalAmount = totalAmount;
        this.status = status;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public void setMovieTitle(String movieTitle) {
        this.movieTitle = movieTitle;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public void setTotalAmount(Long totalAmount) {
        this.totalAmount = totalAmount;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public Long getTotalAmount() {
        return totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public Long getId() {
        return id;
    }
}
