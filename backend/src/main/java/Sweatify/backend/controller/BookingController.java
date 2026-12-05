package Sweatify.backend.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.bson.types.ObjectId;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import Sweatify.backend.model.Booking;
import Sweatify.backend.model.enums.BookingStatus;
import Sweatify.backend.service.BookingService;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // GET /api/bookings                       (admin: every booking)
    @GetMapping
    public List<Booking> getAll() {
        return bookingService.findAll();
    }

    // GET /api/bookings/quote?courtId=...&durationHours=1.5   (price summary before paying)
    @GetMapping("/quote")
    public Map<String, Object> quote(@RequestParam("courtId") ObjectId courtId,
                                     @RequestParam("durationHours") BigDecimal durationHours) {
        return bookingService.quote(courtId, durationHours);
    }

    // GET /api/bookings/{id}
    @GetMapping("/{id}")
    public Booking getById(@PathVariable("id") ObjectId id) {
        return bookingService.findById(id);
    }

    // GET /api/bookings/user/{userId}
    // GET /api/bookings/user/{userId}?status=CONFIRMED   (profile tabs)
    @GetMapping("/user/{userId}")
    public List<Booking> getByUser(@PathVariable("userId") ObjectId userId,
                                   @RequestParam(name = "status", required = false) BookingStatus status) {
        return bookingService.findByUser(userId, status);
    }

    // GET /api/bookings/court/{courtId}?date=2026-12-05   (every booking that day)
    @GetMapping("/court/{courtId}")
    public List<Booking> getByCourtAndDate(@PathVariable("courtId") ObjectId courtId,
                                           @RequestParam("date") String date) {
        return bookingService.findByCourtAndDate(courtId, date);
    }

    // GET /api/bookings/court/{courtId}/occupied?date=2026-12-05   (only PENDING/CONFIRMED, i.e. taken slots)
    @GetMapping("/court/{courtId}/occupied")
    public List<Booking> getOccupiedSlots(@PathVariable("courtId") ObjectId courtId,
                                          @RequestParam("date") String date) {
        return bookingService.findActiveByCourtAndDate(courtId, date);
    }

    // POST /api/bookings
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Booking create(@RequestBody Booking booking) {
        return bookingService.create(booking);
    }

    // PUT /api/bookings/{id}/status?status=CANCELLED
    // or PUT /api/bookings/{id}/status with JSON body {"status": "CANCELLED"}
    @PutMapping("/{id}/status")
    public Booking updateStatus(@PathVariable("id") ObjectId id,
                                @RequestParam(name = "status", required = false) BookingStatus status,
                                @RequestBody(required = false) Map<String, String> body) {
        if (status == null) {
            status = statusFromBody(body);
        }
        return bookingService.updateStatus(id, status);
    }

    // DELETE /api/bookings/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") ObjectId id) {
        bookingService.delete(id);
    }

    private BookingStatus statusFromBody(Map<String, String> body) {
        if (body == null || body.get("status") == null) {
            return null; // the service answers 400 "status is required"
        }
        try {
            return BookingStatus.valueOf(body.get("status"));
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown booking status: " + body.get("status"));
        }
    }
}
