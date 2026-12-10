package Sweatify.backend.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.bson.types.ObjectId;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import Sweatify.backend.model.Booking;
import Sweatify.backend.model.Court;
import Sweatify.backend.model.enums.BookingStatus;
import Sweatify.backend.model.enums.CourtAvailability;
import Sweatify.backend.repository.BookingRepository;
import Sweatify.backend.repository.CourtRepository;
import Sweatify.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;

@Service
public class BookingService {

    @Value("${sweatify.booking.opening-time:08:00}")
    private String openingTime;

    @Value("${sweatify.booking.closing-time:22:00}")
    private String closingTime;

    @Value("${sweatify.booking.slot-interval-minutes:60}")
    private int slotIntervalMinutes;

    // Matches the formats documented in the Booking model: yyyy-MM-dd and HH:mm.
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    // Bookings with these statuses occupy a court time slot.
    private static final List<BookingStatus> ACTIVE_STATUSES =
            List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED);

    private final BookingRepository bookingRepository;
    private final CourtRepository courtRepository;
    private final UserRepository userRepository;

    public BookingService(BookingRepository bookingRepository,
                          CourtRepository courtRepository,
                          UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.courtRepository = courtRepository;
        this.userRepository = userRepository;
    }

    public List<Booking> findAll() {
        return bookingRepository.findAll();
    }

    public Booking findById(ObjectId id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found: " + id));
    }

    /** A user's bookings, newest first. If status is given, only bookings with that status. */
    public List<Booking> findByUser(ObjectId userId, BookingStatus status) {
        if (status != null) {
            return bookingRepository.findByUserIdAndStatusOrderByBookingDateDesc(userId, status);
        }
        return bookingRepository.findByUserIdOrderByBookingDateDescStartTimeDesc(userId);
    }

    /** Every booking on a court for one day, whatever its status. */
    public List<Booking> findByCourtAndDate(ObjectId courtId, String bookingDate) {
        return bookingRepository.findByCourtIdAndBookingDate(courtId, parseDate(bookingDate).toString());
    }

    /** Only the bookings that block a time slot (PENDING or CONFIRMED) on a court for one day. */
    public List<Booking> findActiveByCourtAndDate(ObjectId courtId, String bookingDate) {
        return bookingRepository.findByCourtIdAndBookingDateAndStatusIn(courtId,
                parseDate(bookingDate).toString(), ACTIVE_STATUSES);
    }

    /**
     * Price preview for the booking overlay: hourlyRate x durationHours.
     * Uses the same rounding as create(), so the preview matches the real price.
     */
    public Map<String, Object> quote(ObjectId courtId, BigDecimal durationHours) {
        if (durationHours == null || durationHours.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "durationHours must be greater than 0");
        }
        Court court = findCourt(courtId);
        if (court.getHourlyRate() == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Court has no hourly rate set");
        }
        BigDecimal totalPrice = court.getHourlyRate().multiply(durationHours).setScale(2, RoundingMode.HALF_UP);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("courtId", courtId.toHexString());
        result.put("durationHours", durationHours);
        result.put("hourlyRate", court.getHourlyRate());
        result.put("totalPrice", totalPrice);
        return result;
    }

    
    public Map<String, Object> availability(ObjectId courtId, String bookingDate) {
        Court court = findCourt(courtId);
        String date = parseDate(bookingDate).toString();

        if (slotIntervalMinutes <= 0) {
            throw new IllegalStateException(
                "slotIntervalMinutes must be greater than zero"
            );
        }

        List<Map<String, String>> bookedSlots = bookingRepository
                .findByCourtIdAndBookingDateAndStatusIn(
                        courtId, date, ACTIVE_STATUSES
                )
                .stream()
                .sorted(Comparator.comparing(
                        Booking::getStartTime,
                        Comparator.nullsLast(Comparator.naturalOrder())
                ))
                .map(b -> {
                    Map<String, String> slot = new LinkedHashMap<>();
                    slot.put("startTime", b.getStartTime());
                    slot.put("endTime", b.getEndTime());
                    return slot;
                })
                .toList();

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("courtId", courtId.toHexString());
        result.put("date", date);
        result.put("courtAvailability", court.getAvailability());

        // Operating hours and interval for frontend slot generation.
        result.put("openingTime", openingTime);
        result.put("closingTime", closingTime);
        result.put("slotIntervalMinutes", slotIntervalMinutes);

        // Only actual bookings are stored in MongoDB.
        result.put("bookedSlots", bookedSlots);

        return result;
    }


    /**
     * Creates a PENDING booking. The client sends bookingDate and startTime, plus either
     * endTime or durationMinutes (both are existing Booking fields).
     */
    public Booking create(Booking booking) {
        if (booking.getUserId() == null || booking.getCourtId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "userId and courtId are required");
        }
        if (!userRepository.existsById(booking.getUserId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + booking.getUserId());
        }
        Court court = findCourt(booking.getCourtId());
        if (court.getAvailability() != CourtAvailability.AVAILABLE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Court is not available for booking");
        }
        if (court.getHourlyRate() == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Court has no hourly rate set");
        }

        LocalDate date = parseDate(booking.getBookingDate());
        LocalTime start = parseTime(booking.getStartTime(), "startTime");
        LocalTime end;
        if (booking.getEndTime() == null && booking.getDurationMinutes() != null) {
            int duration = booking.getDurationMinutes();
            if (duration <= 0 || duration >= 24 * 60) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "durationMinutes must be between 1 and 1439");
            }
            end = start.plusMinutes(duration);
        } else {
            end = parseTime(booking.getEndTime(), "endTime");
        }
        // Also rejects bookings that would run past midnight.
        if (!end.isAfter(start)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "endTime must be after startTime");
        }

        
        // Validate configured operating hours.
        LocalTime opening = parseTime(openingTime, "openingTime");
        LocalTime closing = parseTime(closingTime, "closingTime");

        if (!closing.isAfter(opening)) {
            throw new IllegalStateException(
                "Closing time must be after opening time"
            );
        }

        if (start.isBefore(opening) || end.isAfter(closing)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Booking must be within operating hours: "
                        + openingTime + " - " + closingTime
            );
        }

        // Validate that the starting time follows the configured interval.
        if (slotIntervalMinutes <= 0) {
            throw new IllegalStateException(
                "slotIntervalMinutes must be greater than zero"
            );
        }

        long minutesFromOpening = Duration.between(opening, start).toMinutes();

        if (minutesFromOpening < 0 ||
                minutesFromOpening % slotIntervalMinutes != 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid starting time. Booking starts must follow "
                        + slotIntervalMinutes + "-minute intervals."
            );
        }

        checkNoOverlap(booking.getCourtId(), date.toString(), start, end, null);

        long minutes = Duration.between(start, end).toMinutes();
        BigDecimal totalPrice = court.getHourlyRate()
                .multiply(BigDecimal.valueOf(minutes))
                .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);

        // Store normalised values so string comparisons in queries stay reliable.
        booking.setBookingDate(date.toString());
        booking.setStartTime(start.format(TIME_FORMAT));
        booking.setEndTime(end.format(TIME_FORMAT));
        booking.setDurationMinutes((int) minutes);
        booking.setTotalPrice(totalPrice);
        booking.setStatus(BookingStatus.PENDING);
        booking.setId(null);
        booking.setCreatedAt(null);
        booking.setUpdatedAt(null);
        return bookingRepository.save(booking);
    }

    public Booking updateStatus(ObjectId id, BookingStatus newStatus) {
        if (newStatus == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "status is required");
        }
        Booking booking = findById(id);

        // Re-activating a booking (e.g. CANCELLED -> CONFIRMED) must not create a double booking.
        boolean wasActive = ACTIVE_STATUSES.contains(booking.getStatus());
        boolean willBeActive = ACTIVE_STATUSES.contains(newStatus);
        if (!wasActive && willBeActive) {
            checkNoOverlap(booking.getCourtId(), booking.getBookingDate(),
                    parseTime(booking.getStartTime(), "startTime"),
                    parseTime(booking.getEndTime(), "endTime"),
                    booking.getId());
        }

        booking.setStatus(newStatus);
        return bookingRepository.save(booking);
    }

    public void delete(ObjectId id) {
        Booking existing = findById(id);
        bookingRepository.delete(existing);
    }

    private Court findCourt(ObjectId courtId) {
        return courtRepository.findById(courtId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Court not found: " + courtId));
    }

    private void checkNoOverlap(ObjectId courtId, String bookingDate, LocalTime start, LocalTime end,
                                ObjectId ignoreBookingId) {
        List<Booking> sameDay = bookingRepository.findByCourtIdAndBookingDateAndStatusIn(courtId, bookingDate,
                ACTIVE_STATUSES);
        for (Booking other : sameDay) {
            if (other.getId().equals(ignoreBookingId)) {
                continue;
            }
            LocalTime otherStart = parseTime(other.getStartTime(), "startTime");
            LocalTime otherEnd = parseTime(other.getEndTime(), "endTime");
            // Two time ranges overlap when each one starts before the other ends.
            if (start.isBefore(otherEnd) && otherStart.isBefore(end)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Court is already booked from " + other.getStartTime() + " to " + other.getEndTime());
            }
        }
    }

    private LocalDate parseDate(String value) {
        if (value == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "bookingDate is required (yyyy-MM-dd)");
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "bookingDate must use the format yyyy-MM-dd, got: " + value);
        }
    }

    private LocalTime parseTime(String value, String fieldName) {
        if (value == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " is required (HH:mm)");
        }
        try {
            return LocalTime.parse(value, TIME_FORMAT);
        } catch (DateTimeParseException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    fieldName + " must use the format HH:mm, got: " + value);
        }
    }
}
