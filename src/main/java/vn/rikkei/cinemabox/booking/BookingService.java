package vn.rikkei.cinemabox.booking;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.rikkei.cinemabox.common.ResourceNotFoundException;
import vn.rikkei.cinemabox.customer.Customer;
import vn.rikkei.cinemabox.customer.CustomerRepository;
import vn.rikkei.cinemabox.payment.PaymentGateway;
import vn.rikkei.cinemabox.showtime.Showtime;
import vn.rikkei.cinemabox.showtime.ShowtimeRepository;

@Service

public class BookingService {
    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ShowtimeRepository showtimeRepository;

    @Autowired
    private PaymentGateway paymentGateway;

    @Transactional(readOnly = true)
    public BookingResponseDTO getBooking(Long id){
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy vé id=" + id));

        return new BookingResponseDTO(
                booking.getId(),
                booking.getCustomer().getFullName(),
                booking.getShowtime().getMovie().getTitle(),
                booking.getShowtime().getStartTime(),
                booking.getQuantity(),
                booking.getTotalAmount(),
                booking.getStatus()
        );
    }

    @Transactional
    public BookingCreateResponse createBooking(BookingRequest request) {
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy khách hàng id=" + request.getCustomerId()));

        Showtime showtime = showtimeRepository.findByIdForUpdate(request.getShowtimeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy suất chiếu id=" + request.getShowtimeId()));

        if (request.getQuantity() > showtime.getAvailableSeats()) {
            throw new NotEnoughSeatsException(
                    "Suất chiếu không đủ ghế: còn " + showtime.getAvailableSeats()
                            + " ghế, yêu cầu " + request.getQuantity() + " ghế");
        }

        long originalAmount = showtime.getPrice() * request.getQuantity();
        long totalAmount = "GOLD".equals(customer.getMemberLevel())
                ? originalAmount * 85 / 100
                : originalAmount;

        String paymentRef = paymentGateway.charge(customer.getId(), totalAmount);

        Booking booking = new Booking();
        booking.setCustomer(customer);
        booking.setShowtime(showtime);
        booking.setQuantity(request.getQuantity());
        booking.setTotalAmount(totalAmount);
        booking.setStatus("CONFIRMED");
        booking.setPaymentRef(paymentRef);

        Booking saved = bookingRepository.save(booking);
        showtime.setAvailableSeats(showtime.getAvailableSeats() - request.getQuantity());
        showtimeRepository.save(showtime);

        return BookingCreateResponse.fromEntity(saved);
    }

    @Transactional
    public BookingCreateResponse cancelBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy vé id=" + id));

        if (!"CONFIRMED".equals(booking.getStatus())) {
            throw new InvalidStateException("Vé id=" + id + " không ở trạng thái CONFIRMED");
        }

        Showtime showtime = showtimeRepository.findByIdForUpdate(booking.getShowtime().getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy suất chiếu id=" + booking.getShowtime().getId()));

        booking.setStatus("CANCELLED");
        showtime.setAvailableSeats(showtime.getAvailableSeats() + booking.getQuantity());
        showtimeRepository.save(showtime);

        return BookingCreateResponse.fromEntity(bookingRepository.save(booking));
    }
}
