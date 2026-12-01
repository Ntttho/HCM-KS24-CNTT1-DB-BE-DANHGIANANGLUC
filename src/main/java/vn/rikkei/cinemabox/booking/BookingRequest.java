package vn.rikkei.cinemabox.booking;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class BookingRequest {

    @NotNull(message = "Mã khách hàng là bắt buộc")
    private Long customerId;

    @NotNull(message = "Mã suất chiếu là bắt buộc")
    private Long showtimeId;

    @NotNull(message = "Số lượng vé là bắt buộc")
    @Min(value = 1, message = "Số lượng vé từ 1 đến 8")
    @Max(value = 8, message = "Số lượng vé từ 1 đến 8")
    private Integer quantity;

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public Long getShowtimeId() { return showtimeId; }
    public void setShowtimeId(Long showtimeId) { this.showtimeId = showtimeId; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}
