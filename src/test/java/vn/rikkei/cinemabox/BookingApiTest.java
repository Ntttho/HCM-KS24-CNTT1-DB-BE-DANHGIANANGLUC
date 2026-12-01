package vn.rikkei.cinemabox;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import vn.rikkei.cinemabox.booking.Booking;
import vn.rikkei.cinemabox.booking.BookingRepository;
import vn.rikkei.cinemabox.showtime.Showtime;
import vn.rikkei.cinemabox.showtime.ShowtimeRepository;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class BookingApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ShowtimeRepository showtimeRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Test
    void thanhToanTuChoiThiRollbackVeVaSoGhe() throws Exception {
        Showtime showtime = showtimeRepository.findById(14L).orElseThrow();
        int seatsBefore = showtime.getAvailableSeats();
        long confirmedBefore = bookingRepository.findAll().stream()
                .filter(booking -> booking.getShowtime().getId().equals(14L))
                .filter(booking -> "CONFIRMED".equals(booking.getStatus()))
                .count();

        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerId":2,"showtimeId":14,"quantity":8}
                                """))
                .andExpect(status().isPaymentRequired())
                .andExpect(jsonPath("$.error").value("PAYMENT_FAILED"));

        Showtime showtimeAfter = showtimeRepository.findById(14L).orElseThrow();
        long confirmedAfter = bookingRepository.findAll().stream()
                .filter(booking -> booking.getShowtime().getId().equals(14L))
                .filter(booking -> "CONFIRMED".equals(booking.getStatus()))
                .count();

        assertThat(showtimeAfter.getAvailableSeats()).isEqualTo(seatsBefore);
        assertThat(confirmedAfter).isEqualTo(confirmedBefore);
    }

    @Test
    void soLuongVuotGioiHanKhongTaoVe() throws Exception {
        long confirmedBefore = bookingRepository.count();

        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerId":2,"showtimeId":12,"quantity":9}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.details[0].field").value("quantity"));

        assertThat(bookingRepository.count()).isEqualTo(confirmedBefore);
    }

    @Test
    void datVeDongThoiKhongBanVuotSoGhe() throws Exception {
        Showtime showtime = showtimeRepository.findById(12L).orElseThrow();
        showtime.setAvailableSeats(10);
        showtimeRepository.save(showtime);

        ExecutorService executor = Executors.newFixedThreadPool(15);
        List<Callable<Integer>> tasks = new ArrayList<>();
        for (int i = 0; i < 15; i++) {
            tasks.add(() -> mvc.perform(post("/api/bookings")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"customerId":2,"showtimeId":12,"quantity":1}
                                    """))
                    .andReturn()
                    .getResponse()
                    .getStatus());
        }

        List<Future<Integer>> futures = executor.invokeAll(tasks);
        executor.shutdown();

        int created = 0;
        int conflict = 0;
        for (Future<Integer> future : futures) throwsException(future);
        for (Future<Integer> future : futures) {
            int httpStatus = future.get();
            if (httpStatus == 201) created++;
            if (httpStatus == 409) conflict++;
        }

        Showtime showtimeAfter = showtimeRepository.findById(12L).orElseThrow();
        assertThat(created).isEqualTo(10);
        assertThat(conflict).isEqualTo(5);
        assertThat(showtimeAfter.getAvailableSeats()).isEqualTo(0);
        assertThat(showtimeAfter.getAvailableSeats()).isGreaterThanOrEqualTo(0);
    }

    private static void throwsException(Future<Integer> future) throws Exception {
        future.get();
    }
}
