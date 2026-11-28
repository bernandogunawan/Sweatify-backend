package Sweatify.backend.repository;

import java.util.Optional;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import Sweatify.backend.model.Sport;

public interface SportRepository extends MongoRepository<Sport, ObjectId> {
    Optional<Sport> findByNameIgnoreCase(String name);
}
