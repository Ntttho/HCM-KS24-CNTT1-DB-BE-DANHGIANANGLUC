package vn.rikkei.cinemabox.booking;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    @Autowired
    private BookingService bookingService;

    @GetMapping("{id}")
    public ResponseEntity<BookingResponseDTO> getBookingById(@PathVariable Long id){
        return ResponseEntity.ok(bookingService.getBooking(id));
    }
}
