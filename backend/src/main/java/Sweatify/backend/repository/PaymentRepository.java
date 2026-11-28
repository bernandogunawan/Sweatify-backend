package Sweatify.backend.repository;

import java.util.Optional;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import Sweatify.backend.model.Payment;

public interface PaymentRepository extends MongoRepository<Payment, ObjectId> {
    Optional<Payment> findByBookingId(ObjectId bookingId);
    boolean existsByBookingId(ObjectId bookingId);
}
