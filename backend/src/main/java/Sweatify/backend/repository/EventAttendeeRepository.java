package Sweatify.backend.repository;

import java.util.List;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import Sweatify.backend.model.EventAttendee;

public interface EventAttendeeRepository extends MongoRepository<EventAttendee, ObjectId> {
    boolean existsByEventIdAndUserId(ObjectId eventId, ObjectId userId);
    List<EventAttendee> findByEventIdOrderByRegisteredAtAsc(ObjectId eventId);
    List<EventAttendee> findByUserId(ObjectId userId);
    long countByEventIdAndStatus(ObjectId eventId,
            Sweatify.backend.model.enums.AttendeeStatus status);
}
