package Sweatify.backend.repository;

import java.util.List;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import Sweatify.backend.model.Venue;

public interface VenueRepository extends MongoRepository<Venue, ObjectId> {
    List<Venue> findByCityIgnoreCase(String city);
    List<Venue> findByNameContainingIgnoreCase(String name);
}
