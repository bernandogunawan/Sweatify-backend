package Sweatify.backend.repository;

import java.util.List;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import Sweatify.backend.model.Community;

public interface CommunityRepository extends MongoRepository<Community, ObjectId> {
    List<Community> findBySportId(ObjectId sportId);
    List<Community> findByCityIgnoreCase(String city);
    List<Community> findBySportIdAndCityIgnoreCase(ObjectId sportId, String city);
}
