package Sweatify.backend.repository;

import java.util.List;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import Sweatify.backend.model.Booking;
import Sweatify.backend.model.enums.BookingStatus;

public interface BookingRepository extends MongoRepository<Booking, ObjectId> {
    List<Booking> findByUserIdOrderByBookingDateDescStartTimeDesc(ObjectId userId);
    List<Booking> findByUserIdAndStatusOrderByBookingDateDesc(ObjectId userId, BookingStatus status);
    List<Booking> findByCourtIdAndBookingDate(ObjectId courtId, String bookingDate);
    List<Booking> findByCourtIdAndBookingDateAndStatusIn(ObjectId courtId, String bookingDate,
                                                         List<BookingStatus> statuses);
}
