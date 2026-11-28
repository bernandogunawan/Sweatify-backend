package Sweatify.backend.repository;

import java.util.List;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import Sweatify.backend.model.UserFavoriteSport;

public interface UserFavoriteSportRepository extends MongoRepository<UserFavoriteSport, ObjectId> {
    List<UserFavoriteSport> findByUserId(ObjectId userId);
    List<UserFavoriteSport> findBySportId(ObjectId sportId);
    boolean existsByUserIdAndSportId(ObjectId userId, ObjectId sportId);
    void deleteByUserIdAndSportId(ObjectId userId, ObjectId sportId);
}
