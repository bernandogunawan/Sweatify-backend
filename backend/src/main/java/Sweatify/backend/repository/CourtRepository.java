package Sweatify.backend.repository;

import java.util.List;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import Sweatify.backend.model.Court;
import Sweatify.backend.model.enums.CourtAvailability;

public interface CourtRepository extends MongoRepository<Court, ObjectId> {
    List<Court> findByVenueId(ObjectId venueId);
    List<Court> findBySportId(ObjectId sportId);
    List<Court> findBySportIdAndAvailability(ObjectId sportId, CourtAvailability availability);
    List<Court> findByVenueIdAndSportIdAndAvailability(ObjectId venueId, ObjectId sportId,
                                                       CourtAvailability availability);
}
